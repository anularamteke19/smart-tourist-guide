<%@ page import="java.sql.*, java.util.*" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    // Database configuration
    String dbUrl = "jdbc:mysql://localhost:3306/smarttouristguide";
    String dbUser = "root";
    String dbPass = "1234";

    // City selected by user
    String selectedCity = request.getParameter("city");

    // Fetch distinct city names for dropdown
    Connection conn = null;
    Statement stmt = null;
    ResultSet rs = null;
    List<String> cityList = new ArrayList<>();
    try {
        Class.forName("com.mysql.cj.jdbc.Driver");
        conn = DriverManager.getConnection(dbUrl, dbUser, dbPass);

        stmt = conn.createStatement();
        rs = stmt.executeQuery("SELECT DISTINCT city_name FROM tourist_places ORDER BY city_name");
        while (rs.next()) {
            cityList.add(rs.getString("city_name"));
        }
    } catch (Exception e) {
        out.println("<p style='color:red;'>Error loading cities: " + e.getMessage() + "</p>");
    } finally {
        if (rs != null) try { rs.close(); } catch(Exception e) {}
        if (stmt != null) try { stmt.close(); } catch(Exception e) {}
        if (conn != null) try { conn.close(); } catch(Exception e) {}
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8" />
    <title>Tourism Guide 🌏</title>
    <style>
        body {
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            background: #eef2f7;
            margin: 0; padding: 20px;
            color: #333;
        }
        .container {
            max-width: 1000px;
            margin: auto;
            background: white;
            padding: 25px 30px;
            border-radius: 12px;
            box-shadow: 0 12px 28px rgba(0,0,0,0.15);
        }
        h1 {
            color: #2980b9;
            margin-bottom: 30px;
            text-align: center;
        }
        form#city-select-form {
            text-align: center;
            margin-bottom: 40px;
        }
        select#city {
            padding: 12px;
            font-size: 1.1rem;
            border-radius: 10px;
            border: 2px solid #2980b9;
            width: 250px;
            cursor: pointer;
        }
        .place {
            margin-bottom: 40px;
            padding-bottom: 25px;
            border-bottom: 1px solid #ddd;
            display: flex;
            gap: 20px;
        }
        .place img {
            width: 320px;
            height: 220px;
            object-fit: cover;
            border-radius: 12px;
            box-shadow: 0 6px 12px rgba(0,0,0,0.1);
        }
        .place-details {
            flex-grow: 1;
        }
        .place h2 {
            margin: 0 0 12px 0;
            color: #34495e;
        }
        .description {
            margin-bottom: 12px;
            color: #555;
            font-size: 1.05rem;
            line-height: 1.5;
            max-width: 600px;
        }
        .btn-map {
            display: inline-block;
            margin-top: 10px;
            padding: 10px 18px;
            background-color: #27ae60;
            color: white;
            font-weight: 700;
            border-radius: 8px;
            text-decoration: none;
            transition: background-color 0.3s ease;
        }
        .btn-map:hover {
            background-color: #1e8449;
        }
        .no-data {
            text-align: center;
            font-weight: 600;
            color: #e74c3c;
            margin-top: 20px;
        }
    </style>
</head>
<body>
    <div class="container">
        <h1>Tourism Guide 🌏</h1>
        <form id="city-select-form" method="get" action="tourism.jsp">
            <select id="city" name="city" required onchange="this.form.submit()">
                <option value="">-- Select a city --</option>
                <% for(String c : cityList) { %>
                    <option value="<%=c%>" <%= c.equals(selectedCity) ? "selected" : "" %>><%=c%></option>
                <% } %>
            </select>
        </form>

        <%
            if(selectedCity == null || selectedCity.trim().isEmpty()) {
        %>
            <p class="no-data">Please select a city to view tourist places.</p>
        <%
            } else {
                Connection conn2 = null;
                PreparedStatement psPlaces = null;
                ResultSet rsPlaces = null;

                try {
                    Class.forName("com.mysql.cj.jdbc.Driver");
                    conn2 = DriverManager.getConnection(dbUrl, dbUser, dbPass);

                    String sqlPlaces = "SELECT place_name, description, image_url FROM tourist_places WHERE city_name = ? ORDER BY place_name";
                    psPlaces = conn2.prepareStatement(sqlPlaces);
                    psPlaces.setString(1, selectedCity);
                    rsPlaces = psPlaces.executeQuery();

                    while(rsPlaces.next()) {
                        String placeName = rsPlaces.getString("place_name");
                        String description = rsPlaces.getString("description");
                        String imageUrl = rsPlaces.getString("image_url");
        %>
        <div class="place">
            <img src="<%= (imageUrl != null && !imageUrl.trim().isEmpty()) ? imageUrl : "images/default_place.jpg" %>" alt="<%=placeName%>" />
            <div class="place-details">
                <h2><%=placeName%></h2>
                <p class="description"><%=description%></p>

                <a class="btn-map" href="tourist_map.jsp?city=<%=java.net.URLEncoder.encode(selectedCity, "UTF-8")%>&place=<%=java.net.URLEncoder.encode(placeName, "UTF-8")%>">View on Map</a>
            </div>
        </div>
        <%
                    }
                } catch(Exception e) {
                    out.println("<p style='color:red;'>Error loading places: " + e.getMessage() + "</p>");
                    e.printStackTrace(new java.io.PrintWriter(out));
                } finally {
                    if(rsPlaces != null) try { rsPlaces.close(); } catch(Exception e) {}
                    if(psPlaces != null) try { psPlaces.close(); } catch(Exception e) {}
                    if(conn2 != null) try { conn2.close(); } catch(Exception e) {}
                }
            }
        %>
    </div>
</body>
</html>
