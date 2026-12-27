<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />

<%-- Default weights, replaced if the servlet sends its own --%>
<c:set var="wPrototype" value="40" />
<c:set var="wReport" value="30" />
<c:set var="wPresentation" value="30" />
<c:forEach var="w" items="${weights}">
    <c:if test="${w.criterion == 'Prototype'}"><c:set var="wPrototype" value="${w.weightPercentage}" /></c:if>
    <c:if test="${w.criterion == 'Report'}"><c:set var="wReport" value="${w.weightPercentage}" /></c:if>
    <c:if test="${w.criterion == 'Presentation'}"><c:set var="wPresentation" value="${w.weightPercentage}" /></c:if>
</c:forEach>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Evaluation Form | FYP-Showcase</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<jsp:include page="header.jsp" />

<main>
    <h1>Evaluation Form</h1>
    <p class="sub">Each score must be between 0 and 100.</p>

    <c:if test="${not empty errorMessage}">
        <div class="card err"><c:out value="${errorMessage}" /></div>
    </c:if>
    <c:if test="${not empty successMessage}">
        <div class="card"><c:out value="${successMessage}" /></div>
    </c:if>

    <c:if test="${not empty project}">
        <div class="card">
            <h2><c:out value="${project.projectTitle}" /></h2>
            <p><b>Student:</b> <c:out value="${project.studentName}" /></p>
        </div>
    </c:if>

    <form class="card" action="${ctx}/evaluate" method="post">
        <input type="hidden" name="projectId" value="${project.projectId}">

        <label>Prototype (${wPrototype}%)</label>
        <input type="number" name="prototypeScore" min="0" max="100" step="0.01"
               value="${evaluation.prototypeScore}" data-weight="${wPrototype}" required>

        <label>Report (${wReport}%)</label>
        <input type="number" name="reportScore" min="0" max="100" step="0.01"
               value="${evaluation.reportScore}" data-weight="${wReport}" required>

        <label>Presentation (${wPresentation}%)</label>
        <input type="number" name="presentationScore" min="0" max="100" step="0.01"
               value="${evaluation.presentationScore}" data-weight="${wPresentation}" required>

        <p>Final score preview: <span class="total" id="total">0.00</span></p>
        <button class="btn" type="submit">Save evaluation</button>
    </form>
</main>

<script>
    const inputs = document.querySelectorAll("input[data-weight]");
    function preview() {
        let total = 0;
        inputs.forEach(i => total += Number(i.value) * Number(i.dataset.weight) / 100);
        document.getElementById("total").textContent = total.toFixed(2);
    }
    inputs.forEach(i => i.addEventListener("input", preview));
    preview();
</script>
</body>
</html>