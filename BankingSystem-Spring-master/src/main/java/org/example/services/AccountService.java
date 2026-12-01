package org.example.services;

import org.example.HibernateUtil;
import org.example.daos.AccountDAO;
import org.example.daos.TransactionDAO;
import org.example.dto.AccResponse;
import org.example.dto.FindTransactionResponse;
import org.example.entities.Account;
import org.example.entities.BankTransaction;
import org.example.exceptions.*;
import org.hibernate.Session;
import org.hibernate.Transaction;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.mindrot.jbcrypt.BCrypt;

import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;


@Service
public class AccountService {

    private final TransactionDAO transactionDAO;

    private final AccountDAO accDAO;

    public AccountService(TransactionDAO transactionDAO, AccountDAO accDAO) {
        this.transactionDAO = transactionDAO;
        this.accDAO = accDAO;
    }

    @PostConstruct
    public void initialize() {
        System.out.println("AccountService initialized successfully");
    }

    public int createAccount(String cpf, String password) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            boolean cpfExists = accDAO.findAccountByCpf(session, cpf);
            if (cpfExists) {
                throw new CpfAlreadyRegisteredException("CPF already registered.");
            }
            Transaction transaction = session.beginTransaction();
            Account account = new Account(cpf);
            try {
                int accountNumber = accDAO.persistAccount(session, account);
                String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());
                int password_success = accDAO.persistPassword(session, accountNumber, hashedPassword);
                if (password_success != 1) {
                    throw new PasswordPersistenceFailedException("Failed to persist password. Transaction rolled back");
                }
                transaction.commit();
                return accountNumber;
            } catch (RuntimeException exception) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw exception;
            }
        }
    }

    public AccResponse accountLogin(int accountNumber, String tryPassword) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Account account = accDAO.findAccount(session, accountNumber);
            if (account == null) {
                throw new AccountNotFoundException("Account not found.");
            }
            String hashedPassword = accDAO.getPasswordHash(session, account.getAccountNumber());
            if (BCrypt.checkpw(tryPassword, hashedPassword)) {
                AccResponse accResponse = new AccResponse();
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

    public int deposit(int accountNumber, BigDecimal amount) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                Account managedAccount = accDAO.findAccount(session, accountNumber);
                if (managedAccount == null) {
                    throw new AccountNotFoundException("Account not found.");
                }
                managedAccount.setBalance(managedAccount.getBalance().add(amount));
                BankTransaction BankTransaction = new BankTransaction("deposit", null,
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
            Transaction transaction = session.beginTransaction();
            try {
                Account managedAccount = accDAO.findAccount(session, accountNumber);
                if (managedAccount == null) {
                    throw new AccountNotFoundException("Account not found.");
                }
                if (managedAccount.getBalance().compareTo(amount) < 0) {
                    throw new InsufficientBalanceException("Insufficient balance");
                }
                managedAccount.setBalance(managedAccount.getBalance().subtract(amount));
                BankTransaction BankTransaction = new BankTransaction("withdraw", managedAccount,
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
            BankTransaction transaction = transactionDAO.findTransaction(session, accountNumber, transactionId);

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
            List<BankTransaction> transactionList = transactionDAO.findAccountTransactions(
                    session, accountNumber);

            List<FindTransactionResponse> requestResponseList = new ArrayList<>();
            String status;
            for (BankTransaction transaction : transactionList) {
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
            Transaction transaction = session.beginTransaction();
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
                BankTransaction newTransaction = new BankTransaction("transfer", managedSender, receiver,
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
            List<BankTransaction> transactionByDateList =
                    transactionDAO.findAccountTransactionsByDate(session, accountNumber, date);

            List<FindTransactionResponse> requestResponseList = new ArrayList<>();
            String status;
            for (BankTransaction transaction : transactionByDateList) {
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
            List<BankTransaction> depositList = transactionDAO.depositTransactions(session, accountNumber);

            List<FindTransactionResponse> requestResponseList = new ArrayList<>();
            String status;
            for (BankTransaction transaction : depositList) {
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
            List<BankTransaction> withdrawList = transactionDAO.withdrawTransactions(session, accountNumber);

            List<FindTransactionResponse> requestResponseList = new ArrayList<>();
            String status;
            for (BankTransaction transaction : withdrawList) {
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

    public List<AccResponse> accountsByBalance(BigDecimal balance) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Account> accountByBalanceList = accDAO.accountsByBalance(session, balance);

            List<AccResponse> accResponseList = new ArrayList<>();
            for (Account account : accountByBalanceList) {
                accResponseList.add(new AccResponse(
                        account.getAccountNumber(), account.getCpf(), account.getBalance()));

            }
            return accResponseList;
        }
    }
}
