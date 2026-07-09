package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Classe de acesso a dados (Data Access Object) para a entidade Livro.
 *
 * implementada como Singleton com armazenamento em memória (List),
 * pois o escopo da atividade não exige banco de dados. Caso seja
 * necessário migrar para um banco relacional no futuro, apenas esta
 * classe precisaria ser alterada — o restante do sistema (Servlets,
 * Managed Bean, JSPs) não depende de como os dados são armazenados.
 */
public class LivroDAO {

    // Instância única (padrão Singleton)
    private static final LivroDAO INSTANCIA = new LivroDAO();

    private final List<Livro> livros = new ArrayList<>();
    private final AtomicInteger proximoId = new AtomicInteger(1);

    // Construtor privado: impede criação de outras instâncias
    private LivroDAO() {
        // Alguns livros de exemplo, apenas para facilitar a demonstração
        salvar(new Livro(0, "Dom Casmurro", "Machado de Assis", 1899, "978-8535914849"));
        salvar(new Livro(0, "1984", "George Orwell", 1949, "978-0451524935"));
    }

    public static LivroDAO getInstance() {
        return INSTANCIA;
    }

    /** Cadastra um novo livro, atribuindo automaticamente um ID único. */
    public synchronized Livro salvar(Livro livro) {
        livro.setId(proximoId.getAndIncrement());
        livros.add(livro);
        return livro;
    }

    /** Retorna todos os livros cadastrados. */
    public synchronized List<Livro> listarTodos() {
        return new ArrayList<>(livros);
    }

    /** Busca um livro pelo ID. */
    public synchronized Optional<Livro> buscarPorId(int id) {
        return livros.stream().filter(l -> l.getId() == id).findFirst();
    }

    /** Busca um livro pelo ISBN (ignorando hífens e espaços). */
    public synchronized Optional<Livro> buscarPorIsbn(String isbn) {
        String isbnNormalizado = normalizar(isbn);
        return livros.stream()
                .filter(l -> normalizar(l.getIsbn()).equals(isbnNormalizado))
                .findFirst();
    }

    /** Remove um livro pelo ID. Retorna true se removido com sucesso. */
    public synchronized boolean removerPorId(int id) {
        return livros.removeIf(l -> l.getId() == id);
    }

    /** Remove um livro pelo ISBN. Retorna true se removido com sucesso. */
    public synchronized boolean removerPorIsbn(String isbn) {
        String isbnNormalizado = normalizar(isbn);
        return livros.removeIf(l -> normalizar(l.getIsbn()).equals(isbnNormalizado));
    }

    /** Verifica se já existe um livro cadastrado com o ISBN informado. */
    public synchronized boolean existeIsbn(String isbn) {
        return buscarPorIsbn(isbn).isPresent();
    }

    private String normalizar(String isbn) {
        return isbn == null ? "" : isbn.replace("-", "").replace(" ", "").trim();
    }
}
