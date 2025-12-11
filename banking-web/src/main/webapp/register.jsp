<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>Banking System | Register</title>
</head>
<body>

<h1>Register as a New Customer</h1>

<form method="POST" action="${pageContext.request.contextPath}/register">
    <table>
        <tr>
            <th>Full Name</th>
            <td>
                <input type="text" name="name" required />
            </td>
        </tr>
        <tr>
            <th>Email Address</th>
            <td>
                <input type="email" name="email" required />
            </td>
        </tr>
        <tr>
            <th>Contact Number</th>
            <td>
                <input type="text" name="contact" pattern="\\d{10}" required />
            </td>
        </tr>
        <tr>
            <th>Password</th>
            <td>
                <input type="password" name="password" required />
            </td>
        </tr>
        <tr>
            <td colspan="2">
                <input type="submit" value="Register" />
            </td>
        </tr>
    </table>
</form>

<c:if test="${not empty errorMessage}">
    <p style="color:red">${errorMessage}</p>
</c:if>

</body>
</html>
