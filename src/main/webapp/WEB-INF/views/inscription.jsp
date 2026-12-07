<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Inscription</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/pageInscription.css">
</head>
<body>

    <%@ include file="navigation.jspf" %>

    <main>
        <h1>Créer un compte</h1>
        <c:if test="${not empty message}"><p><c:out value="${message}"/></p></c:if>

        <form action="${pageContext.request.contextPath}/register" method="post">
            <p>
            <label for="nom">Nom</label>
            <input type="text" id="nom" name="nom" required>
            </p>

            <p>
            <label for="email">Email</label>
            <input type="email" id="email" name="email" required>
            </p>
            <p>
            <label for="password">Mot de passe</label>
            <input type="password" id="password" name="password" required>
            </p>
            <p>
            <label for="confirmation">Confirmer le mot de passe</label>
            <input type="password" id="confirmation" name="confirmation" required>
            </p>
            <button type="submit">Créer un compte</button>

            <p>Déjà inscrit ? <a href="${pageContext.request.contextPath}/connexion">Se connecter</a></p>

        </form>
    </main>

</body>
</html>
