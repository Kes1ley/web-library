<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="pt-br">
<head>
    <meta charset="UTF-8">
    <title>Livros Cadastrados</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilo.css">
</head>
<body>
<div class="container">
    <nav>
        <a href="${pageContext.request.contextPath}/index.jsp">Início</a>
        <a href="${pageContext.request.contextPath}/livros?acao=novo">Cadastrar novo livro</a>
    </nav>

    <h1>Livros cadastrados</h1>

    <!-- aqui são as mensagens de feedback vindas via parâmetro de redirecionamento (Post/Redirect/Get) -->
    <c:if test="${param.sucesso == 'cadastrado'}">
        <div class="mensagem-sucesso">Livro cadastrado com sucesso!</div>
    </c:if>
    <c:if test="${param.sucesso == 'excluido'}">
        <div class="mensagem-sucesso">Livro excluído com sucesso!</div>
    </c:if>
    <c:if test="${param.sucesso == 'erro_exclusao'}">
        <div class="mensagem-erro">Não foi possível excluir: livro não encontrado.</div>
    </c:if>

    <c:choose>
        <c:when test="${empty livros}">
            <p>Nenhum livro cadastrado até o momento.</p>
        </c:when>
        <c:otherwise>
            <table>
                <thead>
                <tr>
                    <th>ID</th>
                    <th>Título</th>
                    <th>Autor</th>
                    <th>Ano</th>
                    <th>ISBN</th>
                    <th>Ação</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="livro" items="${livros}">
                    <tr>
                        <td><c:out value="${livro.id}"/></td>
                        <td><c:out value="${livro.titulo}"/></td>
                        <td><c:out value="${livro.autor}"/></td>
                        <td><c:out value="${livro.ano}"/></td>
                        <td><c:out value="${livro.isbn}"/></td>
                        <td>
                            <a class="link-botao botao-excluir"
                               href="${pageContext.request.contextPath}/livros?acao=excluir&id=${livro.id}"
                               onclick="return confirm('Deseja realmente excluir este livro?');">
                                Excluir
                            </a>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>

    <h2>Excluir por ISBN</h2>
    <form action="${pageContext.request.contextPath}/livros" method="get">
        <input type="hidden" name="acao" value="excluir">
        <label for="isbnExclusao">Informe o ISBN do livro a ser excluído:</label>
        <input type="text" id="isbnExclusao" name="isbn" placeholder="Ex: 978-8535914849" required>
        <input type="submit" value="Excluir por ISBN">
    </form>
</div>
</body>
</html>
