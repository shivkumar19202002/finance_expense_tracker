
package com.finance.servlet;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;

import com.finance.dao.TransactionDAO;
import com.finance.model.Transaction;
import com.finance.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/add-transaction")
public class AddTransactionServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        response.sendRedirect(
                request.getContextPath() + "/add-transaction.html");
    }

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);

        User user = (session == null) ? null
                : (User) session.getAttribute("user");

        if (user == null) {
            response.sendRedirect(
                    request.getContextPath() + "/login.html");
            return;
        }

        int userId = user.getUserId();

        request.setCharacterEncoding("UTF-8");

        String type = request.getParameter("transactionType");
        String category = request.getParameter("category");
        String amountText = request.getParameter("amount");
        String description = request.getParameter("description");
        String dateText = request.getParameter("transactionDate");

        try {
            if (type == null
                    || !(type.equals("INCOME") || type.equals("EXPENSE"))
                    || category == null || category.isBlank()
                    || category.trim().length() > 50
                    || amountText == null || amountText.isBlank()
                    || dateText == null || dateText.isBlank()) {

                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Please fill in all required fields.");
                return;
            }

            if (description != null && description.length() > 255) {
                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Description must not exceed 255 characters.");
                return;
            }

            BigDecimal amount = new BigDecimal(amountText);

            if (amount.compareTo(BigDecimal.ZERO) <= 0
                    || amount.scale() > 2
                    || amount.precision() > 10) {

                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Enter a positive amount with at most two decimal places.");
                return;
            }

            Date transactionDate = Date.valueOf(dateText);

            Transaction transaction = new Transaction(
                    0,
                    type,
                    category.trim(),
                    amount,
                    description == null ? "" : description.trim(),
                    transactionDate
            );

            TransactionDAO dao = new TransactionDAO();

            boolean saved = dao.addTransaction(transaction, userId);

            if (saved) {
                response.sendRedirect(
                        request.getContextPath() + "/transactions");
            } else {
                response.sendError(
                        HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "Transaction could not be saved.");
            }

        } catch (IllegalArgumentException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid amount or date. Please check your entries.");

        } catch (SQLException e) {
            log("Unable to save transaction", e);
            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Database error while saving transaction. Check the Tomcat Console.");
        }
    }
}
