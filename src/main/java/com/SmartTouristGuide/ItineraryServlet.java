package com.SmartTouristGuide;

import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;

public class ItineraryServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        String city = request.getParameter("city");

        try {
            // Load JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/smarttouristguide", "root", "1234");

            String sql = "SELECT place_name, description, activities, days_required " +
                         "FROM tourist_places WHERE LOWER(city_name)=LOWER(?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, city);
            ResultSet rs = ps.executeQuery();

            // HTML header
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<title>Your Itinerary</title>");
            
            // Google font
            out.println("<link href='https://fonts.googleapis.com/css2?family=Comic+Neue:wght@400;700&display=swap' rel='stylesheet'>");
            
            // External CSS with absolute path
            out.println("<link rel='stylesheet' type='text/css' href='" + request.getContextPath() + "/CSS/style.css'>");
            out.println("</head>");
            out.println("<body>");

            out.println("<h2> Itinerary for " + city + "</h2>");

            int totalDays = 0;
            boolean hasPlaces = false;

            while (rs.next()) {
                hasPlaces = true;

                String place = rs.getString("place_name");
                String desc = rs.getString("description");
                String activities = rs.getString("activities");
                if (activities == null || activities.trim().isEmpty()) {
                    activities = "Not available";
                }

                int days = rs.getInt("days_required");
                totalDays += days;

                // Place card
                out.println("<div class='place-card'>");
                out.println("<h3> " + place + "</h3>");
                out.println("<p><b>Description:</b> " + desc + "</p>");
                out.println("<p><b>Activities:</b> " + activities + "</p>");
                out.println("<p><b>Days Required:</b> " + days + "</p>");
                out.println("</div>");
            }

            if (hasPlaces) {
                out.println("<div class='total-days'> Total Estimated Days for " + city + ": " + totalDays + " days</div>");
            } else {
                out.println("<p style='text-align:center;color:red;'>No tourist places found for this city.</p>");
            }

            // Back button
            out.println("<a href='front.html' class='back-link'> Back</a>");
            out.println("</body></html>");

            // Close resources
            rs.close();
            ps.close();
            conn.close();

        } catch (Exception e) {
            out.println("<p style='color:red; text-align:center;'>Error: " + e.getMessage() + "</p>");
            e.printStackTrace();
        }
    }
}
