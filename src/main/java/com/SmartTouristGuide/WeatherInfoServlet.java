package com.SmartTouristGuide;

import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;
import java.net.*;
import java.util.Scanner;
import org.json.JSONObject;

public class WeatherInfoServlet extends HttpServlet {

    private static final String API_KEY = "f626b300e3d0729d3b1a0d10e5a02809";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        String searchCity = request.getParameter("searchCity");

        try (PrintWriter out = response.getWriter()) {

            out.println("<!DOCTYPE html>");
            out.println("<html><head><title>Weather Info</title>");

            // Google Font like Itinerary page
            out.println("<link href='https://fonts.googleapis.com/css2?family=Comic+Neue:wght@400;700&display=swap' rel='stylesheet'>");

            // External CSS if needed
            out.println("<link rel='stylesheet' href='css/weather.css'>");

            // Inline styles
            out.println("<style>");
            out.println("body {background-color: #cce7ff; font-family: 'Comic Neue', Arial, sans-serif;}");
            out.println(".container {width: 90%; max-width: 900px; margin: auto; padding: 20px;}");
            out.println(".search-bar {margin-bottom: 20px; display:flex; justify-content:center;}");
            out.println(".search-bar input[type='text'] {padding:8px; width:250px; border-radius:5px; border:1px solid #999;}");
            out.println(".search-bar button {padding:8px 15px; margin-left:10px; border:none; border-radius:5px; background:#0288d1; color:white; cursor:pointer;}");
            out.println(".card {background:white; padding:15px; margin:10px 0; border-radius:10px; box-shadow:0 4px 10px rgba(0,0,0,0.1); font-family: 'Comic Neue', Arial, sans-serif;}");
            out.println(".card h2 {margin-bottom:10px;}");
            out.println(".back-btn {text-align:center; margin-top:20px;}");
            out.println(".back-btn a {text-decoration:none; padding:10px 20px; background:#0288d1; color:white; border-radius:5px;}");
            out.println("</style>");
            out.println("</head><body>");
            out.println("<div class='container'>");
            out.println("<h1>Weather Information</h1>");

            // Search bar
            out.println("<div class='search-bar'>");
            out.println("<form method='get' action='WeatherInfoServlet'>");
            out.println("<input type='text' name='searchCity' placeholder='Enter city name' value='" + (searchCity != null ? searchCity : "") + "' required>");
            out.println("<button type='submit'>Search</button>");
            out.println("</form>");
            out.println("</div>");

            if (searchCity != null && !searchCity.trim().isEmpty()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                try (Connection conn = DriverManager.getConnection(
                        "jdbc:mysql://localhost:3306/smarttouristguide", "root", "1234");
                     PreparedStatement ps = conn.prepareStatement(
                             "SELECT place_name, latitude, longitude FROM tourist_places WHERE LOWER(city_name)=LOWER(?)")) {

                    ps.setString(1, searchCity.trim().toLowerCase());
                    try (ResultSet rs = ps.executeQuery()) {
                        boolean hasPlaces = false;

                        while (rs.next()) {
                            hasPlaces = true;
                            String place = rs.getString("place_name");
                            double lat = rs.getDouble("latitude");
                            double lon = rs.getDouble("longitude");

                            if (lat == 0 || lon == 0) {
                                out.println("<div class='card'><h2>" + place + "</h2><p>Location not available for weather info.</p></div>");
                                continue;
                            }

                            // API call
                            String apiUrl = "https://api.openweathermap.org/data/2.5/weather?lat=" + lat +
                                    "&lon=" + lon + "&units=metric&appid=" + API_KEY;

                            URL url = new URL(apiUrl);
                            HttpURLConnection connApi = (HttpURLConnection) url.openConnection();
                            connApi.setRequestMethod("GET");
                            connApi.setConnectTimeout(5000);
                            connApi.setReadTimeout(5000);

                            if (connApi.getResponseCode() == 200) {
                                try (Scanner sc = new Scanner(connApi.getInputStream())) {
                                    StringBuilder jsonResponse = new StringBuilder();
                                    while (sc.hasNext()) jsonResponse.append(sc.nextLine());

                                    JSONObject json = new JSONObject(jsonResponse.toString());
                                    String weatherDesc = json.getJSONArray("weather").getJSONObject(0).getString("description");
                                    double temp = json.getJSONObject("main").getDouble("temp");
                                    int humidity = json.getJSONObject("main").getInt("humidity");
                                    String rainAlert = json.has("rain") ? "Rain expected" : "No rain";

                                    out.println("<div class='card'>");
                                    out.println("<h2>" + place + "</h2>");
                                    out.println("<p><b>Temperature:</b> " + temp + " °C</p>");
                                    out.println("<p><b>Condition:</b> " + weatherDesc + "</p>");
                                    out.println("<p><b>Humidity:</b> " + humidity + " %</p>");
                                    out.println("<p><b>Rain Alert:</b> " + rainAlert + "</p>");
                                    out.println("</div>");
                                }
                            } else {
                                out.println("<div class='card'><h2>" + place + "</h2><p>Weather info not available.</p></div>");
                            }
                        }

                        if (!hasPlaces) {
                            out.println("<p style='text-align:center;color:red;'>No tourist places found in city: " + searchCity + "</p>");
                        }
                    }
                }
            }

            out.println("<div class='back-btn'><a href='front.html'>Back</a></div>");
            out.println("</div></body></html>");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
