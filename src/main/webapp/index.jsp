<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="pt-br">
<head>
    <meta charset="UTF-8">
    <title>Sistema de Cadastro de Livros</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilo.css">
</head>
<body>
<div class="container">
    <h1>Sistema de Cadastro de Livros</h1>
    <p>Escolha qual interface deseja utilizar:</p>

    <h2>Interface JSP + Servlet</h2>
    <nav>
        <a href="${pageContext.request.contextPath}/livros?acao=listar">Listar livros (JSP)</a>
        <a href="${pageContext.request.contextPath}/livros?acao=novo">Cadastrar livro (JSP)</a>
    </nav>

    <h2>Interface JSF</h2>
    <nav>
        <a href="${pageContext.request.contextPath}/livros.xhtml">Gerenciar livros (JSF)</a>
    </nav>
</div>
</body>
</html>
