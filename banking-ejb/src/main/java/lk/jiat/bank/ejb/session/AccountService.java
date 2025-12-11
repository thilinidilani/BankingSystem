package lk.jiat.bank.ejb.session;

import lk.jiat.bank.ejb.entity.Account;
import lk.jiat.bank.ejb.entity.Customer;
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
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.DenyAll;

import java.math.BigDecimal;
import java.util.List;
import java.util.logging.Logger;

@Stateless
@Interceptors({LoggingInterceptor.class, SecurityInterceptor.class})
public class AccountService {
    private static final Logger logger = Logger.getLogger(AccountService.class.getName());

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Create a new bank account. Only ADMIN or TELLER roles are allowed.
     */
    @RolesAllowed({"ADMIN", "TELLER"})
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public Account createAccount(String accountNumber, Account.AccountType accountType,
                                 BigDecimal initialBalance, BigDecimal interestRate, Long customerId) {
        try {
            Customer customer = entityManager.find(Customer.class, customerId);
            if (customer == null) {
                throw new IllegalArgumentException("Customer not found with ID: " + customerId);
            }

            Account account = new Account(accountNumber, accountType, initialBalance,
                    interestRate, customer);
            entityManager.persist(account);

            logger.info("Account created successfully: " + accountNumber);
            return account;
        } catch (Exception e) {
            logger.severe("Error creating account: " + e.getMessage());
            throw new RuntimeException("Failed to create account", e);
        }
    }

    /**
     * Get an account by its account number. Accessible to all authenticated users.
     */
    @RolesAllowed({"ADMIN", "TELLER", "CUSTOMER"})
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public Account getAccountByNumber(String accountNumber) {
        TypedQuery<Account> query = entityManager.createQuery(
                "SELECT a FROM Account a WHERE a.accountNumber = :accountNumber", Account.class);
        query.setParameter("accountNumber", accountNumber);

        List<Account> accounts = query.getResultList();
        return accounts.isEmpty() ? null : accounts.get(0);
    }

    /**
     * Get the current balance of an account.
     */
    @RolesAllowed({"ADMIN", "TELLER", "CUSTOMER"})
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public BigDecimal getAccountBalance(String accountNumber) {
        Account account = getAccountByNumber(accountNumber);
        if (account == null) {
            throw new IllegalArgumentException("Account not found: " + accountNumber);
        }
        return account.getBalance();
    }

    /**
     * Update the balance of an account. Only allowed for ADMIN or TELLER.
     */
    @RolesAllowed({"ADMIN", "TELLER"})
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void updateAccountBalance(String accountNumber, BigDecimal newBalance) {
        Account account = getAccountByNumber(accountNumber);
        if (account == null) {
            throw new IllegalArgumentException("Account not found: " + accountNumber);
        }

        account.setBalance(newBalance);
        entityManager.merge(account);

        logger.info("Account balance updated for: " + accountNumber + " to " + newBalance);
    }

    /**
     * Retrieve all accounts in the system. Publicly accessible.
     */
    @PermitAll
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public List<Account> getAllAccounts() {
        return entityManager.createQuery("SELECT a FROM Account a", Account.class)
                .getResultList();
    }

    /**
     * Apply daily interest to an account. Only ADMIN or TELLER roles are allowed.
     */
    @RolesAllowed({"ADMIN", "TELLER"})
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void calculateAndApplyInterest(String accountNumber) {
        Account account = getAccountByNumber(accountNumber);
        if (account == null) {
            throw new IllegalArgumentException("Account not found: " + accountNumber);
        }

        // Calculate daily interest
        BigDecimal interestAmount = account.getBalance()
                .multiply(account.getInterestRate())
                .divide(BigDecimal.valueOf(365), 2, BigDecimal.ROUND_HALF_UP);

        if (interestAmount.compareTo(BigDecimal.ZERO) > 0) {
            account.setBalance(account.getBalance().add(interestAmount));
            account.setLastInterestCalculation(new java.util.Date());
            entityManager.merge(account);

            // Record transaction
            Transaction interestTransaction = new Transaction(
                    interestAmount,
                    Transaction.TransactionType.INTEREST_PAYMENT,
                    "Daily interest payment",
                    account
            );
            entityManager.persist(interestTransaction);

            logger.info("Interest applied to account: " + accountNumber +
                    " Amount: " + interestAmount);
        }
    }

    /**
     * Account deletion is strictly prohibited via EJB interface.
     */
    @DenyAll
    public void deleteAccount(String accountNumber) {
        throw new SecurityException("Account deletion is not allowed.");
    }
}
