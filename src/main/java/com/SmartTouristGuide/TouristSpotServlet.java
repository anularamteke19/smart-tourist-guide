package com.SmartTouristGuide;

import com.SmartTouristGuide.utils.DBConnection;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/TouristSpotServlet")
public class TouristSpotServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String location = request.getParameter("location");
        String searchTerm = request.getParameter("searchTerm");

        List<TouristPlace> places = new ArrayList<>();

        try (Connection con = DBConnection.getConnection()) {
            String sql = "SELECT * FROM tourist_places WHERE city = ?";
            if (searchTerm != null && !searchTerm.trim().isEmpty()) {
                sql += " AND name LIKE ?";
            }

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, location);

            if (searchTerm != null && !searchTerm.trim().isEmpty()) {
                ps.setString(2, "%" + searchTerm.trim() + "%");
            }

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                TouristPlace place = new TouristPlace();
                place.setName(rs.getString("name"));
                place.setDescription(rs.getString("description"));
                place.setImageUrl(rs.getString("image_url"));
                places.add(place);
            }

            request.setAttribute("touristPlaces", places);
            request.getRequestDispatcher("tourism.jsp").forward(request, response);

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println("<h3>Error loading tourist places.</h3>");
        }
    }
}
