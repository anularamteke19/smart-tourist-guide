package com.SmartTouristGuide;

import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class SaveTripServlet extends HttpServlet {
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String name = req.getParameter("name");
        String fromDateStr = req.getParameter("from_date");
        String toDateStr = req.getParameter("to_date");
        String cityIdStr = req.getParameter("city_id");

        if(name == null || fromDateStr == null || toDateStr == null || cityIdStr == null ||
           name.isEmpty() || fromDateStr.isEmpty() || toDateStr.isEmpty() || cityIdStr.isEmpty()) {
            resp.getWriter().println("<script>alert('❌ Please fill all fields.'); window.location='tripPlanner.jsp';</script>");
            return;
        }

        try {
            LocalDate fromDate = LocalDate.parse(fromDateStr);
            LocalDate toDate = LocalDate.parse(toDateStr);

            if(toDate.isBefore(fromDate)) {
                resp.getWriter().println("<script>alert('❌ To Date cannot be before From Date.'); window.location='tripPlanner.jsp';</script>");
                return;
            }

            long days = ChronoUnit.DAYS.between(fromDate, toDate) + 1;

            Class.forName("com.mysql.cj.jdbc.Driver");
            try(Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/smarttouristguide","root","1234")) {
                String insertQuery = "INSERT INTO trip_planner(name, from_date, to_date, days, city_id) VALUES (?, ?, ?, ?, ?)";
                try(PreparedStatement ps = conn.prepareStatement(insertQuery)) {
                    ps.setString(1, name);
                    ps.setString(2, fromDateStr);
                    ps.setString(3, toDateStr);
                    ps.setLong(4, days);
                    ps.setInt(5, Integer.parseInt(cityIdStr));
                    ps.executeUpdate();
                }

                resp.sendRedirect("cityInfo.jsp?name=" + name +
                        "&city_id=" + cityIdStr +
                        "&from=" + fromDateStr +
                        "&to=" + toDateStr +
                        "&days=" + days);

            } catch(Exception e) {
                e.printStackTrace();
                resp.getWriter().println("<script>alert('⚠️ DB Error: " + e.getMessage().replace("'", "") + "'); window.location='tripPlanner.jsp';</script>");
            }

        } catch(Exception e) {
            e.printStackTrace();
            resp.getWriter().println("<script>alert('⚠️ Invalid dates.'); window.location='tripPlanner.jsp';</script>");
        }
    }
}
