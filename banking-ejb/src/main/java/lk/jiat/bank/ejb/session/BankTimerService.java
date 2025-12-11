package lk.jiat.bank.ejb.session;

import java.math.BigDecimal;

public interface BankTimerService {
    void scheduleTransfer(String fromAccount, String toAccount, BigDecimal amount, String description, long delayInMilliseconds);
}

