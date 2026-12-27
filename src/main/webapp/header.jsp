<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<nav>
    <b>FYP-Showcase</b>

    <c:if test="${not empty sessionScope.loggedUser}">
        <a href="${ctx}/dashboard">Dashboard</a>
    </c:if>

    <a href="${ctx}/showcase">FYP Showcase</a>

    <c:if test="${sessionScope.loggedUser.role == 'STUDENT'}">
        <a href="${ctx}/submission">Project Submission</a>
    </c:if>

    <c:choose>
        <c:when test="${empty sessionScope.loggedUser}">
            <a href="${ctx}/login.jsp">Login</a>
            <span class="role">Guest</span>
        </c:when>
        <c:otherwise>
            <a href="${ctx}/logout">Logout</a>
            <span class="role">
                ${sessionScope.loggedUser.role == 'LECTURER' ? 'Lecturer' : 'Student'}
            </span>
        </c:otherwise>
    </c:choose>
</nav>