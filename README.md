# Projeto Java com JSF

Este projeto é uma aplicação web desenvolvida com JavaServer Faces (JSF) para gerenciamento de pessoas, cargos e salários. A aplicação permite importar dados de múltiplas tabelas, consolidá-los e apresentá-los em uma interface web. É voltada para fins acadêmicos ou seletivos, com foco em boas práticas de Java EE.

## 🎯 Funcionalidades

- Importação de dados via SQL (script incluído)
- Consolidação de salários com base em lançamentos de crédito/débito
- Listagem paginada e filtrável de pessoas com salários consolidados
- Autenticação de usuários via `LoginBean` e `SecurityFilter`
- Cálculo e recálculo de salários
- Camada de serviço desacoplada da interface
- Tela com paginação usando `LazyDataModel` (PrimeFaces-ready)
- Estilo visual com CSS customizado

## 🛠️ Tecnologias Utilizadas

- Java 8+
- JSF 2.x
- JPA / Hibernate
- Maven
- PrimeFaces (pronto para uso)
- JDBC (via `DatabaseConnection`)
- Eclipse IDE (estrutura compatível)
- Servidor Apache Tomcat
- JasperReports *(opcional para relatórios)*

## 📁 Estrutura do Projeto

```
project-jsf/
├── src/
│   └── main/
│       ├── java/com/danilo/
│       │   ├── entity/            # Entidades JPA: Pessoa, Cargo, PessoaSalario
│       │   ├── jsf/               # Beans gerenciados: PessoaBean, LoginBean
│       │   ├── security/          # Filtro de autenticação
│       │   └── util/              # Utilitários de banco de dados
│       └── resources/
│           └── META-INF/
│               └── persistence.xml
│
├── webapp/
│   ├── listaPessoas.xhtml        # Tela de listagem e filtros
│   ├── cadastroPessoa.xhtml      # Tela de cadastro de pessoa
│   ├── login.xhtml               # Tela de login
│   └── WEB-INF/
│       ├── beans.xml
│       └── faces-config.xml
│
├── pom.xml                       # Gerenciador Maven
├── init.sql                      # Script de criação de tabelas
├── init.sql                      # Script de inicialização das tabelas e inserção dos dados pequenos
├── INSERTS_PESSOA.sql            # Script de inserção de dados da tabela pessoa
```

## ▶️ Como Executar

1. **Pré-requisitos**:
   - JDK 8+
   - Apache Tomcat 9+
   - Maven 3.x
   - Banco de dados relacional (MySQL, PostgreSQL ou H2)
   - Eclipse ou IntelliJ com suporte a JSF

2. **Importe o projeto no Eclipse**:
   - Importar como *Maven Project*

3. **Configure o banco de dados**:
   - Execute os scripts `init.sql` e `INSERTS_PESSOA.sql` para criar as tabelas e inserir dados iniciais.
   - Ajuste a conexão em `DatabaseConnection.java` ou no `persistence.xml`.

4. **Execute a aplicação**:
   - Inicie o servidor Tomcat com o projeto.
   - Acesse `http://localhost:8080/project-jsf/index.xhtml`

## ✅ Diferenciais

- Uso de `LazyDataModel` para paginação eficiente
- Separação clara entre modelo, visão e controle
- Possibilidade de extensão para geração de relatórios com JasperReports
- Segurança básica por filtro HTTP

## 🧪 Testes

O projeto pode ser estendido com JUnit para testes unitários nos serviços e DAOs.

## 👤 Autor

**Danilo Micaías Lima da Silva**  
Desenvolvedor Java | Backend | JSF | Spring | SQL  
Contato: [LinkedIn](https://www.linkedin.com/in/danilomicaias/)

---