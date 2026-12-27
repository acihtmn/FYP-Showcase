<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Login Page | FYP-Showcase</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<jsp:include page="header.jsp" />

<main>
    <h1>Welcome to FYP-Showcase</h1>
    <p class="sub">Log in or create an account to submit or evaluate final year projects. Guests can browse published projects without logging in.</p>

    <c:if test="${not empty errorMessage}">
        <div class="card err"><c:out value="${errorMessage}" /></div>
    </c:if>
    <c:if test="${not empty successMessage}">
        <div class="card"><c:out value="${successMessage}" /></div>
    </c:if>

    <div class="grid">
        <form class="card" action="${pageContext.request.contextPath}/login" method="post">
            <h2>Log in</h2>
            <label>Email</label>
            <input type="email" name="email" placeholder="name@student.uitm.edu.my" required>
            <label>Password</label>
            <input type="password" name="password" placeholder="Password" required>
            <button class="btn" type="submit">Log in</button>
        </form>

        <form class="card" action="${pageContext.request.contextPath}/register" method="post">
            <h2>Register</h2>
            <label>Full name</label>
            <input type="text" name="fullName" placeholder="Full name" required>
            <label>Email</label>
            <input type="email" name="email" placeholder="Email" required>
            <label>Password</label>
            <input type="password" name="password" placeholder="At least 8 characters" minlength="8" required>
            <label>Confirm password</label>
            <input type="password" name="confirmPassword" placeholder="Re-enter password" minlength="8" required>
            <label>Register as</label>
            <select name="role">
                <option value="STUDENT">Student</option>
                <option value="LECTURER">Lecturer</option>
            </select>
            <button class="btn" type="submit">Create account</button>
        </form>
    </div>
</main>
</body>
</html>