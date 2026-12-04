
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Registration Status</title>

    <link rel="stylesheet" href="register-success.css">
    <link rel="stylesheet" href="register-fail.css">
</head>

<body>

<%
String msg = (String) request.getAttribute("msg");

if (msg != null && msg.contains("successfully")) {
%>

    <div class="success-container">

        <div class="success-message">
            <%= msg %>
        </div>

        <%@ include file="login.html" %>

    </div>

<%
} else {
%>

    <div class="failure-container">

        <div class="failure-icon">&#10006;</div>

        <h2>Registration Failed!</h2>

        <p>
            <%= (msg != null) ? msg : "Please try again with valid details." %>
        </p>

        <a href="register.html" class="retry-btn">
            Try Again
        </a>

    </div>

<%
}
%>

</body>
</html>
