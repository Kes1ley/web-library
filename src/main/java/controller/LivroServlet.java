package controller;

import model.Livro;
import model.LivroDAO;
import model.LivroValidador;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * o servlet responsável por controlar as requisições relacionadas a Livro
 * na interface baseada em JSP (que pelo seu padrão MVC: esse eh o "Controller").
 *
 * aqui as ações são suportadas via parâmetro "acao":
 *  listar    (GET)  -> exibe a lista de livros cadastrados
 *  novo      (GET)  -> exibe o formulário de cadastro
 *  cadastrar (POST) -> processa o cadastro de um novo livro
 *  excluir   (GET/POST) -> remove um livro por ID ou ISBN
 */
@WebServlet("/livros")
public class LivroServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final LivroDAO livroDAO = LivroDAO.getInstance();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String acao = request.getParameter("acao");

        if (acao == null || acao.isEmpty()) {
            acao = "listar";
        }

        switch (acao) {
            case "novo":
                exibirFormularioCadastro(request, response);
                break;
            case "excluir":
                excluirLivro(request, response);
                break;
            case "listar":
            default:
                listarLivros(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String acao = request.getParameter("acao");

        if ("cadastrar".equals(acao)) {
            cadastrarLivro(request, response);
        } else {
            // Qualquer outra ação via POST cai na listagem por segurança
            listarLivros(request, response);
        }
    }

    /** Encaminha para a JSP de listagem, passando a lista atualizada de livros. */
    private void listarLivros(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Livro> livros = livroDAO.listarTodos();
        request.setAttribute("livros", livros);

        RequestDispatcher dispatcher = request.getRequestDispatcher("/listagem.jsp");
        dispatcher.forward(request, response);
    }

    /** Encaminha para a JSP de cadastro (formulário em branco). */
    private void exibirFormularioCadastro(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        RequestDispatcher dispatcher = request.getRequestDispatcher("/cadastro.jsp");
        dispatcher.forward(request, response);
    }

    /**
     * Processa o cadastro de um novo livro: valida os dados recebidos do
     * formulário e, caso estejam corretos, persiste através do LivroDAO.
     * Em caso de erro, retorna à tela de cadastro exibindo as mensagens
     * e mantendo os valores já digitados pelo usuário.
     */
    private void cadastrarLivro(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String titulo = request.getParameter("titulo");
        String autor = request.getParameter("autor");
        String anoStr = request.getParameter("ano");
        String isbn = request.getParameter("isbn");

        List<String> erros = LivroValidador.validar(titulo, autor, anoStr, isbn);

        // Regra de negócio adicional: não permitir ISBN duplicado
        if (erros.isEmpty() && livroDAO.existeIsbn(isbn)) {
            erros.add("Já existe um livro cadastrado com este ISBN.");
        }

        if (!erros.isEmpty()) {
            request.setAttribute("erros", erros);
            // mantém os dados digitados para o usuário não ter que redigitar
            request.setAttribute("titulo", titulo);
            request.setAttribute("autor", autor);
            request.setAttribute("ano", anoStr);
            request.setAttribute("isbn", isbn);

            RequestDispatcher dispatcher = request.getRequestDispatcher("/cadastro.jsp");
            dispatcher.forward(request, response);
            return;
        }

        int ano = Integer.parseInt(anoStr.trim());
        Livro livro = new Livro(0, titulo.trim(), autor.trim(), ano, isbn.trim());
        livroDAO.salvar(livro);

        // Redireciona (Post/Redirect/Get) para evitar reenvio do formulário ao atualizar a página
        response.sendRedirect(request.getContextPath() + "/livros?acao=listar&sucesso=cadastrado");
    }

    /**
     * Remove um livro a partir do ID ou do ISBN informado como parâmetro
     * de requisição, e redireciona novamente para a listagem.
     */
    private void excluirLivro(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        String idStr = request.getParameter("id");
        String isbn = request.getParameter("isbn");
        boolean removido = false;

        if (idStr != null && !idStr.trim().isEmpty()) {
            try {
                int id = Integer.parseInt(idStr.trim());
                removido = livroDAO.removerPorId(id);
            } catch (NumberFormatException ignored) {
                removido = false;
            }
        } else if (isbn != null && !isbn.trim().isEmpty()) {
            removido = livroDAO.removerPorIsbn(isbn.trim());
        }

        String status = removido ? "excluido" : "erro_exclusao";
        response.sendRedirect(request.getContextPath() + "/livros?acao=listar&sucesso=" + status);
    }
}
