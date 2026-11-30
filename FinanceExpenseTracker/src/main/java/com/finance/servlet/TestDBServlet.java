
package com.finance.servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.DriverManager;

import com.finance.util.DBConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/test-db")
public class TestDBServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        var out = response.getWriter();

        out.println("<html><body>");
        out.println("<h2>Test Servlet Reached Successfully!</h2>");
        out.flush();


try {
    Class.forName("com.mysql.cj.jdbc.Driver");

    out.println("<h3>MySQL driver loaded successfully!</h3>");

    try (Connection con = DBConnection.getConnection()) {

        out.println("<h2>MySQL Connected Successfully!</h2>");

    }

} catch (Exception e) {

    log("Database connection error", e);

    out.println("<h2>MySQL Connection Failed</h2>");
    out.println("<pre>");
    e.printStackTrace(out);
    out.println("</pre>");
}


        out.println("</body></html>");
        out.flush();
    }
}
