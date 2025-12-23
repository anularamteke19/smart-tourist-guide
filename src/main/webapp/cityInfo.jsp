<%@ page import="java.sql.*,com.SmartTouristGuide.utils.DBConnection" %>
<%
    String city = request.getParameter("city"); // use city name
    String from = request.getParameter("from_date");
    String to = request.getParameter("to_date");
    String days = request.getParameter("days");
%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<title>City Details | Smart City</title>
<style>
body {font-family: 'Poppins', sans-serif; background:#f0f8ff; padding:20px;}
.container {max-width:900px; margin:auto;}
h2 {color:#00695c;}
.section {background:#fff; padding:15px; margin:15px 0; border-radius:10px; box-shadow:0 4px 10px rgba(0,0,0,0.1);}
.section h3 {margin-top:0;}
button {background:#00bcd4; color:white; border:none; padding:10px 15px; border-radius:8px; cursor:pointer;}
button:hover {background:#008ba3;}
iframe {border:0;}
</style>
</head>
<body>
<div class="container">
<h2>Trip Details</h2>
<div class="section">
<p>
<strong>From:</strong> <%=from%> 
<strong>To:</strong> <%=to%> 
<strong>Days:</strong> <%=days%>
</p>
</div>

<%
    if(city != null && !city.isEmpty()){
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement("SELECT * FROM tourist_places WHERE name=?");
            ps.setString(1, city);
            ResultSet rs = ps.executeQuery();
            if(rs.next()){
%>
<div class="section">
<h3>City: <%=rs.getString("name")%></h3>
<p><strong>Culture & Festivals:</strong> <%=rs.getString("culture")%></p>
<p><strong>Local Markets:</strong> <%=rs.getString("local_market")%></p>
<p><strong>Activities:</strong> <%=rs.getString("activities")%></p>
<p><strong>Map:</strong></p>
<iframe src="<%=rs.getString("map_url")%>" width="100%" height="400"></iframe>
</div>
<%
            } else {
%>
<p>No details found for <%=city%>.</p>
<%
            }
            rs.close();
            ps.close();
            con.close();
        } catch(Exception e){ 
            out.println("<p>Error: " + e.getMessage() + "</p>"); 
            e.printStackTrace();
        }
    } else {
%>
<p>No city selected.</p>
<%
    }
%>

</div>
</body>
</html>
