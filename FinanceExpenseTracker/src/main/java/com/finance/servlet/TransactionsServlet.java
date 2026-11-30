
package com.finance.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.text.NumberFormat;
import java.util.Locale;

import com.finance.dao.TransactionDAO;
import com.finance.model.Transaction;
import com.finance.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/transactions")
public class TransactionsServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws IOException, ServletException {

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
        String context = request.getContextPath();


		String type = request.getParameter("type");
		String fromDate = request.getParameter("fromDate");
		String toDate = request.getParameter("toDate");
		String search = request.getParameter("search");
		
		if (search == null) {
		    search = "";
		} else {
		    search = search.trim();
		}

        response.setContentType("text/html;charset=UTF-8");
        response.setHeader("Cache-Control", "no-store");

        try {
            TransactionDAO dao = new TransactionDAO();



            if (search == null) {
                search = "";
            } else {
                search = search.trim();
            }

            List<Transaction> transactions =
                    new java.util.ArrayList<>(
                            dao.getFilteredTransactions(
                                    type, fromDate, toDate, userId));

            if (!search.isEmpty()) {
                String keyword = search.toLowerCase(Locale.ROOT);

                transactions.removeIf(t ->
                        !(t.getCategory() != null
                                && t.getCategory().toLowerCase(Locale.ROOT)
                                        .contains(keyword))
                        && !(t.getDescription() != null
                                && t.getDescription().toLowerCase(Locale.ROOT)
                                        .contains(keyword))
                );
            }
			
            int pageSize = 10;
            int totalRecords = transactions.size();

            int totalPages = Math.max(
                    1, (int) Math.ceil(totalRecords / (double) pageSize)
            );

            int page = 1;

            try {
                page = Integer.parseInt(request.getParameter("page"));
            } catch (NumberFormatException | NullPointerException e) {
                page = 1;
            }

            page = Math.max(1, Math.min(page, totalPages));

            int start = (page - 1) * pageSize;
            int end = Math.min(start + pageSize, totalRecords);

            List<Transaction> pageTransactions =
                    new java.util.ArrayList<>(
                            transactions.subList(start, end)
                    );

            NumberFormat currency = NumberFormat.getCurrencyInstance(
                    new Locale("en", "IN"));

            var out = response.getWriter();

            out.println("<!DOCTYPE html>");
            out.println("<html lang='en'>");
            out.println("<head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<meta name='viewport' content='width=device-width, initial-scale=1'>");
            out.println("<title>Transactions | Finance Tracker</title>");
            out.println("<link href='https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css' rel='stylesheet'>");

            out.println("<style>");
            out.println("body{background:#f5f7fb;font-family:Arial,sans-serif;color:#172033;}");
            out.println(".navbar{background:#172554;}");
            out.println(".navbar-brand{font-weight:700;letter-spacing:.2px;}");
            out.println(".navbar .nav-link{color:#dbeafe;border-radius:8px;padding:9px 12px;margin:0 2px;}");
            out.println(".navbar .nav-link:hover,.navbar .nav-link.active{background:#263b70;color:#fff;}");
            out.println(".navbar-toggler{border-color:#94a3b8;}");
            out.println(".navbar-toggler:focus{box-shadow:0 0 0 .2rem #93c5fd;}");
            out.println(".main-card{border:0;border-radius:16px;box-shadow:0 5px 20px rgba(15,23,42,.06);}");
            out.println(".page-title{font-weight:750;letter-spacing:-.5px;}");
            out.println(".table thead th{background:#eaf0f8;color:#334155;white-space:nowrap;font-size:13px;}");
            out.println(".table td{vertical-align:middle;}");
            out.println(".income-badge{background:#dcfce7;color:#166534;}");
            out.println(".expense-badge{background:#fee2e2;color:#991b1b;}");
            out.println(".table-responsive{border-radius:10px;}");
            out.println(".table td.description{min-width:150px;overflow-wrap:anywhere;}");
            out.println("@media(max-width:575.98px){.page-heading{align-items:flex-start!important;}.filter-actions .btn{flex:1;}.table{font-size:13px;}}");
            out.println("</style>");

            out.println("</head>");
            out.println("<body>");

            // Responsive navigation bar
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

            out.println("<li class='nav-item'><a class='nav-link' href='"
                    + context + "/dashboard'>Dashboard</a></li>");

            out.println("<li class='nav-item'><a class='nav-link active' "
                    + "aria-current='page' href='" + context
                    + "/transactions'>Transactions</a></li>");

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
            out.println("</form></li>");

            out.println("</ul></div></div></nav>");

            // Page heading
            out.println("<main class='container py-4 py-md-5'>");

            out.println("<div class='page-heading d-flex flex-wrap "
                    + "justify-content-between align-items-center gap-3 mb-4'>");
            out.println("<div>");
            out.println("<div class='text-primary small fw-semibold text-uppercase mb-2'>Your Finances</div>");
            out.println("<h1 class='page-title h2 mb-2'>Transaction History</h1>");
            out.println("<p class='text-secondary mb-0'>View and manage your income and expenses.</p>");
            out.println("</div>");
            out.println("<a class='btn btn-primary fw-semibold' href='"
                    + context + "/add-transaction.html'>+ Add Transaction</a>");
            out.println("</div>");

            // Filters
            out.println("<div class='card main-card mb-4'>");
            out.println("<div class='card-body p-3 p-md-4'>");
            out.println("<h2 class='h5 fw-bold mb-3'>Filter Transactions</h2>");
            out.println("<form action='" + context + "/transactions' method='get'>");
            out.println("<div class='row g-3 align-items-end'>");

            out.println("<div class='col-12 col-md-4'>");
            out.println("<label for='type' class='form-label'>Transaction Type</label>");
            out.println("<select id='type' name='type' class='form-select'>");

            out.println("<option value='ALL' "
                    + ("ALL".equals(type) || type == null ? "selected" : "")
                    + ">All Transactions</option>");
            out.println("<option value='INCOME' "
                    + ("INCOME".equals(type) ? "selected" : "")
                    + ">Income</option>");
            out.println("<option value='EXPENSE' "
                    + ("EXPENSE".equals(type) ? "selected" : "")
                    + ">Expense</option>");

            out.println("</select></div>");

            out.println("<div class='col-12 col-md-3'>");
            out.println("<label for='fromDate' class='form-label'>From Date</label>");
            out.println("<input type='date' id='fromDate' name='fromDate' "
                    + "class='form-control' value='" + escapeHtml(fromDate) + "'>");
            out.println("</div>");

            out.println("<div class='col-12 col-md-3'>");
            out.println("<label for='toDate' class='form-label'>To Date</label>");
            out.println("<input type='date' id='toDate' name='toDate' "
                    + "class='form-control' value='" + escapeHtml(toDate) + "'>");
            out.println("</div>");
            
            out.println("<div class='col-12 col-md-6 col-lg-3'>");
            out.println("<label for='search' class='form-label'>Search category/description</label>");
            out.println("<input type='search' id='search' name='search' "
                    + "class='form-control' "
                    + "placeholder='e.g. Food, salary...' "
                    + "value='" + escapeHtml(search) + "'>");
            out.println("</div>");

            out.println("<div class='col-12 col-md-2 d-flex gap-2 filter-actions'>");
            out.println("<button type='submit' class='btn btn-primary flex-grow-1'>Apply</button>");
            out.println("<a href='" + context
                    + "/transactions' class='btn btn-outline-secondary'>Reset</a>");
            out.println("</div>");

            out.println("</div></form></div></div>");

            // Transaction table
            out.println("<div class='card main-card'>");
            out.println("<div class='card-body p-2 p-md-4'>");

            out.println("<div class='d-flex justify-content-between align-items-center "
                    + "flex-wrap gap-2 mb-3 px-2 px-md-0'>");
            out.println("<h2 class='h5 fw-bold mb-0'>Your Transactions</h2>");
            out.println("<span class='badge text-bg-light border'>"
            		+ totalRecords + " record(s)</span>");
            out.println("</div>");

            out.println("<div class='table-responsive'>");
            out.println("<table class='table table-hover align-middle mb-0'>");
            out.println("<thead><tr>");
            out.println("<th>ID</th><th>Type</th><th>Category</th>");
            out.println("<th>Amount</th><th>Description</th>");
            out.println("<th>Date</th><th>Actions</th>");
            out.println("</tr></thead><tbody>");

            if (totalRecords == 0) {
                out.println("<tr><td colspan='7' class='text-center text-secondary py-5'>");
                out.println("<div class='fw-semibold mb-2'>No transactions found</div>");
                out.println("<div class='small mb-3'>Try changing your filters or add a transaction.</div>");
                out.println("<a class='btn btn-sm btn-primary' href='" + context
                        + "/add-transaction.html'>Add Transaction</a>");
                out.println("</td></tr>");
            } else {
            	for (Transaction t : pageTransactions) {
                    boolean isIncome =
                            "INCOME".equals(t.getTransactionType());

                    String badgeClass = isIncome
                            ? "income-badge" : "expense-badge";

                    out.println("<tr>");
                    out.println("<td>" + t.getTransactionId() + "</td>");

                    out.println("<td><span class='badge rounded-pill "
                            + badgeClass + "'>"
                            + escapeHtml(t.getTransactionType())
                            + "</span></td>");

                    out.println("<td>" + escapeHtml(t.getCategory()) + "</td>");
                    out.println("<td class='fw-semibold text-nowrap'>"
                            + currency.format(t.getAmount()) + "</td>");
                    out.println("<td class='description'>"
                            + escapeHtml(t.getDescription()) + "</td>");
                    out.println("<td class='text-nowrap'>"
                            + t.getTransactionDate() + "</td>");

                    out.println("<td class='text-nowrap'>");

                    out.println("<a class='btn btn-sm btn-outline-primary me-1' href='"
                            + context + "/edit-transaction?id="
                            + t.getTransactionId() + "'>Edit</a>");

                    out.println("<form action='" + context
                            + "/delete-transaction' method='post' "
                            + "onsubmit=\"return confirm('Delete this transaction?');\" "
                            + "style='display:inline;'>");

                    out.println("<input type='hidden' name='id' value='"
                            + t.getTransactionId() + "'>");

                    out.println("<button type='submit' "
                            + "class='btn btn-sm btn-outline-danger'>Delete</button>");

                    out.println("</form>");
                    out.println("</td></tr>");
                }
            }

            out.println("</tbody></table></div></div></div>");
            
            if (totalPages > 1) {

                out.println("<nav class='mt-4' aria-label='Transaction pages'>");
                out.println("<ul class='pagination justify-content-center flex-wrap'>");

                // Previous button
                if (page > 1) {
                    out.println("<li class='page-item'>");
                    out.println("<a class='page-link' href='"
                            + context + "/transactions?page=" + (page - 1)
                            + "&type=" + (type == null ? "ALL" : type)
                            + "&fromDate=" + (fromDate == null ? "" : fromDate)
                            + "&toDate=" + (toDate == null ? "" : toDate)
                            + "&search=" + java.net.URLEncoder.encode(
                                    search, java.nio.charset.StandardCharsets.UTF_8)
                            + "'>Previous</a></li>");
                }

                // Page numbers
                for (int p = 1; p <= totalPages; p++) {
                    String active = (p == page) ? "active" : "";

                    out.println("<li class='page-item " + active + "'>");
                    out.println("<a class='page-link' href='"
                            + context + "/transactions?page=" + p
                            + "&type=" + (type == null ? "ALL" : type)
                            + "&fromDate=" + (fromDate == null ? "" : fromDate)
                            + "&toDate=" + (toDate == null ? "" : toDate)
                            + "&search=" + java.net.URLEncoder.encode(
                                    search, java.nio.charset.StandardCharsets.UTF_8)
                            + "'>" + p + "</a></li>");
                }

                // Next button
                if (page < totalPages) {
                    out.println("<li class='page-item'>");
                    out.println("<a class='page-link' href='"
                            + context + "/transactions?page=" + (page + 1)
                            + "&type=" + (type == null ? "ALL" : type)
                            + "&fromDate=" + (fromDate == null ? "" : fromDate)
                            + "&toDate=" + (toDate == null ? "" : toDate)
                            + "&search=" + java.net.URLEncoder.encode(
                                    search, java.nio.charset.StandardCharsets.UTF_8)
                            + "'>Next</a></li>");
                }

                out.println("</ul></nav>");
            }

            out.println("</main>");

            out.println("<footer class='text-center text-secondary py-4 small'>");
            out.println("Finance and Expense Tracker &copy; "
                    + java.time.Year.now().getValue());
            out.println("</footer>");

            out.println("<script src='https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js'></script>");
            out.println("</body></html>");

        } catch (SQLException | IllegalArgumentException e) {
            log("Unable to load transactions", e);
            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Unable to load transactions. Check the Tomcat Console.");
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
