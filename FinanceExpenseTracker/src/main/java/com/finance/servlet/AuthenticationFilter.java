
package com.finance.servlet;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import com.finance.model.User;

@WebFilter(urlPatterns = {
        "/dashboard",
        "/transactions",
        "/add-transaction",
        "/edit-transaction",
        "/delete-transaction",
        "/monthly-summary",
        "/test-db"
})
public class AuthenticationFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request,
            ServletResponse response,
            FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        HttpSession session = req.getSession(false);

        User user = null;

        if (session != null) {
            Object sessionUser = session.getAttribute("user");

            if (sessionUser instanceof User) {
                user = (User) sessionUser;
            }
        }

        if (user == null) {
            res.sendRedirect(
                    req.getContextPath() + "/login.html");
            return;
        }

        chain.doFilter(request, response);
    }
}
