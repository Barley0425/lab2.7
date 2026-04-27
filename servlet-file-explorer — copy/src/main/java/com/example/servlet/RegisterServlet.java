package com.example.servlet;

import com.example.db.DBException;
import com.example.service.UserService;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private UserService userService;

    @Override
    public void init() throws ServletException {
        try {
            userService = new UserService();
        } catch (DBException e) {
            throw new ServletException("Не удалось инициализировать UserService", e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String login = request.getParameter("login");
        String password = request.getParameter("password");
        String email = request.getParameter("email");

        boolean success = userService.register(login, password, email);

        if (success) {
            response.sendRedirect("register?success=1");
        } else {
            response.sendRedirect("register?error=1");
        }
    }

    @Override
    public void destroy() {
        if (userService != null) {
            userService.shutdown();
        }
    }
}