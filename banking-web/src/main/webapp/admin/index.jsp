<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page import="javax.naming.InitialContext" %>
<%@ page import="lk.jiat.bank.ejb.session.AccountService" %>
<%@ page import="lk.jiat.bank.ejb.entity.Account" %>
<%@ page import="javax.naming.NamingException" %>
<%@ page import="java.util.List" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>Admin | Dashboard</title>
</head>
<body>

<h1>Admin | Dashboard</h1>
<a href="${pageContext.request.contextPath}/admin/add_account.jsp">Add Account</a>

<h2>All Accounts</h2>
<%
    try {
        InitialContext ic = new InitialContext();
        AccountService accountService = (AccountService) ic.lookup("java:global/banking-system/banking-ejb/AccountService!lk.jiat.bank.ejb.session.AccountService");
        List<Account> accounts = accountService.getAllAccounts();
        pageContext.setAttribute("accounts", accounts);
    } catch (NamingException e) {
        throw new RuntimeException(e);
    }
%>

<table border="1" cellpadding="5">
    <tr>
        <th>ID</th>
        <th>Customer</th>
        <th>Type</th>
        <th>Balance</th>
        <th>Status</th>
        <th>Actions</th>
    </tr>
    <c:forEach var="account" items="${accounts}">
        <tr>
            <td>${account.id}</td>
            <td>${account.customer.name}</td>
            <td>${account.accountType}</td>
            <td>${account.balance}</td>
            <td>${account.status}</td>
<%--            <td>--%>
<%--                <a href="${pageContext.request.contextPath}/admin/delete_account?aid=${account.id}">Delete</a>--%>
<%--            </td>--%>
        </tr>
    </c:forEach>
</table>

</body>
</html>
