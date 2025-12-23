<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.*" %>
<!DOCTYPE html>
<html>
<head>
    <title>Local Markets</title>
    <!-- Comic Neue Font -->
    <link href="https://fonts.googleapis.com/css2?family=Comic+Neue:wght@400;700&display=swap" rel="stylesheet">

    <style>
        body { 
            font-family: 'Comic Neue', cursive;
            background: #f5f6fa;  /* light soft background */
            margin: 0; 
            padding: 20px; 
            color: #2c3e50;
        }

        h1 {
            text-align: center;
            margin-bottom: 30px;
            font-weight: 700;
            font-size: 2.5em;
            color: #1a1a1a;
        }

        /* Search box */
        .search-box {
            text-align: center;
            margin-bottom: 30px;
        }

        .search-box select, .search-box button {
            padding: 12px 18px;
            border-radius: 12px;
            border: 1px solid #ccc;
            margin: 0 5px;
            font-size: 16px;
            cursor: pointer;
            font-family: 'Comic Neue', cursive;
        }

        .search-box button {
            background: #3498db;
            color: #fff;
            border: none;
            font-weight: 700;
            transition: background 0.3s;
        }

        .search-box button:hover {
            background: #217dbb;
        }

        /* Market card */
        .market-card {
            background: #fff;
            border-radius: 20px;
            padding: 25px;
            margin: 25px auto;
            width: 80%;
            box-shadow: 0 8px 20px rgba(0,0,0,0.1);
            transition: transform 0.3s, box-shadow 0.3s;
        }

        .market-card:hover {
            transform: translateY(-6px);
            box-shadow: 0 12px 25px rgba(0,0,0,0.15);
        }

        .market-card img {
            max-width: 100%;  /* fits inside card */
            height: auto;     /* keeps aspect ratio */
            border-radius: 15px;
            display: block;
            margin: 15px 0;
        }

        .map-btn {
            display: inline-block;
            background: #8e44ad;  /* purple button */
            color: #fff;
            padding: 12px 22px;
            border-radius: 12px;
            text-decoration: none;
            font-weight: 700;
            margin-top: 15px;
            transition: background 0.3s;
        }

        .map-btn:hover {
            background: #6c2d91;
        }

        p {
            line-height: 1.6;
            font-size: 1.05em;
        }

        /* No results message */
        .no-results {
            text-align: center;
            font-size: 1.5em;
            color: #7f8c8d;
            margin-top: 50px;
        }
    </style>
</head>
<body>

<h1>Explore Local Markets</h1>

<!-- Search Dropdown -->
<div class="search-box">
    <form method="get" action="LocalMarketServlet">
        <label for="city">Select City:</label>
        <select name="city" id="city">
            <option value="">-- Select City --</option>
            <%
                List<String> cities = (List<String>) request.getAttribute("cities");
                String selectedCity = (String) request.getAttribute("selectedCity");
                if (cities != null) {
                    for (String city : cities) {
                        String selected = (selectedCity != null && selectedCity.equals(city)) ? "selected" : "";
            %>
                        <option value="<%= city %>" <%= selected %>><%= city %></option>
            <%
                    }
                }
            %>
        </select>
        <button type="submit">Search</button>
    </form>
</div>

<!-- Market Results -->
<%
    List<Map<String, String>> markets = (List<Map<String, String>>) request.getAttribute("markets");
    if (markets != null && !markets.isEmpty()) {
        for (Map<String, String> market : markets) {
%>
    <div class="market-card">
        <h2><%= market.get("market_name") %> (<%= market.get("city_name") %>)</h2>
        
        <% if (market.get("image_url") != null && !market.get("image_url").isEmpty()) { %>
            <img src="<%= request.getContextPath() + "/" + market.get("image_url") %>" alt="Market Image">
        <% } %>
        
        <p><b>Address:</b> <%= market.get("address") %></p>
        <p><b>Description:</b> <%= market.get("description") %></p>
        <a class="map-btn" href="https://www.google.com/maps?q=<%= market.get("latitude") %>,<%= market.get("longitude") %>" target="_blank">
            View on Map
        </a>
    </div>
<%
        }
    } else {
%>
    <p class="no-results">No markets found for this city.</p>
<%
    }
%>

</body>
</html>
