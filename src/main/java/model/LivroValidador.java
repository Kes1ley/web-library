package model;

import java.time.Year;
import java.util.ArrayList;
import java.util.List;

/**
 * aqui a classe responsável por validar os dados de um Livro antes de
 * ele ser persistido. Mantém a lógica de validação separada da
 * entidade e dos controllers, facilitando reaproveitamento
 * tanto pelos Servlets (JSP) quanto pelo Managed Bean (JSF).
 */
public class LivroValidador {

    /**
     * validações dos campos de um livro.
     *
     * @param titulo título informado
     * @param autor  autor informado
     * @param anoStr ano informado (como String, pois vem de formulário)
     * @param isbn   ISBN informado
     * @return lista de mensagens de erro. Lista vazia significa que os
     *         dados são válidos.
     */
    public static List<String> validar(String titulo, String autor, String anoStr, String isbn) {
        List<String> erros = new ArrayList<>();

        if (titulo == null || titulo.trim().isEmpty()) {
            erros.add("O campo Título é obrigatório.");
        }

        if (autor == null || autor.trim().isEmpty()) {
            erros.add("O campo Autor é obrigatório.");
        }

        if (anoStr == null || anoStr.trim().isEmpty()) {
            erros.add("O campo Ano de publicação é obrigatório.");
        } else {
            try {
                int ano = Integer.parseInt(anoStr.trim());
                int anoAtual = Year.now().getValue();
                if (ano < 1400 || ano > anoAtual) {
                    erros.add("O Ano de publicação deve estar entre 1400 e " + anoAtual + ".");
                }
            } catch (NumberFormatException e) {
                erros.add("O Ano de publicação deve ser um número válido.");
            }
        }

        if (isbn == null || isbn.trim().isEmpty()) {
            erros.add("O campo ISBN é obrigatório.");
        } else if (!isbnValido(isbn.trim())) {
            erros.add("O ISBN informado é inválido. Utilize o formato ISBN-10 ou ISBN-13 (somente números, e opcionalmente hífens).");
        }

        return erros;
    }

    /**
     * verificação se uma String representa um ISBN-10 ou ISBN-13 sintaticamente
     * válido (aceita hífens, mas o último dígito de um ISBN-10 pode ser 'X').
     * não faz consulta externa; apenas validação de formato eh dígito verificador.
     */
    public static boolean isbnValido(String isbnOriginal) {
        String isbn = isbnOriginal.replace("-", "").replace(" ", "");

        if (isbn.length() == 10) {
            return validarIsbn10(isbn);
        } else if (isbn.length() == 13) {
            return validarIsbn13(isbn);
        }
        return false;
    }

    private static boolean validarIsbn10(String isbn) {
        int soma = 0;
        for (int i = 0; i < 10; i++) {
            char c = isbn.charAt(i);
            int valor;
            if (i == 9 && (c == 'X' || c == 'x')) {
                valor = 10;
            } else if (Character.isDigit(c)) {
                valor = Character.getNumericValue(c);
            } else {
                return false; // caractere inválido
            }
            soma += valor * (10 - i);
        }
        return soma % 11 == 0;
    }

    private static boolean validarIsbn13(String isbn) {
        int soma = 0;
        for (int i = 0; i < 13; i++) {
            char c = isbn.charAt(i);
            if (!Character.isDigit(c)) {
                return false;
            }
            int valor = Character.getNumericValue(c);
            soma += (i % 2 == 0) ? valor : valor * 3;
        }
        return soma % 10 == 0;
    }
}


