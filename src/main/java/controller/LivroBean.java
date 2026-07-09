package controller;

import model.Livro;
import model.LivroDAO;
import model.LivroValidador;

import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.SessionScoped;
import javax.faces.context.FacesContext;
import java.io.Serializable;
import java.util.List;

/**
 * managed bean jsf atua como controller da interface livros.xhtml,
 * segue o mesmo padrão MVC utilizado nos Servlets/JSP: toda a lógica
 * de negócio permanece no model (LivroDAO / LivroValidador); este bean
 * apenas faz a ponte entre a View (JSF) e o Model.
 *
 * anotado como @SessionScoped para manter o estado do formulário durante
 * a interação do usuário com a página.
 */
@ManagedBean(name = "livroBean")
@SessionScoped
public class LivroBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private final LivroDAO livroDAO = LivroDAO.getInstance();

    // campos do formulario de cadastro (ligados via <h:inputText value="#{livroBean.titulo}"/>)
    private String titulo;
    private String autor;
    private String ano;
    private String isbn;

    // região utilizada para exclusão por ISBN na tela JSF
    private String isbnParaExcluir;

    /** Retorna a lista de livros sempre atualizada a partir do DAO. */
    public List<Livro> getLivros() {
        return livroDAO.listarTodos();
    }

    /**
     * a ação que eh chamada pelo botão "Cadastrar" da página JSF.
     * sendo assim ele valida os dados e, se estiverem corretos, persiste o livro.
     * mensagens de sucesso/erro são exibidas via <h:messages/>.
     */
    public void cadastrar() {
        FacesContext contexto = FacesContext.getCurrentInstance();

        List<String> erros = LivroValidador.validar(titulo, autor, ano, isbn);

        if (erros.isEmpty() && livroDAO.existeIsbn(isbn)) {
            erros.add("Já existe um livro cadastrado com este ISBN.");
        }

        if (!erros.isEmpty()) {
            for (String erro : erros) {
                contexto.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, erro, null));
            }
            return;
        }

        Livro livro = new Livro(0, titulo.trim(), autor.trim(), Integer.parseInt(ano.trim()), isbn.trim());
        livroDAO.salvar(livro);

        contexto.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
                "Livro \"" + livro.getTitulo() + "\" cadastrado com sucesso!", null));

        limparFormulario();
    }

    /** ação chamada pelo link/botão "Excluir" de cada linha da tabela (exclusão por ID). */
    public void excluir(int id) {
        FacesContext contexto = FacesContext.getCurrentInstance();
        boolean removido = livroDAO.removerPorId(id);

        if (removido) {
            contexto.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
                    "Livro removido com sucesso.", null));
        } else {
            contexto.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Não foi possível remover o livro (ID não encontrado).", null));
        }
    }

    /** ação chamada pelo botão "Excluir por ISBN" da página JSF. */
    public void excluirPorIsbn() {
        FacesContext contexto = FacesContext.getCurrentInstance();

        if (isbnParaExcluir == null || isbnParaExcluir.trim().isEmpty()) {
            contexto.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Informe um ISBN para excluir.", null));
            return;
        }

        boolean removido = livroDAO.removerPorIsbn(isbnParaExcluir.trim());

        if (removido) {
            contexto.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
                    "Livro com ISBN " + isbnParaExcluir + " removido com sucesso.", null));
        } else {
            contexto.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Nenhum livro encontrado com o ISBN informado.", null));
        }
        isbnParaExcluir = null;
    }

    private void limparFormulario() {
        titulo = null;
        autor = null;
        ano = null;
        isbn = null;
    }

    // aqu os Getters e Setters (necessários para o binding do JSF via EL)

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    public String getAno() {
        return ano;
    }

    public void setAno(String ano) {
        this.ano = ano;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getIsbnParaExcluir() {
        return isbnParaExcluir;
    }

    public void setIsbnParaExcluir(String isbnParaExcluir) {
        this.isbnParaExcluir = isbnParaExcluir;
    }
}
