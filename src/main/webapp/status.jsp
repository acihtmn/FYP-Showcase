<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="user" value="${sessionScope.loggedUser}" />
<c:set var="isLecturer" value="${user.role == 'LECTURER'}" />
<c:set var="isOwner" value="${not empty user and user.userId == project.studentId}" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Status | FYP-Showcase</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<jsp:include page="header.jsp" />

<main>
    <h1>Project Detail and Status</h1>

    <c:if test="${not empty errorMessage}">
        <div class="card err"><c:out value="${errorMessage}" /></div>
    </c:if>
    <c:if test="${not empty successMessage}">
        <div class="card"><c:out value="${successMessage}" /></div>
    </c:if>

    <c:choose>
        <c:when test="${empty project}">
            <div class="card"><p>Project not found.</p></div>
        </c:when>
        <c:otherwise>
            <div class="card">
                <h2><c:out value="${project.projectTitle}" /></h2>
                <p><span class="tag"><c:out value="${project.status}" /></span></p>
                <p><b>Student:</b> <c:out value="${project.studentName}" /></p>
                <p><b>Year:</b> ${project.projectYear}</p>
                <p><b>Supervisor:</b> <c:out value="${project.supervisorName}" /></p>
                <p><c:out value="${project.description}" /></p>
                <c:if test="${fn:startsWith(project.demoLink, 'http')}">
                    <a class="btn alt" href="<c:out value='${project.demoLink}'/>" target="_blank" rel="noopener">View demo</a>
                </c:if>
                <c:if test="${isOwner and project.status == 'DRAFT'}">
                    <a class="btn" href="${ctx}/submission?projectId=${project.projectId}">Edit draft</a>
                </c:if>
            </div>

            <c:if test="${isLecturer or isOwner}">
                <div class="card">
                    <h2>Evaluation result</h2>
                    <c:choose>
                        <c:when test="${empty evaluation}">
                            <p>Not evaluated yet.</p>
                        </c:when>
                        <c:otherwise>
                            <table>
                                <tr><th>Criterion</th><th>Score</th></tr>
                                <tr><td>Prototype</td><td>${evaluation.prototypeScore}</td></tr>
                                <tr><td>Report</td><td>${evaluation.reportScore}</td></tr>
                                <tr><td>Presentation</td><td>${evaluation.presentationScore}</td></tr>
                            </table>
                            <p class="total">Final score: ${evaluation.finalScore}</p>
                        </c:otherwise>
                    </c:choose>
                </div>
            </c:if>

            <c:if test="${isLecturer}">
                <div class="card">
                    <h2>Lecturer actions</h2>
                    <a class="btn" href="${ctx}/evaluate?projectId=${project.projectId}">Evaluate</a>
                    <form action="${ctx}/publication" method="post">
                        <input type="hidden" name="projectId" value="${project.projectId}">
                        <label>Publication status</label>
                        <select name="status">
                            <option value="PUBLISHED" ${project.status == 'PUBLISHED' ? 'selected' : ''}>Published</option>
                            <option value="HIDDEN" ${project.status == 'HIDDEN' ? 'selected' : ''}>Hidden</option>
                        </select>
                        <button class="btn" type="submit">Update status</button>
                    </form>
                </div>
            </c:if>
        </c:otherwise>
    </c:choose>
</main>
</body>
</html>