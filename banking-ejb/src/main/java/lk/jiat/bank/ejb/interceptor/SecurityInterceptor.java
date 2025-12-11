package lk.jiat.bank.ejb.interceptor;

import jakarta.annotation.Resource;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.InvocationContext;
import jakarta.ejb.EJBContext;
import java.security.Principal;
import java.util.logging.Logger;

public class SecurityInterceptor {

    private static final Logger logger = Logger.getLogger(SecurityInterceptor.class.getName());

    @Resource
    private EJBContext ejbContext;

    @AroundInvoke
    public Object checkSecurity(InvocationContext ctx) throws Exception {
        Principal caller = ejbContext.getCallerPrincipal();
        String methodName = ctx.getMethod().getName();

        logger.info("Security check for method: " + methodName +
                " by user: " + (caller != null ? caller.getName() : "anonymous"));

        if (caller != null) {
            logger.info("User " + caller.getName() + " accessing " + methodName);
        }

        return ctx.proceed();
    }
}
