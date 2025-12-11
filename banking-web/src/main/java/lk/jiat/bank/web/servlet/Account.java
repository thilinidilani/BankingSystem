package lk.jiat.bank.web.servlet;

import lk.jiat.bank.ejb.session.AccountService;
import lk.jiat.bank.ejb.session.TransactionService;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@WebServlet("/account-list")
public class Account extends HttpServlet {

    @EJB
    private AccountService accountService;

    @EJB
    private TransactionService transactionService;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        if ("list".equalsIgnoreCase(action)) {
            listAccounts(request, response);
        } else if ("balance".equalsIgnoreCase(action)) {
            getBalance(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid action");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        if ("create".equalsIgnoreCase(action)) {
            createAccount(request, response);
        } else if ("deposit".equalsIgnoreCase(action)) {
            deposit(request, response);
        } else if ("withdraw".equalsIgnoreCase(action)) {
            withdraw(request, response);
        } else if ("transfer".equalsIgnoreCase(action)) {
            transfer(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid action");
        }
    }

    private void listAccounts(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            List<lk.jiat.bank.ejb.entity.Account> accounts = accountService.getAllAccounts();
            request.setAttribute("accounts", accounts);
            request.getRequestDispatcher("/pages/account-list.jsp").forward(request, response);
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Failed to list accounts: " + e.getMessage());
        }
    }

    private void getBalance(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String accountNumber = request.getParameter("accountNumber");

        try {
            BigDecimal balance = accountService.getAccountBalance(accountNumber);
            response.setContentType("application/json");
            response.getWriter().write("{\"balance\": \"" + balance.toPlainString() + "\"}");
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Account not found: " + e.getMessage());
        }
    }

    private void createAccount(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String accountNumber = request.getParameter("accountNumber");
        String accountType = request.getParameter("accountType");
        String initialBalance = request.getParameter("initialBalance");
        String interestRate = request.getParameter("interestRate");
        String customerId = request.getParameter("customerId");

        try {
            lk.jiat.bank.ejb.entity.Account account = accountService.createAccount(
                    accountNumber,
                    lk.jiat.bank.ejb.entity.Account.AccountType.valueOf(accountType.toUpperCase()),
                    new BigDecimal(initialBalance),
                    new BigDecimal(interestRate),
                    Long.parseLong(customerId)
            );

            response.setContentType("application/json");
            response.getWriter().write("{\"success\": true, \"accountId\": " + account.getAccountId() + "}");
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Error creating account: " + e.getMessage());
        }
    }

    private void deposit(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String accountNumber = request.getParameter("accountNumber");
        String amount = request.getParameter("amount");
        String description = request.getParameter("description");

        try {
            transactionService.deposit(accountNumber, new BigDecimal(amount), description);
            response.setContentType("application/json");
            response.getWriter().write("{\"success\": true}");
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Error processing deposit: " + e.getMessage());
        }
    }

    private void withdraw(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String accountNumber = request.getParameter("accountNumber");
        String amount = request.getParameter("amount");
        String description = request.getParameter("description");

        try {
            transactionService.withdraw(accountNumber, new BigDecimal(amount), description);
            response.setContentType("application/json");
            response.getWriter().write("{\"success\": true}");
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Error processing withdrawal: " + e.getMessage());
        }
    }

    private void transfer(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String fromAccount = request.getParameter("fromAccount");
        String toAccount = request.getParameter("toAccount");
        String amount = request.getParameter("amount");
        String description = request.getParameter("description");

        try {
            transactionService.transfer(fromAccount, toAccount, new BigDecimal(amount), description);
            response.setContentType("application/json");
            response.getWriter().write("{\"success\": true}");
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Error processing transfer: " + e.getMessage());
        }
    }
}
