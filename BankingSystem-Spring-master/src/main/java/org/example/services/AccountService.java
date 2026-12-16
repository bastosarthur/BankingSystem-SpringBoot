package org.example.services;

import org.example.dto.requests.CreateAccountRequest;
import org.example.entities.AccountCredentials;
import org.example.enums.AccountStatus;
import org.example.enums.AccountType;
import org.example.repositories.AccountCredentialsRepository;
import org.example.repositories.AccountRepository;
import org.example.dto.responses.AccountResponse;
import org.example.dto.responses.FindTransactionResponse;
import org.example.entities.Account;
import org.example.entities.Transaction;
import org.example.exceptions.*;
import org.example.utility.CardNumberGenerator;
import org.mindrot.jbcrypt.BCrypt;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.annotation.PostConstruct;


@Service
public class
AccountService {

    private final AccountRepository accountRep;
    private final AccountCredentialsRepository accCredentialsRep;
    private final CardNumberGenerator cardGenerator;

    public AccountService(
            AccountRepository accountRep, AccountCredentialsRepository accCredentialsRep,
            CardNumberGenerator cardGenerator) {
        this.accountRep = accountRep;
        this.accCredentialsRep = accCredentialsRep;
        this.cardGenerator = cardGenerator;
    }

    @PostConstruct
    public void initialize() {
        System.out.println("AccountService initialized successfully");
    }

    @Transactional
    public AccountResponse createAccount(CreateAccountRequest request) {
        int docLength = request.getDocument().length();

        if (((request.getType() == AccountType.PERSON && docLength != 11) ||
                (request.getType() == AccountType.BUSINESS && docLength != 14))) {
            throw new InvalidDocumentException();
        }
        if (accountRep.existsByCpfOrCnpj(request.getDocument(), request.getDocument())) {
            throw new ResourceAlreadyRegisteredException(ErrorMessages.DOCUMENT_ALREADY_REGISTERED);
        }
        if (accountRep.existsByPhoneIgnoreCase(request.getPhone())) {
            throw new ResourceAlreadyRegisteredException(ErrorMessages.PHONE_ALREADY_REGISTERED);
        }
        if (accountRep.existsByEmailIgnoreCase(request.getEmail())) {
            throw new ResourceAlreadyRegisteredException(ErrorMessages.EMAIL_ALREADY_REGISTERED);
        }

        String cardNumber = cardGenerator.generateUniqueCardNumber();
        String hashedPassword = BCrypt.hashpw(request.getPassword(), BCrypt.gensalt());
        Account account = new Account(request.getType(), AccountStatus.ACTIVE, request.getDocument(), request.getName(),
                request.getEmail(), request.getPhone(), cardNumber);
        accountRep.save(account);
        AccountCredentials credentials = new AccountCredentials(account.getAccountNumber(), hashedPassword);
        accCredentialsRep.save(credentials);
        return new AccountResponse(account);
    }


    public AccountResponse accountLogin(int accountNumber, String tryPassword) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Account account = accDAO.findAccount(session, accountNumber);
            if (account == null) {
                throw new AccountNotFoundException("Account not found.");
            }
            String hashedPassword = accDAO.getPasswordHash(session, account.getAccountNumber());
            if (BCrypt.checkpw(tryPassword, hashedPassword)) {
                AccountResponse accResponse = new AccountResponse();
                accResponse.setAccountNumber(account.getAccountNumber());
                accResponse.setCpf(account.getCpf());
                accResponse.setBalance(account.getBalance());
                return accResponse;
            }
            return null;
        } catch (RuntimeException exception) {
            throw exception;
        }
    }

    /*

    public int deposit(int accountNumber, BigDecimal amount) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            org.hibernate.Transaction transaction = session.beginTransaction();
            try {
                Account managedAccount = accDAO.findAccount(session, accountNumber);
                if (managedAccount == null) {
                    throw new AccountNotFoundException("Account not found.");
                }
                managedAccount.setBalance(managedAccount.getBalance().add(amount));
                Transaction BankTransaction = new Transaction("deposit", null,
                        managedAccount, amount, true);
                int transactionId = transactionDAO.persistTransaction(session, BankTransaction);

                transaction.commit();
                return transactionId;
            } catch (RuntimeException exception) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw exception;
            }

        }
    }

    public int withdraw(int accountNumber, BigDecimal amount) {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            org.hibernate.Transaction transaction = session.beginTransaction();
            try {
                Account managedAccount = accDAO.findAccount(session, accountNumber);
                if (managedAccount == null) {
                    throw new AccountNotFoundException("Account not found.");
                }
                if (managedAccount.getBalance().compareTo(amount) < 0) {
                    throw new InsufficientBalanceException("Insufficient balance");
                }
                managedAccount.setBalance(managedAccount.getBalance().subtract(amount));
                Transaction BankTransaction = new Transaction("withdraw", managedAccount,
                                null, amount, true);
                int transactionId = transactionDAO.persistTransaction(session, BankTransaction);

                transaction.commit();
                return transactionId;
            } catch (RuntimeException exception) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw exception;
            }
        }
    }

    public FindTransactionResponse getTransaction(int accountNumber, int transactionId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction transaction = transactionDAO.findTransaction(session, accountNumber, transactionId);

            if (transaction == null) {
                throw new TransactionNotFoundException("Transaction not found.");
            }

            String status;
            if (transaction.getStatus()) {
                status = "CONFIRMED";
            } else {
                status = "CANCELED";
            }
            Integer recipient =
                    transaction.getRecipient() == null ? null : transaction.getRecipient().getAccountNumber();
            Integer sender =
                    transaction.getSender() == null ? null : transaction.getSender().getAccountNumber();

            return new FindTransactionResponse(
                    transaction.getAmount(), transaction.getId(), recipient,
                    sender, status, transaction.getTransactionDate(), transaction.getType());
        } catch (RuntimeException exception) {
            throw exception;
        }
    }

    public List<FindTransactionResponse> getAccountTransactions(int accountNumber) {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Transaction> transactionList = transactionDAO.findAccountTransactions(
                    session, accountNumber);

            List<FindTransactionResponse> requestResponseList = new ArrayList<>();
            String status;
            for (Transaction transaction : transactionList) {
                if (transaction.getStatus()) {
                    status = "CONFIRMED";
                } else {
                    status = "CANCELED";
                }
                Integer recipient =
                        transaction.getRecipient() == null ? null : transaction.getRecipient().getAccountNumber();
                Integer sender =
                        transaction.getSender() == null ? null : transaction.getSender().getAccountNumber();

                requestResponseList.add(new FindTransactionResponse(
                        transaction.getAmount(), transaction.getId(), recipient,
                        sender, status, transaction.getTransactionDate(), transaction.getType()));
            }
            return requestResponseList;
        }
    }

    public BigDecimal getBalance(int accountNumber) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Account managedAccount = accDAO.findAccount(session, accountNumber);
            if (managedAccount == null) {
                throw new AccountNotFoundException("Account not found.");
            }
            return managedAccount.getBalance();
        } catch (RuntimeException exception) {
            throw exception;
        }
    }

    public int transfer(int senderAccount, int recipientAccount, BigDecimal amount) {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            org.hibernate.Transaction transaction = session.beginTransaction();
            try {
                if (senderAccount == recipientAccount) {
                    throw new SameAccountTransferException("Transfer to the same account.");
                }
                Account managedSender = accDAO.findAccount(session, senderAccount);
                if (managedSender == null) {
                    throw new AccountNotFoundException("Sender account not found.");
                }
                if (managedSender.getBalance().compareTo(amount) < 0) {
                    throw new InsufficientBalanceException("Insufficient balance.");
                }
                managedSender.setBalance(managedSender.getBalance().subtract(amount));
                int successReceiver = transactionDAO.updateRecipient(session, recipientAccount, amount);
                if (successReceiver != 1) {
                    throw new RecipientNotFoundException("Recipient account not found.");
                }
                Account receiver = session.getReference(Account.class, recipientAccount);
                Transaction newTransaction = new Transaction("transfer", managedSender, receiver,
                        amount, true);
                int transactionId = transactionDAO.persistTransaction(session, newTransaction);

                transaction.commit();
                return transactionId;
            } catch (RuntimeException exception) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw exception;
            }
        }
    }

    public List<FindTransactionResponse> searchTransactionsByDate(int accountNumber, LocalDate date) {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Transaction> transactionByDateList =
                    transactionDAO.findAccountTransactionsByDate(session, accountNumber, date);

            List<FindTransactionResponse> requestResponseList = new ArrayList<>();
            String status;
            for (Transaction transaction : transactionByDateList) {
                if (transaction.getStatus()) {
                    status = "CONFIRMED";
                } else {
                    status = "CANCELED";
                }
                Integer recipient =
                        transaction.getRecipient() == null ? null : transaction.getRecipient().getAccountNumber();
                Integer sender =
                        transaction.getSender() == null ? null : transaction.getSender().getAccountNumber();

                requestResponseList.add(new FindTransactionResponse(
                        transaction.getAmount(), transaction.getId(), recipient,
                        sender, status, transaction.getTransactionDate(), transaction.getType()));
            }
            return requestResponseList;
        }
    }

    public List<FindTransactionResponse> depositList(int accountNumber) {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Transaction> depositList = transactionDAO.depositTransactions(session, accountNumber);

            List<FindTransactionResponse> requestResponseList = new ArrayList<>();
            String status;
            for (Transaction transaction : depositList) {
                if (transaction.getStatus()) {
                    status = "CONFIRMED";
                } else {
                    status = "CANCELED";
                }
                Integer recipient =
                        transaction.getRecipient() == null ? null : transaction.getRecipient().getAccountNumber();
                Integer sender =
                        transaction.getSender() == null ? null : transaction.getSender().getAccountNumber();

                requestResponseList.add(new FindTransactionResponse(
                        transaction.getAmount(), transaction.getId(), recipient,
                        sender, status, transaction.getTransactionDate(), transaction.getType()));
            }
            return requestResponseList;
        }
    }

    public List<FindTransactionResponse> withdrawList(int accountNumber) {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Transaction> withdrawList = transactionDAO.withdrawTransactions(session, accountNumber);

            List<FindTransactionResponse> requestResponseList = new ArrayList<>();
            String status;
            for (Transaction transaction : withdrawList) {
                if (transaction.getStatus()) {
                    status = "CONFIRMED";
                } else {
                    status = "CANCELED";
                }
                Integer recipient =
                        transaction.getRecipient() == null ? null : transaction.getRecipient().getAccountNumber();
                Integer sender =
                        transaction.getSender() == null ? null : transaction.getSender().getAccountNumber();

                requestResponseList.add(new FindTransactionResponse(
                        transaction.getAmount(), transaction.getId(), recipient,
                        sender, status, transaction.getTransactionDate(), transaction.getType()));
            }
            return requestResponseList;
        }
    }

    public List<AccountResponse> accountsByBalance(BigDecimal balance) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Account> accountByBalanceList = accDAO.accountsByBalance(session, balance);

            List<AccountResponse> accResponseList = new ArrayList<>();
            for (Account account : accountByBalanceList) {
                accResponseList.add(new AccountResponse(
                        account.getAccountNumber(), account.getCpf(), account.getBalance()));

            }
            return accResponseList;
        }
    }

     */
}
