<%--
Descripci[on: Formulario de login para el manejo de cookies
Autor: Dilan Salazar
Fecha: 2025-10-11
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>Formulario</title>
    <link rel="stylesheet" href="css/login.css">
</head>
<body>
    <h1>Formulario</h1>
    <div>
    <form method="post" action="/manejoCookies/login">
        <div>
        <label for="user"> Usuario :</label>
        <input type="text" id="user"  name="user">
        </div><div>
        <label for="password"> Contraseña:</label>
        <input type="password" id="password" name="password" >
        </div>
        <div>
            <input type="submit" value="Entrar">
        </div>
    </form>
    </div>
</body>
</html>
