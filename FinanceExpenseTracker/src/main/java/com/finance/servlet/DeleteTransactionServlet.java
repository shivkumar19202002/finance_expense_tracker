
package com.finance.servlet;

import java.io.IOException;
import java.sql.SQLException;

import com.finance.dao.TransactionDAO;
import com.finance.model.User;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/delete-transaction")
public class DeleteTransactionServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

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

        try {
            int id = Integer.parseInt(request.getParameter("id"));

            if (id <= 0) {
                response.sendError(400, "Invalid transaction ID.");
                return;
            }

            TransactionDAO dao = new TransactionDAO();

            // Delete only if the transaction belongs to this user.
            if (dao.deleteTransaction(id, user.getUserId())) {
                response.sendRedirect(
                        request.getContextPath() + "/transactions");
            } else {
                response.sendError(404, "Transaction not found.");
            }

        } catch (NumberFormatException e) {
            response.sendError(400, "Invalid transaction ID.");

        } catch (SQLException e) {
            log("Unable to delete transaction", e);
            response.sendError(500,
                    "Database error while deleting transaction.");
        }
    }
}
