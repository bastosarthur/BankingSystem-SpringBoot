package org.example.services;

import org.example.dto.requests.*;
import org.example.dto.responses.*;
import org.example.entities.Account;
import org.example.entities.AccountCredentials;
import org.example.enums.*;
import org.example.repositories.AccountCredentialsRepository;
import org.example.repositories.AccountRepository;
import org.example.exceptions.*;
import org.example.utility.CardNumberGenerator;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.annotation.PostConstruct;


@Service
public class
AccountService {

    private final AccountRepository accountRep;
    private final AccountCredentialsRepository credentialsRep;
    private final CardNumberGenerator cardGenerator;

    public AccountService(
            AccountRepository accountRep, AccountCredentialsRepository credentialsRep,
            CardNumberGenerator cardGenerator) {
        this.accountRep = accountRep;
        this.credentialsRep = credentialsRep;
        this.cardGenerator = cardGenerator;
    }

    @PostConstruct
    public void initialize() {
        System.out.println("AccountService initialized successfully");
    }

    @Transactional
    public AccountCreationResponse createAccount(CreateAccountRequest request) {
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
        credentialsRep.save(credentials);
        return new AccountCreationResponse(account);
    }

    @Transactional(readOnly = true)
    public LoginResponse accountLogin(LoginRequest request) {

        Account account = accountRep.findByCpfOrCnpj(request.getDocument())
                .orElseThrow(InvalidCredentialsException::new);
        if (account.getStatus() == AccountStatus.CLOSED) {
            throw new InvalidAccountStatusException(ErrorMessages.ACCOUNT_CLOSED);
        }
        AccountCredentials credentials = credentialsRep.findById(account.getAccountNumber())
                .orElseThrow(InvalidCredentialsException::new);
        String hashedPassword = credentials.getHashedPassword();
        if (!BCrypt.checkpw(request.getPassword(), hashedPassword)) {
            throw new InvalidCredentialsException();
        }
        return new LoginResponse(account);
    }

    /*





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
