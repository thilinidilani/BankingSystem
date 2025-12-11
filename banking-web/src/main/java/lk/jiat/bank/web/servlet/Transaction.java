package lk.jiat.bank.web.servlet;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import lk.jiat.bank.ejb.session.TransactionService;

import java.io.IOException;
import java.math.BigDecimal;

@WebServlet("/transaction")
public class Transaction extends HttpServlet {

    @EJB
    private TransactionService transactionService;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String fromAccount = req.getParameter("fromAccount");
        String toAccount = req.getParameter("toAccount");
        String amountStr = req.getParameter("amount");
        String description = req.getParameter("description");

        try {
            BigDecimal amount = new BigDecimal(amountStr);

            transactionService.transfer(fromAccount, toAccount, amount, description);

            // On success, redirect or show success message
            resp.sendRedirect(req.getContextPath() + "/transfer_success.jsp");

        } catch (SecurityException e) {
            req.setAttribute("errorMessage", "Transfer failed: Insufficient funds.");
            req.getRequestDispatcher("/transfer.jsp").forward(req, resp);

        } catch (IllegalArgumentException e) {
            req.setAttribute("errorMessage", "Transfer failed: " + e.getMessage());
            req.getRequestDispatcher("/transfer.jsp").forward(req, resp);

        } catch (Exception e) {
            req.setAttribute("errorMessage", "Unexpected error occurred: " + e.getMessage());
            req.getRequestDispatcher("/transfer.jsp").forward(req, resp);
        }
    }
}
