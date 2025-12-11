<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="javax.naming.InitialContext" %>
<%@ page import="javax.naming.NamingException" %>
<%@ page import="lk.jiat.bank.ejb.session.AccountService" %>
<%@ page import="lk.jiat.bank.ejb.entity.Account" %>
<%@ page import="java.util.List" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<html>
<head>
    <title>Online Banking System</title>
</head>
<body>

<h1>Welcome to Online Banking System</h1>

<!-- Show login/register if user not logged in -->
<c:if test="${empty pageContext.request.userPrincipal}">
    <a href="${pageContext.request.contextPath}/register.jsp">Register</a> |
    <a href="${pageContext.request.contextPath}/login.jsp">Login</a>
</c:if>

<!-- Show logout if user is logged in -->
<c:if test="${not empty pageContext.request.userPrincipal}">
    <a href="${pageContext.request.contextPath}/logout">Logout</a>
</c:if>

<%
    try {
        InitialContext ic = new InitialContext();
        AccountService accountService = (AccountService) ic.lookup(
                "java:global/banking-system/banking-ejb/AccountService!lk.jiat.bank.ejb.session.AccountService"
        );
        List<Account> accounts = accountService.getAllAccounts();
        pageContext.setAttribute("accounts", accounts);
    } catch (Exception e) {
        out.println("<p style='color:red;'>Error loading accounts: " + e.getMessage() + "</p>");
        pageContext.setAttribute("accounts", null);
    }
%>

<h2>All Accounts</h2>
<c:choose>
    <c:when test="${not empty accounts}">
        <table border="1" cellpadding="5">
            <tr>
                <th>ID</th>
                <th>Customer</th>
                <th>Account Type</th>
                <th>Balance</th>
                <th>Status</th>
            </tr>
            <c:forEach var="account" items="${accounts}">
                <tr>
                    <td>${account.id}</td>
                    <td>${account.customer.name}</td>
                    <td>${account.accountType}</td>
                    <td>${account.balance}</td>
                    <td>${account.status}</td>
                </tr>
            </c:forEach>
        </table>
    </c:when>
    <c:otherwise>
        <p>No accounts found or failed to load.</p>
    </c:otherwise>
</c:choose>

</body>
</html>
