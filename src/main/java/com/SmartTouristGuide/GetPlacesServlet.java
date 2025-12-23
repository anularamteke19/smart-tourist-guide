package com.SmartTouristGuide;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.json.JSONArray;
import org.json.JSONObject;

@WebServlet("/getPlaces")
public class GetPlacesServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String city = request.getParameter("city");
        response.setContentType("application/json");

        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/smartcityproject", "root", "1234");
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM tourist_places WHERE city_name=?")) {
            
            ps.setString(1, city);
            ResultSet rs = ps.executeQuery();

            JSONArray placesArray = new JSONArray();
            while (rs.next()) {
                JSONObject place = new JSONObject();
                place.put("name", rs.getString("place_name"));
                place.put("lat", rs.getDouble("latitude"));
                place.put("lng", rs.getDouble("longitude"));
                place.put("description", rs.getString("description"));
                place.put("image", rs.getString("image_url"));
                placesArray.put(place);
            }
            response.getWriter().write(placesArray.toString());

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().write("[]");
        }
    }
}
