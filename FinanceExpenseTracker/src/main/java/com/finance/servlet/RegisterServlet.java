
package com.finance.servlet;

import java.io.IOException;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.finance.dao.UserDAO;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        if (fullName == null || email == null || password == null
                || fullName.trim().isEmpty()
                || email.trim().isEmpty()
                || password.isEmpty()) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/register.html?error=empty");
            return;
        }

        fullName = fullName.trim();
        email = email.trim().toLowerCase();

        if (fullName.length() > 100 || email.length() > 150
                || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
                || password.length() < 8) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/register.html?error=invalid");
            return;
        }

        UserDAO dao = new UserDAO();

        try {
            dao.registerUser(fullName, email, password);

            response.sendRedirect(
                    request.getContextPath()
                    + "/login.html?registered=1");

        } catch (SQLException e) {

            if ("23000".equals(e.getSQLState())) {
                response.sendRedirect(
                        request.getContextPath()
                        + "/register.html?error=exists");
            } else {
                throw new ServletException(
                        "Unable to register user.", e);
            }
        }
    }
}
