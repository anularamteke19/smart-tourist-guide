<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Insert title here</title>
</head>
<body>
<%@ page import="java.sql.*" %>
<%
    ResultSet rs = (ResultSet) request.getAttribute("touristPlaces");
%>
<h2>🌍 Tourist Spots in <%= request.getParameter("location") %></h2>
<div style="display: flex; flex-wrap: wrap;">
    <%
        while(rs != null && rs.next()) {
    %>
    <div style="border: 1px solid #ccc; margin: 10px; padding: 15px; width: 300px; border-radius: 8px;">
        <h3><%= rs.getString("name") %></h3>
        <img src="<%= rs.getString("image_url") %>" alt="image" style="width: 100%; border-radius: 6px;">
        <p><%= rs.getString("description") %></p>
    </div>
    <%
        }
    %>
</div>

</body>
</html>