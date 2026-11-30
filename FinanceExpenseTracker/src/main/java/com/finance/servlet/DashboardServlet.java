
package com.finance.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.List;
import com.finance.model.Transaction;

import com.finance.dao.TransactionDAO;
import com.finance.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        User user = (session == null) ? null
                : (session.getAttribute("user") instanceof User
                   ? (User) session.getAttribute("user") : null);

        if (user == null) {
            response.sendRedirect(
                    request.getContextPath() + "/login.html");
            return;
        }

        int userId = user.getUserId();
        String context = request.getContextPath();

        TransactionDAO dao = new TransactionDAO();

        try {
            double totalIncome = dao.getTotal("INCOME", userId);
            double totalExpenses = dao.getTotal("EXPENSE", userId);
            double balance = totalIncome - totalExpenses;
            List<Transaction> recentTransactions =
                    dao.getAllTransactions(userId);

            if (recentTransactions.size() > 5) {
                recentTransactions = new java.util.ArrayList<>(
                        recentTransactions.subList(0, 5));
            }

            NumberFormat currency = NumberFormat.getCurrencyInstance(
                    new Locale("en", "IN"));
            currency.setMinimumFractionDigits(2);
            currency.setMaximumFractionDigits(2);

            response.setContentType("text/html;charset=UTF-8");
            response.setHeader("Cache-Control", "no-store");

            var out = response.getWriter();

            out.println("<!DOCTYPE html>");
            out.println("<html lang='en'>");
            out.println("<head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<meta name='viewport' content='width=device-width, initial-scale=1'>");
            out.println("<title>Dashboard | Finance Tracker</title>");

            out.println("<link href='https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css' rel='stylesheet'>");

            out.println("<style>");
            out.println("body{background:#f5f7fb;font-family:Arial,sans-serif;color:#172033;}");
            out.println(".navbar{background:#172554;}");
            out.println(".navbar-brand{font-weight:700;letter-spacing:.2px;}");
            out.println(".navbar .nav-link{color:#dbeafe;border-radius:8px;padding:9px 12px;margin:0 2px;}");
            out.println(".navbar .nav-link:hover,.navbar .nav-link.active{background:#263b70;color:#fff;}");
            out.println(".navbar-toggler{border-color:#94a3b8;}");
            out.println(".navbar-toggler:focus{box-shadow:0 0 0 .2rem #93c5fd;}");
            out.println(".page-title{font-weight:750;letter-spacing:-.5px;}");
            out.println(".summary-card{border:0;border-radius:16px;box-shadow:0 5px 20px rgba(15,23,42,.06);}");
            out.println(".summary-card .card-body{padding:24px;}");
            out.println(".summary-label{color:#64748b;font-size:13px;font-weight:700;letter-spacing:.7px;}");
            out.println(".summary-amount{font-size:clamp(23px,2.5vw,30px);font-weight:750;overflow-wrap:anywhere;}");
            out.println(".income{color:#15803d;}.expense{color:#dc2626;}.balance{color:#1d4ed8;}");
            out.println(".action-card{transition:transform .15s ease,box-shadow .15s ease;}");
            out.println(".action-card:hover{transform:translateY(-2px);box-shadow:0 8px 24px rgba(15,23,42,.09);}");
            out.println(".welcome-text{color:#64748b;}");
            out.println("footer{color:#64748b;}");
            out.println("@media(max-width:575.98px){.summary-card .card-body{padding:19px;}.page-heading{align-items:flex-start!important;}.navbar .container{padding-left:16px;padding-right:16px;}}");
            out.println("@media(prefers-reduced-motion:reduce){.action-card{transition:none;}.action-card:hover{transform:none;}}");
            out.println("</style>");

            out.println("</head>");
            out.println("<body>");

            // Responsive navigation
            out.println("<nav class='navbar navbar-expand-lg navbar-dark sticky-top'>");
            out.println("<div class='container py-1'>");

            out.println("<a class='navbar-brand' href='" + context
                    + "/dashboard'>Finance Tracker</a>");

            out.println("<button class='navbar-toggler' type='button' "
                    + "data-bs-toggle='collapse' data-bs-target='#mainNav' "
                    + "aria-controls='mainNav' aria-expanded='false' "
                    + "aria-label='Toggle navigation'>");
            out.println("<span class='navbar-toggler-icon'></span>");
            out.println("</button>");

            out.println("<div class='collapse navbar-collapse' id='mainNav'>");

            out.println("<ul class='navbar-nav ms-auto align-items-lg-center gap-lg-1'>");

            out.println("<li class='nav-item'><a class='nav-link active' "
                    + "aria-current='page' href='" + context
                    + "/dashboard'>Dashboard</a></li>");

            out.println("<li class='nav-item'><a class='nav-link' href='"
                    + context + "/transactions'>Transactions</a></li>");

            out.println("<li class='nav-item'><a class='nav-link' href='"
                    + context + "/monthly-summary'>Monthly Summary</a></li>");

            out.println("<li class='nav-item my-2 my-lg-0 ms-lg-2'>");
            out.println("<a class='btn btn-warning btn-sm fw-semibold w-100' href='"
                    + context + "/add-transaction.html'>+ Add Transaction</a>");
            out.println("</li>");

            out.println("<li class='nav-item ms-lg-3 my-2 my-lg-0'>");
            out.println("<span class='text-white-50 small'>Welcome, "
                    + escapeHtml(user.getFullName()) + "</span>");
            out.println("</li>");

            out.println("<li class='nav-item ms-lg-2 my-2 my-lg-0'>");
            out.println("<form action='" + context
                    + "/logout' method='post' class='m-0'>");
            out.println("<button class='btn btn-outline-light btn-sm w-100' "
                    + "type='submit'>Logout</button>");
            out.println("</form>");
            out.println("</li>");

            out.println("</ul>");
            out.println("</div>");
            out.println("</div>");
            out.println("</nav>");

            // Dashboard content
            out.println("<main class='container py-4 py-md-5'>");

            out.println("<div class='page-heading d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4'>");
            out.println("<div>");
            out.println("<div class='text-primary small fw-semibold text-uppercase mb-2'>Personal Finance</div>");
            out.println("<h1 class='page-title h2 mb-2'>Dashboard</h1>");
            out.println("<p class='welcome-text mb-0'>Here's an overview of your finances.</p>");
            out.println("</div>");
            out.println("<a class='btn btn-primary fw-semibold' href='"
                    + context + "/add-transaction.html'>+ Add Transaction</a>");
            out.println("</div>");

            out.println("<div class='row g-3 g-lg-4'>");

            // Income card
            out.println("<div class='col-12 col-sm-6 col-lg-4'>");
            out.println("<div class='card summary-card h-100'><div class='card-body'>");
            out.println("<div class='summary-label'>TOTAL INCOME</div>");
            out.println("<div class='summary-amount income mt-3'>"
                    + currency.format(totalIncome) + "</div>");
            out.println("<p class='text-secondary small mb-0 mt-3'>Money received</p>");
            out.println("</div></div></div>");

            // Expenses card
            out.println("<div class='col-12 col-sm-6 col-lg-4'>");
            out.println("<div class='card summary-card h-100'><div class='card-body'>");
            out.println("<div class='summary-label'>TOTAL EXPENSES</div>");
            out.println("<div class='summary-amount expense mt-3'>"
                    + currency.format(totalExpenses) + "</div>");
            out.println("<p class='text-secondary small mb-0 mt-3'>Money spent</p>");
            out.println("</div></div></div>");

            // Balance card
            out.println("<div class='col-12 col-sm-12 col-lg-4'>");
            out.println("<div class='card summary-card h-100'><div class='card-body'>");
            out.println("<div class='summary-label'>CURRENT BALANCE</div>");
            out.println("<div class='summary-amount balance mt-3'>"
                    + currency.format(balance) + "</div>");
            out.println("<p class='text-secondary small mb-0 mt-3'>Income minus expenses</p>");
            out.println("</div></div></div>");

            out.println("</div>");

            // Quick actions

            // Recent Transactions
            out.println("<section class='mt-4 mt-lg-5'>");
            out.println("<div class='card summary-card'>");
            out.println("<div class='card-body p-3 p-md-4'>");

            out.println("<div class='d-flex flex-wrap justify-content-between "
                    + "align-items-center gap-2 mb-3'>");
            out.println("<div>");
            out.println("<h2 class='h4 fw-bold mb-1'>Recent Transactions</h2>");
            out.println("<p class='welcome-text mb-0 small'>Your latest five records.</p>");
            out.println("</div>");

            out.println("<a class='btn btn-outline-primary btn-sm' href='"
                    + context + "/transactions'>View All</a>");
            out.println("</div>");

            out.println("<div class='table-responsive'>");
            out.println("<table class='table table-hover align-middle mb-0'>");
            out.println("<thead><tr>");
            out.println("<th>Date</th>");
            out.println("<th>Category</th>");
            out.println("<th>Type</th>");
            out.println("<th class='text-end'>Amount</th>");
            out.println("</tr></thead><tbody>");

            if (recentTransactions.isEmpty()) {
                out.println("<tr><td colspan='4' class='text-center py-4 text-secondary'>");
                out.println("No transactions yet. Add your first transaction to get started.");
                out.println("</td></tr>");
            } else {
                for (Transaction t : recentTransactions) {
                    boolean isIncome =
                            "INCOME".equals(t.getTransactionType());

                    String badgeClass = isIncome
                            ? "bg-success-subtle text-success-emphasis"
                            : "bg-danger-subtle text-danger-emphasis";

                    String amountClass = isIncome ? "income" : "expense";
                    String sign = isIncome ? "+" : "−";

                    out.println("<tr>");

                    out.println("<td class='text-nowrap'>"
                            + t.getTransactionDate() + "</td>");

                    out.println("<td>" + escapeHtml(t.getCategory()) + "</td>");

                    out.println("<td><span class='badge rounded-pill "
                            + badgeClass + "'>"
                            + escapeHtml(t.getTransactionType())
                            + "</span></td>");

                    out.println("<td class='text-end fw-semibold " + amountClass + "'>"
                            + sign + currency.format(t.getAmount()) + "</td>");

                    out.println("</tr>");
                }
            }

            out.println("</tbody></table>");
            out.println("</div>");

            out.println("</div></div>");
            out.println("</section>");

            out.println("<section class='mt-4 mt-lg-5'>");
            out.println("<div class='d-flex flex-wrap justify-content-between align-items-end gap-2 mb-3'>");
            out.println("<div><h2 class='h4 fw-bold mb-1'>Quick Actions</h2>");
            out.println("<p class='welcome-text mb-0'>Manage your money in one place.</p></div>");
            out.println("</div>");

            out.println("<div class='row g-3'>");

            out.println("<div class='col-12 col-md-4'>");
            out.println("<div class='card summary-card action-card h-100'><div class='card-body'>");
            out.println("<h3 class='h6 fw-bold'>Add a transaction</h3>");
            out.println("<p class='text-secondary small'>Record new income or expenses.</p>");
            out.println("<a class='btn btn-primary w-100' href='" + context
                    + "/add-transaction.html'>Add Transaction</a>");
            out.println("</div></div></div>");

            out.println("<div class='col-12 col-md-4'>");
            out.println("<div class='card summary-card action-card h-100'><div class='card-body'>");
            out.println("<h3 class='h6 fw-bold'>Transaction history</h3>");
            out.println("<p class='text-secondary small'>Review and manage your records.</p>");
            out.println("<a class='btn btn-outline-primary w-100' href='" + context
                    + "/transactions'>View Transactions</a>");
            out.println("</div></div></div>");

            out.println("<div class='col-12 col-md-4'>");
            out.println("<div class='card summary-card action-card h-100'><div class='card-body'>");
            out.println("<h3 class='h6 fw-bold'>Monthly summary</h3>");
            out.println("<p class='text-secondary small'>Review your monthly finances.</p>");
            out.println("<a class='btn btn-outline-success w-100' href='" + context
                    + "/monthly-summary'>View Summary</a>");
            out.println("</div></div></div>");

            out.println("</div>");
            out.println("</section>");

            out.println("</main>");

            out.println("<footer class='text-center py-4 small'>");
            out.println("Finance and Expense Tracker &copy; " 
                    + java.time.Year.now().getValue());
            out.println("</footer>");

            out.println("<script src='https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js'></script>");
            out.println("</body></html>");

        } catch (SQLException e) {
            log("Unable to load dashboard data", e);
            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Unable to load dashboard data. Check the Tomcat Console.");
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
