package com.SmartTouristGuide;

import java.io.BufferedReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.SmartTouristGuide.utils.DBConnection;

@WebServlet("/ChatServlet")
public class ChatServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {

        BufferedReader reader = request.getReader();
        StringBuilder jsonBuffer = new StringBuilder();
        String line;

        while ((line = reader.readLine()) != null) {
            jsonBuffer.append(line);
        }

        String json = jsonBuffer.toString();
        JsonObject obj = JsonParser.parseString(json).getAsJsonObject();
        String userQuery = obj.get("query").getAsString().toLowerCase();

        String reply = processMessage(userQuery);

        response.setContentType("application/json");
        response.getWriter().write("{\"reply\":\"" + reply.replace("\"", "'") + "\"}");
    }

    private String processMessage(String msg) {

        if (msg.equals("hello") || msg.equals("hi") || msg.equals("hey")) {
            return "Hello! How may I help you today?";
        }

        if (msg.contains("weather")) {
            return "Weather details are available in Weather Info section.";
        }

        if (msg.contains("market")) {
            return getMarketInfo(extractCity(msg));
        }

        if (msg.contains("festival")) {
            return getFestivalInfo(extractCity(msg));
        }

        if (msg.contains("place") || msg.contains("tourist") || msg.contains("best")) {
            return getPlaceInfo(extractCity(msg));
        }

        return "I didn't understand. Try typing: markets of goa, places in mumbai, festival of delhi.";
    }

    // ✅ Extract last word as city
    private String extractCity(String msg) {
        String[] words = msg.split(" ");
        return words[words.length - 1]; // "goa", "mumbai", "delhi"
    }

    private String getPlaceInfo(String city) {
        StringBuilder result = new StringBuilder();
        try {
            Connection con = DBConnection.getConnection();

            String sql = "SELECT * FROM tourist_places WHERE LOWER(city_name) LIKE ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, "%" + city + "%");

            ResultSet rs = ps.executeQuery();
            boolean found = false;

            while (rs.next()) {
                found = true;
                result.append(
                    "<b>" + rs.getString("place_name") + ", " + rs.getString("city_name") + "</b><br>" +
                    "Description: " + rs.getString("description") + "<br>" +
                    "Activities: " + rs.getString("activities") + "<br>" +
                    "Days Required: " + rs.getString("days_required") + "<br>" +
                    "Location: Lat " + rs.getString("latitude") + ", Long " + rs.getString("longitude") + "<br>" +
                    "<img src='" + rs.getString("image_url") + "' width='200'><br><br>"
                );
            }

            if (!found) return "No place found in " + city;
            return result.toString();

        } catch (Exception e) {
            e.printStackTrace();
            return "Database error.";
        }
    }

    private String getMarketInfo(String city) {
        StringBuilder result = new StringBuilder();
        try {
            Connection con = DBConnection.getConnection();

            String sql = "SELECT * FROM local_markets WHERE LOWER(city_name) LIKE ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, "%" + city + "%");

            ResultSet rs = ps.executeQuery();
            boolean found = false;

            while (rs.next()) {
                found = true;
                result.append(
                    "<b>Market: " + rs.getString("market_name") + "</b><br>" +
                    "City: " + rs.getString("city_name") + "<br>" +
                    "Description: " + rs.getString("description") + "<br>" +
                    "Address: " + rs.getString("address") + "<br>" +
                    "<img src='" + rs.getString("image_url") + "' width='200'><br><br>"
                );
            }

            if (!found) return "No markets found in " + city;
            return result.toString();

        } catch (Exception e) {
            e.printStackTrace();
            return "Database error.";
        }
    }

    private String getFestivalInfo(String city) {
        StringBuilder result = new StringBuilder();
        try {
            Connection con = DBConnection.getConnection();

            String sql = "SELECT * FROM culture_festivals WHERE LOWER(city_name) LIKE ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, "%" + city + "%");

            ResultSet rs = ps.executeQuery();
            boolean found = false;

            while (rs.next()) {
                found = true;
                result.append(
                    "<b>" + rs.getString("festival_name") + "</b><br>" +
                    "City: " + rs.getString("city_name") + "<br>" +
                    "Duration: " + rs.getString("duration_days") + " days<br>" +
                    "Description: " + rs.getString("description") + "<br>" +
                    "<img src='" + rs.getString("image_url") + "' width='200'><br><br>"
                );
            }

            if (!found) return "No festival found in " + city;
            return result.toString();

        } catch (Exception e) {
            e.printStackTrace();
            return "Database error.";
        }
    }
}
