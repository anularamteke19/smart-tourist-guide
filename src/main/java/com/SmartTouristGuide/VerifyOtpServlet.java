package com.SmartTouristGuide;


import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.*;

@WebServlet("/VerifyOtpServlet")
public class VerifyOtpServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String phone = request.getParameter("phone");
        String enteredOtp = request.getParameter("otp");

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/smarttouristguide?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC",
                "root", "1234");

            String query = "SELECT otp, otp_expiry FROM users WHERE phone_number = ?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, phone);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int actualOtp = rs.getInt("otp");
                Timestamp expiryTime = rs.getTimestamp("otp_expiry");
                Timestamp currentTime = new Timestamp(System.currentTimeMillis());

                if (currentTime.after(expiryTime)) {
                    // OTP expired
                    response.getWriter().println("<script>alert('❌ OTP has expired. Please register again.'); window.location='register.html';</script>");
                } else if (Integer.toString(actualOtp).equals(enteredOtp)) {
                    // OTP matched ✅
                    // Optional: clear the OTP to prevent reuse
                    PreparedStatement clearOtp = con.prepareStatement("UPDATE users SET otp = NULL, otp_expiry = NULL WHERE phone_number = ?");
                    clearOtp.setString(1, phone);
                    clearOtp.executeUpdate();

                    response.sendRedirect("otpSuccess.html");
                } else {
                    // Wrong OTP
                    response.getWriter().println("<script>alert('❌ Incorrect OTP. Please try again.'); window.location='verifyotp.html?phone=" + phone + "';</script>");
                }
            } else {
                response.getWriter().println("<script>alert('❌ Phone number not found.'); window.location='register.html';</script>");
            }

            con.close();
        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println("<script>alert('Server error: " + e.getMessage().replace("'", "") + "'); window.location='register.html';</script>");
        }
    }
}


