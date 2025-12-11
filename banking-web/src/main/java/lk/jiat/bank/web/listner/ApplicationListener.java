package lk.jiat.bank.web.listner;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.util.logging.Logger;

@WebListener
public class ApplicationListener implements ServletContextListener {
    private static final Logger logger = Logger.getLogger(ApplicationListener.class.getName());

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        logger.info("Banking Web Application started");
        // Initialize application-wide resources
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        logger.info("Banking Web Application stopped");
        // Cleanup application-wide resources
    }
}

