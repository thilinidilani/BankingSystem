<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<html>
<head>
    <title>Account List - Banking System</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 20px; }
        table { border-collapse: collapse; width: 100%; }
        th, td { border: 1px solid #ddd; padding: 8px; text-align: left; }
        th { background-color: #f2f2f2; }
        .button { padding: 5px 10px; margin: 2px; cursor: pointer; }
    </style>
</head>
<body>
<h1>Banking System - Account List</h1>

<table>
    <thead>
    <tr>
        <th>Account Number</th>
        <th>Account Type</th>
        <th>Balance</th>
        <th>Interest Rate</th>
        <th>Customer</th>
        <th>Actions</th>
    </tr>
    </thead>
    <tbody>
    <c:forEach var="account" items="${accounts}">
        <tr>
            <td>${account.accountNumber}</td>
            <td>${account.accountType}</td>
            <td>${account.balance}</td>
            <td>${account.interestRate}%</td>
            <td>${account.customer.firstName} ${account.customer.lastName}</td>
            <td>
                <button class="button" onclick="viewTransactions('${account.accountNumber}')">
                    View Transactions
                </button>
            </td>
        </tr>
    </c:forEach>
    </tbody>
</table>

<script>
    function viewTransactions(accountNumber) {
        window.location.href = 'transactions?accountNumber=' + accountNumber;
    }
</script>
</body>
</html>
