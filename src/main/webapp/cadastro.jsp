<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="pt-br">
<head>
    <meta charset="UTF-8">
    <title>Cadastrar Livro</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilo.css">
</head>
<body>
<div class="container">
    <nav>
        <a href="${pageContext.request.contextPath}/index.jsp">Início</a>
        <a href="${pageContext.request.contextPath}/livros?acao=listar">Listar livros</a>
    </nav>

    <h1>Cadastrar novo livro</h1>

    <!-- Exibe as mensagens de erro de validação, se existirem -->
    <c:if test="${not empty erros}">
        <div class="mensagem-erro">
            <strong>Corrija os seguintes problemas:</strong>
            <ul class="erros-lista">
                <c:forEach var="erro" items="${erros}">
                    <li><c:out value="${erro}"/></li>
                </c:forEach>
            </ul>
        </div>
    </c:if>

    <form action="${pageContext.request.contextPath}/livros" method="post">
        <input type="hidden" name="acao" value="cadastrar">

        <label for="titulo">Título:</label>
        <input type="text" id="titulo" name="titulo" value="<c:out value='${titulo}'/>" required>

        <label for="autor">Autor:</label>
        <input type="text" id="autor" name="autor" value="<c:out value='${autor}'/>" required>

        <label for="ano">Ano de publicação:</label>
        <input type="text" id="ano" name="ano" value="<c:out value='${ano}'/>" placeholder="Ex: 1999" required>

        <label for="isbn">ISBN:</label>
        <input type="text" id="isbn" name="isbn" value="<c:out value='${isbn}'/>" placeholder="Ex: 978-8535914849" required>

        <input type="submit" value="Cadastrar">
    </form>
</div>
</body>
</html>
