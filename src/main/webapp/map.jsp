<%@ page import="java.sql.*" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>Smart Tourist Guide - Select City</title>
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;600&display=swap" rel="stylesheet">
    <style>
        body {
            font-family: 'Poppins', sans-serif;
            background: linear-gradient(135deg, #74ebd5 0%, #ACB6E5 100%);
            margin: 0;
            padding: 0;
            min-height: 100vh;
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            color: #222;
        }
        header {
            margin-bottom: 40px;
            text-align: center;
        }
        header h1 {
            font-weight: 700;
            font-size: 3rem;
            margin: 0;
            color: #fff;
            text-shadow: 2px 2px 6px rgba(0,0,0,0.2);
        }
        header p {
            font-size: 1.2rem;
            color: #f0f0f0;
            margin-top: 5px;
        }
        form {
            background: #fff;
            padding: 30px 40px;
            border-radius: 15px;
            box-shadow: 0 8px 24px rgba(0,0,0,0.15);
            width: 350px;
            display: flex;
            flex-direction: column;
            gap: 25px;
        }
        label {
            font-weight: 600;
            font-size: 1.1rem;
            color: #333;
        }
        select {
            padding: 12px 15px;
            font-size: 1rem;
            border-radius: 10px;
            border: 2px solid #74ebd5;
            transition: border-color 0.3s ease;
        }
        select:focus {
            outline: none;
            border-color: #ACB6E5;
            box-shadow: 0 0 8px #ACB6E5;
        }
        button {
            background: #74ebd5;
            border: none;
            padding: 15px;
            font-size: 1.2rem;
            border-radius: 10px;
            color: #fff;
            font-weight: 700;
            cursor: pointer;
            box-shadow: 0 5px 15px rgba(116,235,213,0.5);
            transition: background 0.3s ease;
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 10px;
        }
        button:hover {
            background: #54c4bb;
            box-shadow: 0 8px 20px rgba(84,196,187,0.7);
        }
        button .emoji {
            font-size: 1.5rem;
        }
    </style>
</head>
<body>
    <header>
        <h1>🌍 WANDER SPHERE 🧭</h1>
        <p>Select a city to explore amazing places!</p>
    </header>

    <form action="tourist_map.jsp" method="get">
        <label for="city">Choose City:</label>
        <select name="city" id="city" required>
            <option value="">-- Select a city --</option>
            <%
                String url = "jdbc:mysql://localhost:3306/smarttouristguide";
                String user = "root";
                String password = "1234";

                Connection conn = null;
                Statement stmt = null;
                ResultSet rs = null;
                try {
                    Class.forName("com.mysql.cj.jdbc.Driver");
                    conn = DriverManager.getConnection(url, user, password);

                    String sql = "SELECT DISTINCT city_name FROM tourist_places ORDER BY city_name";
                    stmt = conn.createStatement();
                    rs = stmt.executeQuery(sql);

                    boolean hasCities = false;
                    while (rs.next()) {
                        hasCities = true;
                        String city = rs.getString("city_name");
            %>
                        <option value="<%=city%>"><%=city%></option>
            <%
                    }
                    if (!hasCities) {
            %>
                        <option disabled>No cities found in database</option>
            <%
                    }
                } catch (Exception e) {
                    out.println("<p style='color:red'>Database error: " + e.getMessage() + "</p>");
                    e.printStackTrace(new java.io.PrintWriter(out));
                } finally {
                    if (rs != null) try { rs.close(); } catch(Exception e) {}
                    if (stmt != null) try { stmt.close(); } catch(Exception e) {}
                    if (conn != null) try { conn.close(); } catch(Exception e) {}
                }
            %>
        </select>

        <button type="submit">
            <span class="emoji">🗺️</span> Show Map
        </button>
    </form>
</body>
</html>
