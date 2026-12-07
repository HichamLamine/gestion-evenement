<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Mes inscriptions</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/pageMesInscription.css">
</head>
<body>

    <%@ include file="navigation.jspf" %>

    <h1>Mes inscriptions</h1>
        <c:if test="${not empty message}"><p><c:out value="${message}"/></p></c:if>
    <p>Voici les événements auxquels vous êtes inscrit.</p>

    <table>
        <tr>
            <th>Événement</th>
            <th>Date</th>
            <th>Lieu</th>
            <th>Action</th>
        </tr>

        <c:forEach var="event" items="${events}">
            <tr>
                <td><c:out value="${event.title}"/></td>
                <td>${event.date}</td>
                <td><c:out value="${event.location}"/></td>
                <td>
                    <form method="post" action="${pageContext.request.contextPath}/annuler">
                        <input type="hidden" name="eventId" value="${event.id}">
                        <button type="submit">Annuler</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
    </table>
    <c:if test="${empty events}"><p>Aucune inscription.</p></c:if>
</body>
</html>
