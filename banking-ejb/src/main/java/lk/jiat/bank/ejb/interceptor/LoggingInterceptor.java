package lk.jiat.bank.ejb.interceptor;

import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.InvocationContext;
import java.util.logging.Logger;
import java.util.logging.Level;

public class LoggingInterceptor {
    private static final Logger logger = Logger.getLogger(LoggingInterceptor.class.getName());

    @AroundInvoke
    public Object logMethodEntry(InvocationContext ctx) throws Exception {
        String methodName = ctx.getTarget().getClass().getSimpleName() +
                "." + ctx.getMethod().getName();

        logger.info("Entering method: " + methodName);

        long startTime = System.currentTimeMillis();
        Object result = null;

        try {
            result = ctx.proceed();
            long endTime = System.currentTimeMillis();
            logger.info("Method " + methodName + " completed successfully in " +
                    (endTime - startTime) + "ms");
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Exception in method " + methodName, e);
            throw e;
        }

        return result;
    }
}

