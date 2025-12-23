<%@ page language="java" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Trip Dashboard</title>
    <style>
        body {
            font-family: 'Poppins', sans-serif;
            background: #f3fdfc;
            text-align: center;
            padding: 40px;
        }
        h1 {
            color: #00796b;
        }
        .buttons {
            display: grid;
            grid-template-columns: repeat(2, 1fr);
            gap: 20px;
            max-width: 600px;
            margin: auto;
            margin-top: 30px;
        }
        a {
            display: block;
            padding: 18px;
            background: #00bcd4;
            color: white;
            text-decoration: none;
            border-radius: 14px;
            font-size: 16px;
            font-weight: bold;
            transition: 0.3s;
        }
        a:hover {
            background: #008ba3;
        }
    </style>
</head>
<body>
    <h1> Welcome, <%= request.getParameter("name") %> </h1>
    <p>Your trip to <b><%= request.getParameter("place") %></b> is planned!</p>

    <div class="buttons">
        <a href="itineraryPlanner.jsp"> Itinerary Planner</a>
        <a href="activities.jsp"> Activities</a>
        <a href="localMarkets.jsp"> Local Markets</a>
        <a href="WeatherInfoServlet"> Weather Info</a>
        <a href="restaurants.jsp"> Restaurants</a>
        <a href="cultureFest.jsp">Culture & Festivals</a>
    </div>
</body>
</html>
