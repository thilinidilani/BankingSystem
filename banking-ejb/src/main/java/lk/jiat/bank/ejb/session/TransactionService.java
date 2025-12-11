package lk.jiat.bank.ejb.session;

import lk.jiat.bank.ejb.entity.Account;
import lk.jiat.bank.ejb.entity.Transaction;
import lk.jiat.bank.ejb.interceptor.LoggingInterceptor;
import lk.jiat.bank.ejb.interceptor.SecurityInterceptor;

import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.interceptor.Interceptors;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ejb.ApplicationException;
import java.math.BigDecimal;
import java.util.List;
import java.util.logging.Logger;

@ApplicationException(rollback = true)
class InsufficientFundsException extends Exception {
    public InsufficientFundsException(String message) {
        super(message);
    }
}

@Stateless
@Interceptors({LoggingInterceptor.class, SecurityInterceptor.class})
public class TransactionService {
    private static final Logger logger = Logger.getLogger(TransactionService.class.getName());

    @PersistenceContext
    private EntityManager entityManager;

    @EJB
    private AccountService accountService;

    @RolesAllowed({"ADMIN", "TELLER", "CUSTOMER"})
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public Transaction deposit(String accountNumber, BigDecimal amount, String description) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive");
        }

        Account account = accountService.getAccountByNumber(accountNumber);
        if (account == null) {
            throw new IllegalArgumentException("Account not found: " + accountNumber);
        }

        account.setBalance(account.getBalance().add(amount));
        entityManager.merge(account);

        Transaction transaction = new Transaction(amount, Transaction.TransactionType.DEPOSIT,
                description, account);
        entityManager.persist(transaction);

        logger.info("Deposit completed: " + amount + " to account " + accountNumber);
        return transaction;
    }

    @RolesAllowed({"ADMIN", "TELLER", "CUSTOMER"})
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public Transaction withdraw(String accountNumber, BigDecimal amount, String description)
            throws InsufficientFundsException {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive");
        }

        Account account = accountService.getAccountByNumber(accountNumber);
        if (account == null) {
            throw new IllegalArgumentException("Account not found: " + accountNumber);
        }

        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException("Insufficient funds in account: " + accountNumber);
        }

        account.setBalance(account.getBalance().subtract(amount));
        entityManager.merge(account);

        Transaction transaction = new Transaction(amount, Transaction.TransactionType.WITHDRAWAL,
                description, account);
        entityManager.persist(transaction);

        logger.info("Withdrawal completed: " + amount + " from account " + accountNumber);
        return transaction;
    }

    @RolesAllowed({"ADMIN", "TELLER", "CUSTOMER"})
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void transfer(String fromAccountNumber, String toAccountNumber,
                         BigDecimal amount, String description) throws InsufficientFundsException {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transfer amount must be positive");
        }

        Account fromAccount = accountService.getAccountByNumber(fromAccountNumber);
        Account toAccount = accountService.getAccountByNumber(toAccountNumber);

        if (fromAccount == null || toAccount == null) {
            throw new IllegalArgumentException("One or both accounts not found");
        }

        if (fromAccount.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException("Insufficient funds in source account");
        }

        // Debit from source account
        fromAccount.setBalance(fromAccount.getBalance().subtract(amount));
        entityManager.merge(fromAccount);

        // Credit to destination account
        toAccount.setBalance(toAccount.getBalance().add(amount));
        entityManager.merge(toAccount);

        // Record transactions
        Transaction debitTransaction = new Transaction(amount, Transaction.TransactionType.TRANSFER,
                "Transfer to " + toAccountNumber + ": " + description,
                fromAccount);
        Transaction creditTransaction = new Transaction(amount, Transaction.TransactionType.TRANSFER,
                "Transfer from " + fromAccountNumber + ": " + description,
                toAccount);

        entityManager.persist(debitTransaction);
        entityManager.persist(creditTransaction);

        logger.info("Transfer completed: " + amount + " from " + fromAccountNumber +
                " to " + toAccountNumber);
    }

    @RolesAllowed({"ADMIN", "TELLER", "CUSTOMER"})
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public List<Transaction> getTransactionHistory(String accountNumber) {
        Account account = accountService.getAccountByNumber(accountNumber);
        if (account == null) {
            throw new IllegalArgumentException("Account not found: " + accountNumber);
        }

        TypedQuery<Transaction> query = entityManager.createQuery(
                "SELECT t FROM Transaction t WHERE t.account = :account ORDER BY t.transactionDate DESC",
                Transaction.class);
        query.setParameter("account", account);

        return query.getResultList();
    }
}

