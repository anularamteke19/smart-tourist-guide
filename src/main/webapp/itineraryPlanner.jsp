<%@ page import="java.sql.*" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>Plan Your Itinerary</title>
    <link href="https://fonts.googleapis.com/css2?family=Comic+Neue:wght@400;700&display=swap" rel="stylesheet">
    <style>
        /* General Body Styling */
        body {
            font-family: 'Comic Neue', cursive;
            background: linear-gradient(to right, #ffe6f0, #e0f7fa);
            margin: 0;
            padding: 0;
            min-height: 100vh;
        }

        /* Centered Card */
        .container {
            display: flex;
            justify-content: center;
            align-items: center;
            min-height: 100vh;
        }

        .box {
            background: #ffffffaa; /* semi-transparent white */
            padding: 30px 40px;
            border-radius: 20px;
            width: 400px;
            box-shadow: 0px 10px 20px rgba(0,0,0,0.1);
            text-align: center;
            transition: transform 0.3s ease, box-shadow 0.3s ease;
        }

        .box:hover {
            transform: translateY(-5px);
            box-shadow: 0px 15px 25px rgba(0,0,0,0.2);
        }

        h2 {
            color: #ff6f91;
            margin-bottom: 25px;
            font-size: 28px;
        }

        label {
            display: block;
            margin: 10px 0 5px;
            font-weight: bold;
            color: #333;
            font-size: 16px;
        }

        select {
            width: 100%;
            padding: 12px;
            border-radius: 10px;
            border: 1px solid #ccc;
            font-size: 16px;
            background: #fff8dc;
            transition: all 0.3s ease;
        }

        select:hover {
            border-color: #ff6f91;
            box-shadow: 0px 0px 8px rgba(255,111,145,0.3);
        }

        input[type=submit] {
            width: 100%;
            padding: 12px;
            margin-top: 20px;
            border-radius: 12px;
            border: none;
            background: linear-gradient(to right, #ffb347, #ffcc33);
            color: #fff;
            font-size: 18px;
            font-weight: bold;
            cursor: pointer;
            transition: all 0.3s ease;
        }

        input[type=submit]:hover {
            background: linear-gradient(to right, #ffcc33, #ffb347);
            transform: translateY(-3px);
        }

        /* Option Styling */
        option {
            padding: 8px;
            background-color: #fff8dc;
            color: #333;
        }

        /* Mobile responsiveness */
        @media screen and (max-width: 480px) {
            .box {
                width: 90%;
                padding: 20px;
            }
            h2 {
                font-size: 24px;
            }
            input[type=submit], select {
                font-size: 16px;
            }
        }
    </style>
</head>
<body>
<div class="container">
    <div class="box">
        <h2>🧳 Plan Your Itinerary</h2>
        <form action="ItineraryServlet" method="post">
        
            <label for="city">Select City:</label>
            <select name="city" id="city" required>
                <option value="">--Choose a city--</option>
                <%
                    try {
                        Class.forName("com.mysql.cj.jdbc.Driver");
                        Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/smarttouristguide", "root", "1234");
                        Statement stmt = conn.createStatement();
                        ResultSet rs = stmt.executeQuery("SELECT DISTINCT city_name FROM tourist_places");
                        while(rs.next()){
                            String city = rs.getString("city_name");
                %>
                            <option value="<%= city %>"><%= city %></option>
                <%
                        }
                        conn.close();
                    } catch(Exception e) {
                        out.println("<option>Error loading cities</option>");
                    }
                %>
            </select>
            <input type="submit" value="Generate Itinerary">
        </form>
    </div>
</div>
</body>
</html>
