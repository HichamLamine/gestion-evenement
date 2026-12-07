<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Login</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/pageLogin.css">
</head>
<body>
    <%@ include file="navigation.jspf" %>

    <main class="login">
        <form action ="${pageContext.request.contextPath}/login" method = "post" id="loginForm">
        <h1>Login</h1>
        <c:if test="${not empty message}"><p><c:out value="${message}"/></p></c:if>
        <p>
            <label for="email">Email</label>
            <input type="email" id="email" name="email" required>
        </p>
        <p>
            <label for="password">Mot de passe</label>
            <input type="password" id="password" name="password" required>
        </p>

        <button type="submit">Se connecter</button>
        <p><a href="${pageContext.request.contextPath}/register">Créer un compte</a></p>
        </form>
    </main>

</body>
</html>
