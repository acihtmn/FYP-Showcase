<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="role" value="${sessionScope.loggedUser.role}" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Dashboard | FYP-Showcase</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<jsp:include page="header.jsp" />

<main>
    <h1>Dashboard</h1>
    <p class="sub">Overview of project activity.</p>

    <c:if test="${empty sessionScope.loggedUser}">
        <div class="card"><p>Please <a href="${ctx}/login.jsp">log in</a> to view your dashboard.</p></div>
    </c:if>

    <c:if test="${role == 'STUDENT'}">
        <div class="grid">
            <div class="card kpi"><b>${empty stats.myProjectCount ? 0 : stats.myProjectCount}</b>My projects</div>
            <div class="card kpi"><b>${empty stats.myViews ? 0 : stats.myViews}</b>Views on my projects</div>
            <div class="card kpi"><b>${empty stats.latestScore ? '-' : stats.latestScore}</b>Latest final score</div>
        </div>
        <div class="card">
            <h2>My project status</h2>
            <table>
                <tr><th>Title</th><th>Status</th><th>Action</th></tr>
                <c:forEach var="p" items="${projects}">
                    <tr>
                        <td><c:out value="${p.projectTitle}" /></td>
                        <td><span class="tag"><c:out value="${p.status}" /></span></td>
                        <td><a href="${ctx}/status?projectId=${p.projectId}">View status</a></td>
                    </tr>
                </c:forEach>
            </table>
            <a class="btn" href="${ctx}/submission">Submit a new project</a>
        </div>
    </c:if>

    <c:if test="${role == 'LECTURER'}">
        <div class="grid">
            <div class="card kpi"><b>${empty stats.publishedCount ? 0 : stats.publishedCount}</b>Published projects</div>
            <div class="card kpi"><b>${empty stats.totalViews ? 0 : stats.totalViews}</b>Total project views</div>
            <div class="card kpi"><b>${empty stats.pendingCount ? 0 : stats.pendingCount}</b>Waiting for evaluation</div>
        </div>

        <div class="card">
            <h2>Waiting for evaluation</h2>
            <table>
                <tr><th>Project</th><th>Student</th><th>Action</th></tr>
                <c:forEach var="p" items="${projects}">
                    <tr>
                        <td><c:out value="${p.projectTitle}" /></td>
                        <td><c:out value="${p.studentName}" /></td>
                        <td><a href="${ctx}/status?projectId=${p.projectId}">Open</a></td>
                    </tr>
                </c:forEach>
            </table>
        </div>

        <div class="grid">
            <div class="card">
                <h2>Most viewed projects</h2>
                <table>
                    <tr><th>Project</th><th>Views</th></tr>
                    <c:forEach var="m" items="${stats.mostViewed}">
                        <tr><td><c:out value="${m.projectTitle}" /></td><td>${m.viewCount}</td></tr>
                    </c:forEach>
                </table>
            </div>
            <div class="card">
                <h2>Projects by technology domain</h2>
                <c:set var="maxDomain" value="1" />
                <c:forEach var="d" items="${stats.byDomain}">
                    <c:if test="${d.total > maxDomain}"><c:set var="maxDomain" value="${d.total}" /></c:if>
                </c:forEach>
                <c:forEach var="d" items="${stats.byDomain}">
                    <div><c:out value="${d.domainName}" /> (${d.total})</div>
                    <div class="bar" style="width:${d.total * 100 / maxDomain}%"></div>
                </c:forEach>
            </div>
        </div>

        <div class="card">
            <h2>Guest views per month</h2>
            <c:set var="maxViews" value="1" />
            <c:forEach var="g" items="${stats.guestViews}">
                <c:if test="${g.total > maxViews}"><c:set var="maxViews" value="${g.total}" /></c:if>
            </c:forEach>
            <c:forEach var="g" items="${stats.guestViews}">
                <div><c:out value="${g.month}" /> (${g.total})</div>
                <div class="bar" style="width:${g.total * 100 / maxViews}%"></div>
            </c:forEach>
        </div>
    </c:if>
</main>
</body>
</html>