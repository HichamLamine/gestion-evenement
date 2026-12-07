<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Modifier un événement</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/pageAjouterEvenement.css">
</head>
<body>

    <%@ include file="navigation.jspf" %>

    <main>
        <h1>Modifier un événement</h1>
        <c:if test="${not empty message}"><p><c:out value="${message}"/></p></c:if>

        <form action="${pageContext.request.contextPath}/modifier-evenement" method="post">
            <input type="hidden" name="id" value="${event.id}">

            <label for="nom">Nom de l'événement</label>
            <input type="text" id="nom" name="nom" value="<c:out value='${event.title}'/>" required>

            <label for="date">Date</label>
            <input type="date" id="date" name="date" value="${event.date}" required>

            <label for="lieu">Lieu</label>
            <input type="text" id="lieu" name="lieu" value="<c:out value='${event.location}'/>" required>

            <label for="places">Nombre de places</label>
            <input type="number" id="places" name="places" min="1" value="${event.capacity}" required>

            <button type="submit">Enregistrer</button>
            <a href="${pageContext.request.contextPath}/events?id=${event.id}">Annuler</a>
        </form>
    </main>

</body>
</html>
