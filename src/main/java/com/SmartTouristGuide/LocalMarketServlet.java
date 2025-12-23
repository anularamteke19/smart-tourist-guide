package com.SmartTouristGuide;

import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;
import java.util.*;

public class LocalMarketServlet extends HttpServlet {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/smarttouristguide";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "1234";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String selectedCity = request.getParameter("city");
        List<Map<String, String>> markets = new ArrayList<>();
        List<String> cities = new ArrayList<>();

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);

            // Fetch all distinct city names from local_markets
            String citySql = "SELECT DISTINCT city_name FROM local_markets";
            PreparedStatement cityStmt = conn.prepareStatement(citySql);
            ResultSet cityRs = cityStmt.executeQuery();
            while (cityRs.next()) {
                cities.add(cityRs.getString("city_name"));
            }

            // Fetch markets filtered by selected city
            if (selectedCity != null && !selectedCity.trim().isEmpty()) {
                String sql = "SELECT * FROM local_markets WHERE city_name = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, selectedCity);
                ResultSet rs = stmt.executeQuery();

                while (rs.next()) {
                    Map<String, String> market = new HashMap<>();
                    market.put("market_name", rs.getString("market_name"));
                    market.put("description", rs.getString("description"));
                    market.put("address", rs.getString("address"));
                    market.put("latitude", rs.getString("latitude"));
                    market.put("longitude", rs.getString("longitude"));
                    market.put("image_url", rs.getString("image_url"));
                    market.put("city_name", rs.getString("city_name"));
                    markets.add(market);
                }
            }

            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        request.setAttribute("cities", cities);
        request.setAttribute("markets", markets);
        request.setAttribute("selectedCity", selectedCity);
        RequestDispatcher dispatcher = request.getRequestDispatcher("/localMarkets.jsp");
        dispatcher.forward(request, response);
    }
}
