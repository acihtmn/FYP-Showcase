<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Project Submission | FYP-Showcase</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<jsp:include page="header.jsp" />

<main>
    <h1>Project Submission</h1>
    <p class="sub">Save your project as a draft, or submit it for evaluation.</p>

    <c:if test="${not empty errorMessage}">
        <div class="card err"><c:out value="${errorMessage}" /></div>
    </c:if>
    <c:if test="${not empty successMessage}">
        <div class="card"><c:out value="${successMessage}" /></div>
    </c:if>

    <form class="card" action="${ctx}/submission" method="post">
        <input type="hidden" name="projectId" value="${project.projectId}">

        <label>Project title</label>
        <input type="text" name="projectTitle" value="<c:out value='${project.projectTitle}'/>" required>

        <label>Technology domain</label>
        <select name="domainId" required>
            <option value="">Select domain</option>
            <c:forEach var="d" items="${domains}">
                <option value="${d.domainId}" ${project.domainId == d.domainId ? 'selected' : ''}><c:out value="${d.domainName}" /></option>
            </c:forEach>
        </select>

        <label>Project year</label>
        <input type="number" name="projectYear" min="2000" max="2100" value="${project.projectYear}" required>

        <label>Supervisor name</label>
        <input type="text" name="supervisorName" value="<c:out value='${project.supervisorName}'/>" required>

        <label>Description</label>
        <textarea name="description" rows="5" required><c:out value="${project.description}" /></textarea>

        <label>Demo link (optional)</label>
        <input type="url" name="demoLink" value="<c:out value='${project.demoLink}'/>" placeholder="https://">

        <div class="demo">
            <button class="btn alt" type="submit" name="action" value="save">Save draft</button>
            <button class="btn" type="submit" name="action" value="submit">Submit project</button>
            <c:if test="${not empty project.projectId and project.projectId != 0}">
                <button class="btn alt" type="submit" name="action" value="delete" formnovalidate
                        onclick="return confirm('Delete this project?');">Delete</button>
            </c:if>
        </div>
    </form>
</main>
</body>
</html>