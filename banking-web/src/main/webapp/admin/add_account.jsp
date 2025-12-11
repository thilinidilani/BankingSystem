<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>Admin | Add Account</title>
</head>
<body>

<h1>Admin | Add Account</h1>
<form method="POST" action="${pageContext.request.contextPath}/admin/add_account">
    <table>
        <tr>
            <th>Customer ID</th>
            <td><input type="text" name="customer_id" required></td>
        </tr>
        <tr>
            <th>Account Type</th>
            <td>
                <select name="account_type">
                    <option value="SAVINGS">Savings</option>
                    <option value="CHECKING">Checking</option>
                    <option value="LOAN">Loan</option>
                </select>
            </td>
        </tr>
        <tr>
            <th>Initial Balance</th>
            <td><input type="number" name="balance" step="0.01" required></td>
        </tr>
        <tr>
            <th>Status</th>
            <td>
                <select name="status">
                    <option value="ACTIVE">Active</option>
                    <option value="INACTIVE">Inactive</option>
                </select>
            </td>
        </tr>
        <tr>
            <td colspan="2">
                <input type="submit" value="Create Account">
            </td>
        </tr>
    </table>
</form>

</body>
</html>
