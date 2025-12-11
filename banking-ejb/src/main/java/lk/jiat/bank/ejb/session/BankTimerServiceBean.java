package lk.jiat.bank.ejb.session;

import jakarta.ejb.*;
import lk.jiat.bank.ejb.entity.Account;
import lk.jiat.bank.ejb.interceptor.LoggingInterceptor;

import jakarta.annotation.Resource;
import jakarta.annotation.security.RunAs;
import jakarta.annotation.security.RolesAllowed;
import jakarta.annotation.security.PermitAll;
import jakarta.interceptor.Interceptors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.logging.Logger;

@Stateless
@RunAs("ADMIN")
@Interceptors({LoggingInterceptor.class})
public class BankTimerServiceBean implements BankTimerService {

    private static final Logger logger = Logger.getLogger(BankTimerServiceBean.class.getName());

    @Resource
    private SessionContext sessionContext;

    @EJB
    private AccountService accountService;

    @EJB
    private TransactionService transactionService;

    /**
     * Scheduled method that calculates and applies daily interest to all accounts.
     * Runs every day at 12:01 AM.
     */
    @PermitAll
    @Schedule(hour = "0", minute = "1", second = "0", persistent = false)
    public void calculateDailyInterest() {
        logger.info("Starting daily interest calculation...");

        try {
            List<Account> accounts = accountService.getAllAccounts();
            int processedCount = 0;

            for (Account account : accounts) {
                try {
                    accountService.calculateAndApplyInterest(account.getAccountNumber());
                    processedCount++;
                } catch (Exception e) {
                    logger.severe("Error calculating interest for account " +
                            account.getAccountNumber() + ": " + e.getMessage());
                }
            }

            logger.info("Daily interest calculation completed. Processed " +
                    processedCount + " accounts out of " + accounts.size());
        } catch (Exception e) {
            logger.severe("Error in daily interest calculation: " + e.getMessage());
        }
    }

    /**
     * Scheduled method for generating daily balance reports.
     * Runs every day at 11:59 PM.
     */
    @PermitAll
    @Schedule(hour = "23", minute = "59", second = "0", persistent = false)
    public void generateDailyBalanceReport() {
        logger.info("Starting daily balance report generation...");

        try {
            List<Account> accounts = accountService.getAllAccounts();

            logger.info("=== DAILY BALANCE REPORT ===");
            logger.info("Total accounts: " + accounts.size());

            BigDecimal totalBalance = BigDecimal.ZERO;
            for (Account account : accounts) {
                totalBalance = totalBalance.add(account.getBalance());
                logger.info("Account " + account.getAccountNumber() +
                        " (" + account.getAccountType() + "): " + account.getBalance());
            }

            logger.info("Total bank balance: " + totalBalance);
            logger.info("=== END DAILY BALANCE REPORT ===");

        } catch (Exception e) {
            logger.severe("Error generating daily balance report: " + e.getMessage());
        }
    }

    /**
     * Creates a scheduled fund transfer programmatically.
     * Only accessible by ADMIN.
     */
    @RolesAllowed("ADMIN")
    public void scheduleTransfer(String fromAccount, String toAccount,
                                 BigDecimal amount, String description,
                                 long delayInMilliseconds) {
        logger.info("Scheduling transfer from " + fromAccount + " to " + toAccount +
                " amount: " + amount + " in " + delayInMilliseconds + " ms");

        TransferInfo info = new TransferInfo(fromAccount, toAccount, amount, description);

        TimerConfig timerConfig = new TimerConfig();
        timerConfig.setInfo(info);
        timerConfig.setPersistent(false);

        sessionContext.getTimerService().createSingleActionTimer(
                new Date(System.currentTimeMillis() + delayInMilliseconds),
                timerConfig
        );
    }

    /**
     * Executes the scheduled fund transfer.
     * Automatically called by EJB timer service.
     */
    @Timeout
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void executeScheduledTransfer(Timer timer) {
        Object info = timer.getInfo();

        if (info instanceof TransferInfo) {
            TransferInfo transferInfo = (TransferInfo) info;
            logger.info("Executing scheduled transfer: " + transferInfo.getFromAccount() +
                    " -> " + transferInfo.getToAccount() + " Amount: " + transferInfo.getAmount());

            try {
                transactionService.transfer(
                        transferInfo.getFromAccount(),
                        transferInfo.getToAccount(),
                        transferInfo.getAmount(),
                        transferInfo.getDescription()
                );
                logger.info("Scheduled transfer completed successfully.");
            } catch (Exception e) {
                logger.severe("Error executing scheduled transfer: " + e.getMessage());
            }
        } else {
            logger.warning("Invalid timer info. Expected TransferInfo, found: " + info);
        }
    }

    /**
     * Helper class to store transfer information in timer.
     */
    public static class TransferInfo implements Serializable {
        private static final long serialVersionUID = 1L;

        private final String fromAccount;
        private final String toAccount;
        private final BigDecimal amount;
        private final String description;

        public TransferInfo(String fromAccount, String toAccount,
                            BigDecimal amount, String description) {
            this.fromAccount = fromAccount;
            this.toAccount = toAccount;
            this.amount = amount;
            this.description = description;
        }

        public String getFromAccount() { return fromAccount; }
        public String getToAccount() { return toAccount; }
        public BigDecimal getAmount() { return amount; }
        public String getDescription() { return description; }
    }
}
