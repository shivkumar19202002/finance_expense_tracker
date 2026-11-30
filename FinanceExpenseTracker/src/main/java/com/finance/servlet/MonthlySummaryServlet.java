
package com.finance.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

import com.finance.dao.TransactionDAO;
import com.finance.model.Transaction;
import com.finance.model.User;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/monthly-summary")
public class MonthlySummaryServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response) throws IOException {

        HttpSession session = request.getSession(false);

        User user = (session != null
                && session.getAttribute("user") instanceof User)
                ? (User) session.getAttribute("user") : null;

        if (user == null) {
            response.sendRedirect(
                    request.getContextPath() + "/login.html");
            return;
        }

        int userId = user.getUserId();
        String month = request.getParameter("month");

        if (month == null || month.isBlank()) {
            month = YearMonth.now().toString();
        }

        YearMonth selectedMonth;

        try {
            selectedMonth = YearMonth.parse(month);

            if (selectedMonth.getYear() < 1000
                    || selectedMonth.getYear() > 9999) {
                throw new DateTimeParseException(
                        "Year must be between 1000 and 9999",
                        month, 0);
            }

            month = selectedMonth.toString();

        } catch (DateTimeParseException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid month. Please select a valid month.");
            return;
        }

        try {
            TransactionDAO dao = new TransactionDAO();

            double income =
                    dao.getMonthlyTotal("INCOME", month, userId);

            double expenses =
                    dao.getMonthlyTotal("EXPENSE", month, userId);

            double savings = income - expenses;

            List<Transaction> transactions =
                    dao.getMonthlyTransactions(month, userId);

            response.setContentType("text/html;charset=UTF-8");
            response.setHeader("Cache-Control", "no-store");

            var out = response.getWriter();
            String context = request.getContextPath();

            NumberFormat currency =
                    NumberFormat.getCurrencyInstance(new Locale("en", "IN"));

            String fullName = escapeHtml(user.getFullName());

            String monthName = selectedMonth.getMonth()
                    .getDisplayName(TextStyle.FULL, Locale.ENGLISH)
                    + " " + selectedMonth.getYear();

            out.println("<!DOCTYPE html>");
            out.println("<html lang='en'>");
            out.println("<head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<meta name='viewport' content='width=device-width, initial-scale=1'>");
            out.println("<title>Monthly Summary | Finance Tracker</title>");
            out.println("<link href='https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css' rel='stylesheet'>");

            out.println("<style>");
            out.println("body{background:#f4f7fb;font-family:Arial,sans-serif;color:#172033;}");
            out.println(".navbar{background:#172554;}");
            out.println(".navbar-brand{font-weight:700;letter-spacing:.2px;}");
            out.println(".navbar .nav-link{color:#dbeafe;border-radius:8px;padding:8px 12px;}");
            out.println(".navbar .nav-link:hover{color:#fff;background:#293b70;}");
            out.println(".navbar .nav-link.active{color:#fff;background:#30477e;font-weight:600;}");
            out.println(".page-title{font-weight:750;letter-spacing:-.5px;}");
            out.println(".summary-card{border:0;border-radius:16px;box-shadow:0 5px 20px rgba(15,23,42,.06);}");
            out.println(".summary-label{color:#64748b;font-size:12px;font-weight:700;letter-spacing:.8px;}");
            out.println(".summary-amount{font-size:clamp(22px,3vw,29px);font-weight:750;overflow-wrap:anywhere;}");
            out.println(".income{color:#15803d;}");
            out.println(".expense{color:#dc2626;}");
            out.println(".savings{color:#1d4ed8;}");
            out.println(".table thead th{background:#eaf0f8;color:#334155;white-space:nowrap;font-size:13px;}");
            out.println(".table td{vertical-align:middle;}");
            out.println(".table td.description{min-width:150px;overflow-wrap:anywhere;}");
            out.println(".section-title{font-weight:700;}");
            out.println("footer{color:#64748b;}");
            out.println("@media(max-width:575.98px){.page-container{padding-top:24px!important;}.summary-amount{font-size:23px;}.navbar .btn{width:100%;}.welcome-text{font-size:13px;}}");
            out.println("</style>");

            out.println("</head>");
            out.println("<body>");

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

            out.println("<li class='nav-item'><a class='nav-link' href='"
                    + context + "/transactions'>Transactions</a></li>");

            out.println("<li class='nav-item'><a class='nav-link active' "
                    + "aria-current='page' href='" + context
                    + "/monthly-summary'>Monthly Summary</a></li>");

            out.println("<li class='nav-item ms-lg-2 my-2 my-lg-0'>");
            out.println("<a class='btn btn-warning btn-sm fw-semibold' href='"
                    + context + "/add-transaction.html'>+ Add Transaction</a>");
            out.println("</li>");

            out.println("<li class='nav-item ms-lg-3'>");
            out.println("<span class='navbar-text welcome-text me-lg-2'>Hi, "
                    + fullName + "</span>");
            out.println("</li>");

            out.println("<li class='nav-item ms-lg-2 my-2 my-lg-0'>");
            out.println("<form action='" + context
                    + "/logout' method='post' class='m-0'>");
            out.println("<button type='submit' class='btn btn-outline-light btn-sm w-100'>Logout</button>");
            out.println("</form></li>");

            out.println("</ul>");
            out.println("</div>");
            out.println("</div>");
            out.println("</nav>");

            out.println("<main class='container page-container py-5'>");

            // Page heading
            out.println("<div class='d-flex flex-column flex-md-row "
                    + "justify-content-between align-items-md-center gap-2 mb-4'>");
            out.println("<div>");
            out.println("<h1 class='page-title h2 mb-2'>Monthly Summary</h1>");
            out.println("<p class='text-secondary mb-0'>Track your income, expenses and savings month by month.</p>");
            out.println("</div>");
            out.println("<span class='badge rounded-pill text-bg-light border px-3 py-2 align-self-start'>"
                    + escapeHtml(monthName) + "</span>");
            out.println("</div>");

            // Month selector
            out.println("<div class='card summary-card mb-4'>");
            out.println("<div class='card-body p-3 p-md-4'>");
            out.println("<form action='" + context
                    + "/monthly-summary' method='get' class='row g-3 align-items-end'>");

            out.println("<div class='col-12 col-md-7 col-lg-5'>");
            out.println("<label for='month' class='form-label fw-semibold'>Select month</label>");
            out.println("<input type='month' id='month' name='month' "
                    + "class='form-control form-control-lg' value='"
                    + month + "' required>");
            out.println("</div>");

            out.println("<div class='col-12 col-md-auto'>");
            out.println("<button type='submit' class='btn btn-primary btn-lg w-100'>View Summary</button>");
            out.println("</div>");

            out.println("</form>");
            out.println("</div>");
            out.println("</div>");

            // Summary cards
            out.println("<div class='row g-3 g-lg-4'>");

            out.println("<div class='col-12 col-md-4'>");
            out.println("<div class='card summary-card h-100'><div class='card-body p-4'>");
            out.println("<div class='summary-label'>MONTHLY INCOME</div>");
            out.println("<div class='summary-amount income mt-3'>"
                    + currency.format(income) + "</div>");
            out.println("<p class='text-secondary small mb-0 mt-3'>Total money received</p>");
            out.println("</div></div></div>");

            out.println("<div class='col-12 col-md-4'>");
            out.println("<div class='card summary-card h-100'><div class='card-body p-4'>");
            out.println("<div class='summary-label'>MONTHLY EXPENSES</div>");
            out.println("<div class='summary-amount expense mt-3'>"
                    + currency.format(expenses) + "</div>");
            out.println("<p class='text-secondary small mb-0 mt-3'>Total money spent</p>");
            out.println("</div></div></div>");

            out.println("<div class='col-12 col-md-4'>");
            out.println("<div class='card summary-card h-100'><div class='card-body p-4'>");
            out.println("<div class='summary-label'>MONTHLY SAVINGS</div>");
            out.println("<div class='summary-amount savings mt-3'>"
                    + currency.format(savings) + "</div>");
            out.println("<p class='text-secondary small mb-0 mt-3'>Income minus expenses</p>");
            out.println("</div></div></div>");

            out.println("</div>");

            // Transaction history for the selected month
            out.println("<div class='card summary-card mt-4'>");
            out.println("<div class='card-body p-3 p-md-4'>");

            out.println("<div class='d-flex flex-column flex-sm-row "
                    + "justify-content-between align-items-sm-center gap-2 mb-3'>");
            out.println("<h2 class='section-title h5 mb-0'>Monthly Transactions</h2>");
            out.println("<span class='text-secondary small'>"
                    + transactions.size() + " record(s)</span>");
            out.println("</div>");

            out.println("<div class='table-responsive'>");
            out.println("<table class='table table-hover align-middle mb-0'>");
            out.println("<thead><tr>");
            out.println("<th>ID</th><th>Type</th><th>Category</th>");
            out.println("<th>Amount</th><th>Description</th><th>Date</th>");
            out.println("</tr></thead><tbody>");

            if (transactions.isEmpty()) {
                out.println("<tr><td colspan='6' class='text-center py-5'>");
                out.println("<div class='fw-semibold text-secondary'>No transactions found</div>");
                out.println("<div class='small text-secondary mt-1'>There are no records for "
                        + escapeHtml(monthName) + ".</div>");
                out.println("</td></tr>");
            } else {
                for (Transaction t : transactions) {

                    boolean isIncome =
                            "INCOME".equals(t.getTransactionType());

                    String badgeClass = isIncome
                            ? "bg-success-subtle text-success-emphasis"
                            : "bg-danger-subtle text-danger-emphasis";

                    out.println("<tr>");
                    out.println("<td>" + t.getTransactionId() + "</td>");

                    out.println("<td><span class='badge rounded-pill "
                            + badgeClass + "'>"
                            + escapeHtml(t.getTransactionType())
                            + "</span></td>");

                    out.println("<td>" + escapeHtml(t.getCategory()) + "</td>");
                    out.println("<td class='fw-semibold'>"
                            + currency.format(t.getAmount()) + "</td>");
                    out.println("<td class='description'>"
                            + escapeHtml(t.getDescription()) + "</td>");
                    out.println("<td class='text-nowrap'>"
                            + t.getTransactionDate() + "</td>");
                    out.println("</tr>");
                }
            }

            out.println("</tbody></table>");
            out.println("</div>");
            out.println("</div>");
            out.println("</div>");

            // Bottom navigation actions
            out.println("<div class='mt-4 d-flex flex-column flex-sm-row gap-2'>");
            out.println("<a href='" + context
                    + "/dashboard' class='btn btn-outline-secondary'>Back to Dashboard</a>");
            out.println("<a href='" + context
                    + "/transactions' class='btn btn-outline-primary'>Transaction History</a>");
            out.println("</div>");

            out.println("</main>");
            out.println("<footer class='text-center py-4 small'>Finance and Expense Tracker</footer>");

            out.println("<script src='https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js'></script>");
            out.println("</body></html>");

        } catch (SQLException e) {
            log("Unable to load monthly financial summary", e);
            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Unable to load monthly summary. Check the Tomcat Console.");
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
