package com.SmartTouristGuide;

import com.SmartTouristGuide.utils.DBConnection;
import com.SmartTouristGuide.utils.HashUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.*;

@WebServlet("/LoginServlet")
public class LoginServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String phone = request.getParameter("phone");
        String userType = request.getParameter("usertype");
        String password = request.getParameter("password");

        // Null check before trimming
        if (phone == null || userType == null || password == null) {
            response.getWriter().println("<script>alert('❌ Please fill all fields.'); window.location='login.html';</script>");
            return;
        }

        phone = phone.trim();
        userType = userType.trim().toLowerCase();
        password = password.trim();

        String hashedPassword = HashUtil.getSHA256Hash(password);

        try (Connection con = DBConnection.getConnection()) {

            String query = "SELECT * FROM users WHERE phone_number = ? AND LOWER(usertype) = ?";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setString(1, phone);
            pst.setString(2, userType);
            ResultSet rs = pst.executeQuery();

            if (!rs.next()) {
                response.getWriter().println("<script>alert('❌ User not found! Please register.'); window.location='login.html';</script>");
                return;
            }

            String storedPassword = rs.getString("password");

            if (storedPassword != null && storedPassword.equals(hashedPassword)) {
                HttpSession session = request.getSession();
                session.setAttribute("phone", phone);
                session.setAttribute("usertype", userType);

                // ✅ Redirect user to trip planner page after successful login
                response.sendRedirect("tripPlanner.jsp");
            } else {
                response.getWriter().println("<script>alert('❌ Incorrect password.'); window.location='login.html';</script>");
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println("<script>alert('⚠️ Login error: " + e.getMessage().replace("'", "") + "'); window.location='login.html';</script>");
        }
    }
}
