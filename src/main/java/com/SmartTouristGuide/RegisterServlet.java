package com.SmartTouristGuide;

import java.io.IOException;
import java.sql.*;
import java.util.Random;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import com.SmartTouristGuide.utils.HashUtil;

@WebServlet("/RegisterServlet")
public class RegisterServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String hashedPassword = HashUtil.getSHA256Hash(password);
        String phone = request.getParameter("phone");
        String userType = request.getParameter("usertype");

        // ✅ Generate 6-digit OTP
        int otp = 100000 + new Random().nextInt(900000);
        System.out.println("=====================================");
        System.out.println("📱 OTP for " + phone + " is: " + otp);
        System.out.println("🕐 Valid for 5 minutes only.");
        System.out.println("=====================================");

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/smarttouristguide?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC",
                    "root", "1234");

            // (Optional debug) Print current database
            ResultSet rs = con.createStatement().executeQuery("SELECT DATABASE()");
            if (rs.next()) {
                System.out.println("✅ Connected to database: " + rs.getString(1));
            }

            String query = "INSERT INTO users (username, password, phone_number, usertype, otp, otp_expiry) " +
                           "VALUES (?, ?, ?, ?, ?, NOW() + INTERVAL 5 MINUTE)";

            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, username);
            ps.setString(2, hashedPassword);
            ps.setString(3, phone);
            ps.setString(4, userType);
            ps.setInt(5, otp);

            int rowsInserted = ps.executeUpdate();
            con.close();

            if (rowsInserted > 0) {
                
            	response.sendRedirect("verifyotp.html?phone=" + phone);

            } else {
                response.getWriter().println("<script>alert('Registration failed. Please try again.'); window.location='register.html';</script>");
            }

        } catch (SQLIntegrityConstraintViolationException dupEx) {
            // ✅ If phone number already registered
            response.getWriter().println("<script>alert('Phone number already registered.'); window.location='register.html';</script>");
        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println("<script>alert('Error: " + e.getMessage().replace("'", "") + "'); window.location='register.html';</script>");
        }
    }
}
