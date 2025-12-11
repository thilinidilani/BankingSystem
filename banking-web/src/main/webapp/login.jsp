<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>Banking System | Login</title>
</head>
<body>

<h1>Login to Your Bank Account</h1>

<form method="POST" action="${pageContext.request.contextPath}/login">
    <table>
        <tr>
            <th>Email</th>
            <td>
                <input type="email" name="email" required />
            </td>
        </tr>
        <tr>
            <th>Password</th>
            <td>
                <input type="number" name="contact" required />
            </td>
        </tr>
        <tr>
            <td colspan="2">
                <input type="submit" value="Login" />
            </td>
        </tr>
    </table>
</form>

<c:if test="${not empty errorMessage}">
    <p style="color: red;">${errorMessage}</p>
</c:if>

</body>
</html>
