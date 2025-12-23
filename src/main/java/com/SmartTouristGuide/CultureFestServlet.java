package com.SmartTouristGuide;

import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CultureFestServlet extends HttpServlet {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/smarttouristguide";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "1234";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        String searchCity = request.getParameter("city");
        if (searchCity != null) searchCity = searchCity.trim();

        try (PrintWriter out = response.getWriter()) {

            // HTML Header
            out.println("<!DOCTYPE html>");
            out.println("<html><head><title>Culture & Festivals</title>");
            out.println("<link href='https://fonts.googleapis.com/css2?family=Comic+Neue:wght@400;700&display=swap' rel='stylesheet'>");
            out.println("<link rel='stylesheet' href='" + request.getContextPath() + "/CSS/culture.css'>");
            out.println("</head><body>");
            out.println("<div class='container'>");
            out.println("<h1>Culture & Festivals of India</h1>");

            // Load JDBC Driver
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
            } catch (ClassNotFoundException e) {
                out.println("<p style='color:red;'>Error: MySQL JDBC Driver not found.</p>");
                return;
            }

            // Fetch all unique cities for dropdown
            List<String> cities = new ArrayList<>();
            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
                 PreparedStatement ps = conn.prepareStatement("SELECT DISTINCT city_name FROM culture_festivals");
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    cities.add(rs.getString("city_name"));
                }
            } catch (SQLException e) {
                out.println("<p style='color:red;'>Error fetching cities: " + e.getMessage() + "</p>");
            }

            // Dropdown form
            out.println("<form method='get' class='search-bar'>");
            out.println("<select name='city' required>");
            out.println("<option value=''>-- Select City --</option>");
            for (String city : cities) {
                if (city.equalsIgnoreCase(searchCity)) {
                    out.println("<option selected value='" + city + "'>" + city + "</option>");
                } else {
                    out.println("<option value='" + city + "'>" + city + "</option>");
                }
            }
            out.println("</select>");
            out.println("<button type='submit'>Search</button>");
            out.println("</form>");

            // Show festivals if a city is selected
            if (searchCity != null && !searchCity.isEmpty()) {
                List<Festival> festivals = new ArrayList<>();
                try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
                     PreparedStatement ps = conn.prepareStatement(
                             "SELECT * FROM culture_festivals WHERE LOWER(city_name)=LOWER(?)")) {

                    ps.setString(1, searchCity);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            festivals.add(new Festival(
                                    rs.getString("city_name"),
                                    rs.getString("festival_name"),
                                    rs.getString("description"),
                                    rs.getString("month"),
                                    rs.getInt("duration_days"),
                                    rs.getString("image_url"),
                                    rs.getString("highlights")
                            ));
                        }
                    }

                } catch (SQLException e) {
                    out.println("<p style='color:red;'>Error fetching festivals: " + e.getMessage() + "</p>");
                }

                if (festivals.isEmpty()) {
                    out.println("<p style='text-align:center;color:red;'>No festivals found for " + searchCity + ".</p>");
                } else {
                    for (Festival f : festivals) {
                        out.println("<div class='card'>");
                        if (f.imageUrl != null && !f.imageUrl.isEmpty()) {
                            out.println("<img src='" + request.getContextPath() + "/" + f.imageUrl +
                                    "' alt='" + f.festivalName + "' class='festival-img'/>");
                        }
                        out.println("<h2>" + f.festivalName + "</h2>");
                        out.println("<p><b>City:</b> " + f.cityName + "</p>");
                        out.println("<p><b>Description:</b> " + f.description + "</p>");
                        out.println("<p><b>Month:</b> " + f.month + " | <b>Duration:</b> " + f.durationDays + " day(s)</p>");
                        out.println("<p><b>Highlights:</b> " + f.highlights + "</p>");
                        out.println("</div>");
                    }
                }
            } else {
                out.println("<p style='text-align:center;color:#555;'>Please select a city above to view festivals.</p>");
            }

            // Back button
            out.println("<div class='back-btn'><a href='front.html'>Back</a></div>");
            out.println("</div></body></html>");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private class Festival {
        String cityName, festivalName, description, month, imageUrl, highlights;
        int durationDays;

        Festival(String cityName, String festivalName, String description, String month, int durationDays, String imageUrl, String highlights) {
            this.cityName = cityName;
            this.festivalName = festivalName;
            this.description = description;
            this.month = month;
            this.durationDays = durationDays;
            this.imageUrl = imageUrl;
            this.highlights = highlights;
        }
    }
}
