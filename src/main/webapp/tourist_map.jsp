<%@ page import="java.sql.*, java.net.URLEncoder, java.nio.charset.StandardCharsets, java.util.*" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<%
    String city = request.getParameter("city");
    if (city == null || city.trim().isEmpty()) {
        response.sendRedirect("map.jsp");
        return;
    }

    class Location {
        String placeName;
        double lat;
        double lng;
        String description;
    }

    List<Location> locations = new ArrayList<>();

    String url = "jdbc:mysql://localhost:3306/smarttouristguide";
    String user = "root";
    String password = "1234";
    Connection conn = null;
    PreparedStatement ps = null;
    ResultSet rs = null;
    try {
        Class.forName("com.mysql.cj.jdbc.Driver");
        conn = DriverManager.getConnection(url, user, password);

        String sql = "SELECT place_name, latitude, longitude, description FROM tourist_places WHERE city_name = ?";
        ps = conn.prepareStatement(sql);
        ps.setString(1, city);
        rs = ps.executeQuery();

        while(rs.next()) {
            Location loc = new Location();
            loc.placeName = rs.getString("place_name");
            loc.lat = rs.getDouble("latitude");
            loc.lng = rs.getDouble("longitude");
            loc.description = rs.getString("description");
            locations.add(loc);
        }
    } catch (Exception e) {
        out.println("<p style='color:red'>Database error: " + e.getMessage() + "</p>");
        e.printStackTrace(new java.io.PrintWriter(out));
    } finally {
        if(rs != null) try { rs.close(); } catch(Exception e) {}
        if(ps != null) try { ps.close(); } catch(Exception e) {}
        if(conn != null) try { conn.close(); } catch(Exception e) {}
    }

    if (locations.isEmpty()) {
%>
    <h3>No locations found for city <%=city%></h3>
    <a href="map.jsp">Back to city selection</a>
<%
        return;
    }

    // Center on first location
    Location centerLoc = locations.get(0);
    String centerCoords = centerLoc.lat + "," + centerLoc.lng;

    // Build the multi-marker query parameter for iframe src
    // Format: lat,lng+Label|lat,lng+Label|...
    StringBuilder multiMarkers = new StringBuilder();
    for (int i = 0; i < locations.size(); i++) {
        Location loc = locations.get(i);
        // URL encode placeName for safety
        String label = URLEncoder.encode(loc.placeName, StandardCharsets.UTF_8.toString()).replace("+", "%20");
        multiMarkers.append(loc.lat).append(",").append(loc.lng).append("+").append(label);
        if (i < locations.size() - 1) multiMarkers.append("|");
    }
%>

<html>
<head>
    <title>Map of <%=city%></title>
    <style>
        body {
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            background-color: #f4f7fa;
            margin: 0;
            padding: 30px 15px;
            color: #333;
            display: flex;
            flex-direction: column;
            align-items: center;
        }

        h2 {
            color: #2c3e50;
            margin-bottom: 25px;
            font-weight: 700;
            letter-spacing: 1.2px;
            text-transform: uppercase;
        }

        #map-container {
            width: 90%;
            max-width: 900px;
            height: 480px;
            border-radius: 12px;
            overflow: hidden;
            box-shadow: 0 6px 15px rgba(0,0,0,0.15);
            margin-bottom: 30px;
            border: 2px solid #2980b9;
        }

        iframe#map-iframe {
            width: 100%;
            height: 100%;
            border: none;
            display: block;
        }

        a {
            text-decoration: none;
            font-weight: 600;
            color: #2980b9;
            transition: color 0.3s ease;
            font-size: 1rem;
            margin-bottom: 20px;
        }

        a:hover {
            color: #1c5980;
        }

    </style>
</head>
<body>
    <h2>Tourist Places in <%=city%></h2>

    <div id="map-container">
        <iframe id="map-iframe" allowfullscreen 
                src="https://maps.google.com/maps?q=<%=multiMarkers.toString()%>&z=12&output=embed"></iframe>
    </div>

    <a href="map.jsp">&larr; Back to city selection</a>
</body>
</html>
