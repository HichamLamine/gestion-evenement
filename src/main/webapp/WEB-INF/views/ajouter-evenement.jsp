<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Ajouter un événement</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/pageAjouterEvenement.css">
</head>
<body>

    <%@ include file="navigation.jspf" %>

    <main>
        <h1>Ajouter un événement</h1>
        <c:if test="${not empty message}"><p><c:out value="${message}"/></p></c:if>

        <form action="${pageContext.request.contextPath}/ajouter-evenement" method="post">

            <label for="nom">Nom de l'événement</label>
            <input type="text" id="nom" name="nom" required>

            <label for="date">Date</label>
            <input type="date" id="date" name="date" required>

            <label for="lieu">Lieu</label>
            <input type="text" id="lieu" name="lieu" required>

            <label for="places">Nombre de places</label>
            <input type="number" id="places" name="places" min="1" required>

            <button type="submit">Ajouter l'événement</button>

        </form>
    </main>

</body>
</html>
