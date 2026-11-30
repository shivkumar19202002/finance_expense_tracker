
package com.finance.servlet;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;

import com.finance.dao.TransactionDAO;
import com.finance.model.Transaction;
import com.finance.model.User;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/edit-transaction")
public class EditTransactionServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private User getLoggedInUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);

        if (session == null) {
            return null;
        }

        Object value = session.getAttribute("user");

        if (value instanceof User) {
            return (User) value;
        }

        return null;
    }

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response) throws IOException {

        User user = getLoggedInUser(request);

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

            // Only retrieve a transaction belonging to this user.
            Transaction t = dao.getTransactionById(id, user.getUserId());

            if (t == null) {
                response.sendError(404, "Transaction not found.");
                return;
            }

            response.setContentType("text/html;charset=UTF-8");
            response.setHeader("Cache-Control", "no-store");

            var out = response.getWriter();
            String context = request.getContextPath();

            out.println("<!DOCTYPE html>");
            out.println("<html lang='en'><head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<meta name='viewport' content='width=device-width, initial-scale=1'>");
            out.println("<title>Edit Transaction | Finance Tracker</title>");
            out.println("<link href='https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css' rel='stylesheet'>");

            out.println("<style>");
            out.println("body{background:#f4f7fb;font-family:Arial,sans-serif;color:#172033;}");
            out.println(".navbar{background:#172554;}");
            out.println(".navbar-brand{color:white;font-weight:700;letter-spacing:.2px;}");
            out.println(".navbar .nav-link{color:#dbeafe;border-radius:8px;padding:8px 12px;}");
            out.println(".navbar .nav-link:hover{color:white;background:#30477e;}");
            out.println(".navbar .nav-link.active{color:white;background:#30477e;font-weight:600;}");
            out.println(".page-title{font-weight:750;letter-spacing:-.5px;}");
            out.println(".form-card{border:0;border-radius:16px;box-shadow:0 5px 20px rgba(15,23,42,.06);}");
            out.println(".form-label{font-weight:600;color:#334155;}");
            out.println(".form-control,.form-select{padding:11px 12px;border-radius:9px;border-color:#dbe2ea;}");
            out.println(".form-control:focus,.form-select:focus{border-color:#647de0;box-shadow:0 0 0 .2rem rgba(59,91,190,.12);}");
            out.println(".btn-save{background:#172554;color:white;border:0;}");
            out.println(".btn-save:hover{background:#243b75;color:white;}");
            out.println(".form-hint{color:#64748b;font-size:13px;}");
            out.println("footer{color:#64748b;}");
            out.println("@media(max-width:575.98px){.page-container{padding-top:25px!important;}.form-card .card-body{padding:22px!important;}}");
            out.println("</style>");

            out.println("</head><body>");

            // Responsive navigation
            out.println("<nav class='navbar navbar-expand-lg navbar-dark sticky-top'>");
            out.println("<div class='container'>");

            out.println("<a class='navbar-brand' href='" + context
                    + "/dashboard'>Finance Tracker</a>");

            out.println("<button class='navbar-toggler' type='button' "
                    + "data-bs-toggle='collapse' data-bs-target='#mainNavbar' "
                    + "aria-controls='mainNavbar' aria-expanded='false' "
                    + "aria-label='Toggle navigation'>");
            out.println("<span class='navbar-toggler-icon'></span>");
            out.println("</button>");

            out.println("<div class='collapse navbar-collapse' id='mainNavbar'>");
            out.println("<ul class='navbar-nav ms-auto align-items-lg-center gap-lg-1 mt-3 mt-lg-0'>");

            out.println("<li class='nav-item'><a class='nav-link' href='"
                    + context + "/dashboard'>Dashboard</a></li>");

            out.println("<li class='nav-item'><a class='nav-link active' "
                    + "aria-current='page' href='" + context
                    + "/transactions'>Transactions</a></li>");

            out.println("<li class='nav-item'><a class='nav-link' href='"
                    + context + "/monthly-summary'>Monthly Summary</a></li>");

            out.println("<li class='nav-item ms-lg-2 my-2 my-lg-0'>");
            out.println("<a class='btn btn-warning btn-sm fw-semibold' href='"
                    + context + "/add-transaction.html'>+ Add Transaction</a>");
            out.println("</li>");

            out.println("<li class='nav-item ms-lg-2 my-2 my-lg-0'>");
            out.println("<form action='" + context
                    + "/logout' method='post' class='m-0'>");
            out.println("<button type='submit' class='btn btn-outline-light btn-sm w-100'>Logout</button>");
            out.println("</form></li>");

            out.println("</ul></div></div></nav>");

            // Edit form
            out.println("<main class='container page-container py-5'>");
            out.println("<div class='row justify-content-center'>");
            out.println("<div class='col-12 col-md-9 col-lg-7 col-xl-6'>");

            out.println("<div class='mb-4'>");
            out.println("<h1 class='page-title h2 mb-2'>Edit Transaction</h1>");
            out.println("<p class='text-secondary mb-0'>Update your transaction details below.</p>");
            out.println("</div>");

            out.println("<div class='card form-card'>");
            out.println("<div class='card-body p-4 p-md-5'>");

            out.println("<form action='" + context
                    + "/edit-transaction' method='post'>");

            out.println("<input type='hidden' name='id' value='"
                    + t.getTransactionId() + "'>");

            out.println("<div class='mb-4'>");
            out.println("<label for='transactionType' class='form-label'>Transaction Type *</label>");
            out.println("<select id='transactionType' name='transactionType' class='form-select' required>");

            out.println("<option value='INCOME' "
                    + ("INCOME".equals(t.getTransactionType())
                    ? "selected" : "") + ">Income</option>");

            out.println("<option value='EXPENSE' "
                    + ("EXPENSE".equals(t.getTransactionType())
                    ? "selected" : "") + ">Expense</option>");

            out.println("</select></div>");

            out.println("<div class='mb-4'>");
            out.println("<label for='category' class='form-label'>Category *</label>");
            out.println("<input id='category' name='category' class='form-control' "
                    + "required maxlength='50' value='"
                    + escapeHtml(t.getCategory()) + "'>");
            out.println("</div>");

            out.println("<div class='mb-4'>");
            out.println("<label for='amount' class='form-label'>Amount (₹) *</label>");
            out.println("<div class='input-group'>");
            out.println("<span class='input-group-text'>₹</span>");
            out.println("<input id='amount' type='number' name='amount' "
                    + "class='form-control' min='0.01' step='0.01' required value='"
                    + t.getAmount().toPlainString() + "'>");
            out.println("</div></div>");

            out.println("<div class='mb-4'>");
            out.println("<label for='description' class='form-label'>Description</label>");
            out.println("<textarea id='description' name='description' "
                    + "class='form-control' rows='3' maxlength='255'>"
                    + escapeHtml(t.getDescription()) + "</textarea>");
            out.println("<div class='form-hint mt-1'>Maximum 255 characters.</div>");
            out.println("</div>");

            out.println("<div class='mb-4'>");
            out.println("<label for='transactionDate' class='form-label'>Transaction Date *</label>");
            out.println("<input id='transactionDate' type='date' name='transactionDate' "
                    + "class='form-control' required value='"
                    + t.getTransactionDate() + "'>");
            out.println("</div>");

            out.println("<div class='d-grid gap-2'>");
            out.println("<button type='submit' class='btn btn-save btn-lg'>Save Changes</button>");
            out.println("<a href='" + context
                    + "/transactions' class='btn btn-outline-secondary'>Cancel</a>");
            out.println("</div>");

            out.println("</form>");
            out.println("</div></div>");

            out.println("<p class='text-center mt-4'>");
            out.println("<a class='text-decoration-none' href='" + context
                    + "/transactions'>&larr; Back to Transactions</a>");
            out.println("</p>");

            out.println("</div></div></main>");

            out.println("<footer class='text-center py-4 small'>Finance and Expense Tracker</footer>");
            out.println("<script src='https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js'></script>");
            out.println("</body></html>");

        } catch (NumberFormatException e) {
            response.sendError(400, "Invalid transaction ID.");

        } catch (SQLException e) {
            log("Unable to load transaction for editing", e);
            response.sendError(500, "Unable to load transaction.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response) throws IOException {

        User user = getLoggedInUser(request);

        if (user == null) {
            response.sendRedirect(
                    request.getContextPath() + "/login.html");
            return;
        }

        request.setCharacterEncoding("UTF-8");

        try {
            int id = Integer.parseInt(request.getParameter("id"));

            String type = request.getParameter("transactionType");
            String category = request.getParameter("category");
            String amountText = request.getParameter("amount");
            String description = request.getParameter("description");
            String dateText = request.getParameter("transactionDate");

            if (id <= 0
                    || type == null
                    || !(type.equals("INCOME") || type.equals("EXPENSE"))
                    || category == null || category.isBlank()
                    || category.trim().length() > 50
                    || amountText == null || amountText.isBlank()
                    || dateText == null || dateText.isBlank()
                    || (description != null && description.length() > 255)) {

                response.sendError(400,
                        "Please enter valid transaction details.");
                return;
            }

            BigDecimal amount = new BigDecimal(amountText);

            if (amount.compareTo(BigDecimal.ZERO) <= 0
                    || amount.scale() > 2
                    || amount.precision() > 10) {
                response.sendError(400,
                        "Enter a positive amount with at most two decimal places.");
                return;
            }

            Transaction transaction = new Transaction(
                    id,
                    type,
                    category.trim(),
                    amount,
                    description == null ? "" : description.trim(),
                    Date.valueOf(dateText)
            );

            TransactionDAO dao = new TransactionDAO();

            // Update only if this transaction belongs to this user.
            if (dao.updateTransaction(transaction, user.getUserId())) {
                response.sendRedirect(
                        request.getContextPath() + "/transactions");
            } else {
                response.sendError(404, "Transaction not found.");
            }

        } catch (IllegalArgumentException e) {
            response.sendError(400,
                    "Invalid transaction ID, amount, or date.");

        } catch (SQLException e) {
            log("Unable to update transaction", e);
            response.sendError(500,
                    "Database error while updating transaction.");
        }
    }

    private String escapeHtml(String value) {
        if (value == null) {
            return "";
        }

        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }
}
