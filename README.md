- Sistema de Cadastro de Livros Servlet + JSP + JSF (MVC)

Sistema web em Java para cadastro para um trabalho da faculdade, ele contém listagem e exclusão de livros,
desenvolvido com Servlets, JSP e JSF, seguindo o padrão (MVC) utilizando tomcat.

- Estrutura do projeto (MVC)

```
livraria-web/
├── pom.xml
└── src/main/
    ├── java/
    │   ├── model/                     -> MODEL
    │   │   ├── Livro.java             (entidade)
    │   │   ├── LivroDAO.java          (acesso a dados, em memória, Singleton)
    │   │   └── LivroValidador.java    (regras de validação: campos vazios, ISBN inválido, etc.)
    │   └── controller/                -> CONTROLLER
    │       ├── LivroServlet.java      (controller da interface JSP)
    │       └── LivroBean.java         (managed bean / controller da interface JSF)
    └── webapp/                        -> VIEW
        ├── index.jsp                  (menu inicial)
        ├── cadastro.jsp               (formulário de cadastro - JSP)
        ├── listagem.jsp               (listagem + exclusão - JSP)
        ├── livros.xhtml               (cadastro + listagem + exclusão - JSF)
        ├── css/estilo.css
        └── WEB-INF/
            ├── web.xml
            └── faces-config.xml
```

- Funções

->cadastro de livros** (Título, Autor, Ano, ISBN) — disponível tanto na
  interface JSP (`cadastro.jsp`) quanto na interface JSF (`livros.xhtml`).
->listagem de livros cadastrados em tabela, nas duas interfaces.
->exclusão de livros por ID (link/botão na tabela) ou por ISBN
  (formulário dedicado), nas duas interfaces.
->Tratamento de erros:
->Campos obrigatórios vazios (Título, Autor, Ano, ISBN).
->Ano fora de um intervalo plausível ou não numérico.
->ISBN com formato ou dígito verificador inválido (suporta ISBN-10 e
ISBN-13, com ou sem hífens).
-> Tentativa de cadastro com ISBN já existente.
-> Tentativa de exclusão de um livro inexistente.

- Como rodar

Este é um projeto Maven (`packaging=war`). Para rodar localmente:

1. Tenha instalado o JDK 11+, o Maven e um servidor de aplicação
   compatível com Servlet 4.0 / JSP / JSF, como o Apache Tomcat 9 (o
   Tomcat puro não vem com JSF embutido, mas as dependências do JSF
   (Mojarra) já estão declaradas no `pom.xml` e serão empacotadas dentro
   do `.war`, então funcionam normalmente no Tomcat).

2. Gerar o pacote `.war`:
   ```bash
   mvn clean package
   ```
   Isso criará o arquivo `target/livraria-web.war`.

3. Implantar (deploy) o `.war` gerado na pasta `webapps` do Tomcat, ou
   usando o Tomcat Manager, ou ainda via plugin Maven do Tomcat/Cargo,
   conforme a preferência do avaliador/professor.

4. Acessar no navegador:
   ```
   http://localhost:8080/livraria-web/
   ```
   A página inicial (`index.jsp`) traz os links para as duas interfaces
   (JSP e JSF).

-> Observação: como o ambiente de geração deste projeto não possui acesso
-> à internet, as dependências Maven (Servlet API, JSTL, JSF/Mojarra) não
-> foram baixadas nem testadas em tempo de execução aqui — mas o `pom.xml`
-> já aponta para as versões corretas, e o Maven fará o download
-> automaticamente na primeira compilação em um ambiente com internet.

## Decisões de projeto

-> Armazenamento em memória: como o escopo da atividade não exige
  banco de dados, o `LivroDAO` mantém os livros em uma lista interna
  (Singleton), simulando a camada de persistência. Trocar por um banco
  real exigiria alterar apenas essa classe.
-> Duas interfaces (JSP e JSF): para atender ao requisito de usar
  "JSP e/ou JSF", o sistema foi construído com uma interface completa em
  JSP (Servlet `LivroServlet` como controller) e outra completa em JSF
  (`LivroBean` como managed bean/controller), ambas reaproveitando o
  mesmo Model.
-> Post/Redirect/Get no fluxo JSP, para evitar reenvio de formulário
  ao atualizar a página após um cadastro.
->Validação de ISBN real** (dígito verificador de ISBN-10 e ISBN-13),
  não apenas verificação de tamanho de string.
