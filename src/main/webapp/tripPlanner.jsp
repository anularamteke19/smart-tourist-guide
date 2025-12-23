<%@ page import="java.sql.*" %>
<%@ page import="java.util.*" %>
<%
    List<String> cities = new ArrayList<>();
    try {
        Class.forName("com.mysql.cj.jdbc.Driver");
        Connection conn = DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/smarttouristguide", "root", "1234");
        Statement stmt = conn.createStatement();

        // Fetch only distinct city names (main cities)
        ResultSet rs = stmt.executeQuery("SELECT DISTINCT city_name FROM tourist_places");

        while (rs.next()) {
            cities.add(rs.getString("city_name"));
        }

        rs.close();
        stmt.close();
        conn.close();
    } catch (Exception e) {
        e.printStackTrace();
    }
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Plan Your Trip | Smart City Indore</title>
    <style>
        body {
            font-family: 'Poppins', sans-serif;
            background: #f0f9f9;
            display: flex;
            justify-content: center;
            align-items: center;
            min-height: 100vh;
        }
        .form-box {
            background: white;
            padding: 30px;
            border-radius: 16px;
            width: 400px;
            box-shadow: 0px 8px 20px rgba(0,0,0,0.1);
        }
        h2 {
            text-align: center;
            color: #00796b;
        }
        label {
            font-weight: bold;
            margin-top: 12px;
            display: block;
        }
        input, select {
            width: 100%;
            padding: 10px;
            margin-top: 6px;
            border: 1.5px solid #b2dfdb;
            border-radius: 8px;
        }
        button {
            margin-top: 20px;
            width: 100%;
            padding: 12px;
            background: #00bcd4;
            color: white;
            font-weight: bold;
            border: none;
            border-radius: 10px;
            cursor: pointer;
        }
        button:hover {
            background: #008ba3;
        }
    </style>
    <script>
        function calculateDays() {
            const fromDate = new Date(document.getElementById('from_date').value);
            const toDate = new Date(document.getElementById('to_date').value);
            if(fromDate && toDate && toDate >= fromDate){
                const diffTime = toDate - fromDate;
                const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24)) + 1;
                document.getElementById('days').value = diffDays;
            } else {
                document.getElementById('days').value = '';
            }
        }
    </script>
</head>
<body>
    <div class="form-box">
        <h2>Plan Your Trip</h2>
        <form action="<%=request.getContextPath()%>/SaveTripServlet" method="post">
            <label>Name:</label>
            <input type="text" name="name" required>

            <label>From Date:</label>
            <input type="date" id="from_date" name="from_date" onchange="calculateDays()" required>

            <label>To Date:</label>
            <input type="date" id="to_date" name="to_date" onchange="calculateDays()" required>

            <label>Number of Days:</label>
            <input type="number" id="days" name="days" readonly required>

            <label>Choose City:</label>
            <select name="city" required>
                <option value="">-- Select a City --</option>
                <% for(String city : cities) { %>
                    <option value="<%=city%>"><%=city%></option>
                <% } %>
            </select>

            <button type="submit">Save & Continue</button>
        </form>
    </div>
</body>
</html>
