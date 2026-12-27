<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="isLecturer" value="${sessionScope.loggedUser.role == 'LECTURER'}" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>FYP Showcase | FYP-Showcase</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<jsp:include page="header.jsp" />

<main>
    <h1>FYP Showcase</h1>
    <p class="sub">Browse and search final year projects.</p>

    <form class="card" action="${ctx}/showcase" method="get">
        <div class="grid">
            <div>
                <label>Keyword</label>
                <input type="text" name="keyword" value="<c:out value='${param.keyword}'/>" placeholder="Project title">
            </div>
            <div>
                <label>Technology domain</label>
                <select name="domainId">
                    <option value="">All domains</option>
                    <c:forEach var="d" items="${domains}">
                        <option value="${d.domainId}" ${param.domainId == d.domainId ? 'selected' : ''}><c:out value="${d.domainName}" /></option>
                    </c:forEach>
                </select>
            </div>
            <div>
                <label>Year</label>
                <input type="number" name="year" value="<c:out value='${param.year}'/>" placeholder="2026">
            </div>
            <c:if test="${isLecturer}">
                <div>
                    <label>Status</label>
                    <select name="status">
                        <option value="">All status</option>
                        <option value="SUBMITTED" ${param.status == 'SUBMITTED' ? 'selected' : ''}>Submitted</option>
                        <option value="EVALUATED" ${param.status == 'EVALUATED' ? 'selected' : ''}>Evaluated</option>
                        <option value="PUBLISHED" ${param.status == 'PUBLISHED' ? 'selected' : ''}>Published</option>
                        <option value="HIDDEN" ${param.status == 'HIDDEN' ? 'selected' : ''}>Hidden</option>
                    </select>
                </div>
            </c:if>
        </div>
        <button class="btn" type="submit">Search</button>
    </form>

    <div class="card">
        <c:choose>
            <c:when test="${empty projects}">
                <p>No projects found.</p>
            </c:when>
            <c:otherwise>
                <table>
                    <tr>
                        <th>Title</th>
                        <th>Student</th>
                        <th>Year</th>
                        <th>Status</th>
                        <th>Action</th>
                    </tr>
                    <c:forEach var="p" items="${projects}">
                        <tr>
                            <td><c:out value="${p.projectTitle}" /></td>
                            <td><c:out value="${p.studentName}" /></td>
                            <td>${p.projectYear}</td>
                            <td><span class="tag"><c:out value="${p.status}" /></span></td>
                            <td><a href="${ctx}/status?projectId=${p.projectId}">View</a></td>
                        </tr>
                    </c:forEach>
                </table>
            </c:otherwise>
        </c:choose>
    </div>
</main>
</body>
</html>