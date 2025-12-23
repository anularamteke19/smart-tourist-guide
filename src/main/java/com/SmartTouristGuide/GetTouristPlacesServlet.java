package com.SmartTouristGuide;



import com.google.gson.Gson;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.*;
import java.sql.*;
import java.util.*;

@WebServlet("/getTouristPlaces")
public class GetTouristPlacesServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String location = request.getParameter("location");
        List<Map<String, Object>> placesList = new ArrayList<>();

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/smarttouristguide", "root", "1234");

            PreparedStatement ps = conn.prepareStatement(
                    "SELECT name, description, latitude, longitude FROM tourist_places WHERE location_name = ?");
            ps.setString(1, location);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Map<String, Object> place = new HashMap<>();
                place.put("name", rs.getString("name"));
                place.put("description", rs.getString("description"));
                place.put("latitude", rs.getDouble("latitude"));
                place.put("longitude", rs.getDouble("longitude"));
                placesList.add(place);
            }

            rs.close();
            ps.close();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        response.setContentType("application/json");
        response.getWriter().write(new Gson().toJson(placesList));
    }
}
