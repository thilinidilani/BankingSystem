<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
    <title>Banking System | Fund Transfer</title>
</head>
<body>

<h1>Transfer Funds</h1>

<!-- Display error message -->
<c:if test="${not empty errorMessage}">
    <p style="color: red;">${errorMessage}</p>
</c:if>

<form method="post" action="${pageContext.request.contextPath}/transaction">
    <table>
        <tr>
            <th>From Account</th>
            <td><input type="text" name="fromAccount" required /></td>
        </tr>
        <tr>
            <th>To Account</th>
            <td><input type="text" name="toAccount" required /></td>
        </tr>
        <tr>
            <th>Amount</th>
            <td><input type="text" name="amount" required /></td>
        </tr>
        <tr>
            <th>Description</th>
            <td><input type="text" name="description" /></td>
        </tr>
        <tr>
            <td colspan="2"><input type="submit" value="Transfer Funds" /></td>
        </tr>
    </table>
</form>

</body>
</html>

