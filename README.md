<div align="center">

# LP2627_E3_C3 – Achados e Perdidos
### Componente 3: Cliente JavaFX


Laboratório de Programação — 2026/2027

**1º Ciclo - Licenciatura em Engenharia Informática — Universidade Portucalense**

</div>

---

## Descrição e objetivo

O projeto **Achados e Perdidos** consiste no desenvolvimento de uma aplicação, em arquitetura cliente-servidor, para a gestão de itens perdidos e achados. O desenvolvimento segue uma metodologia ágil baseada em SCRUM e está dividido em 3 componentes, cada uma correspondente a um Sprint:

- **Componente 1 (Sprint 1) — Dados e Persistência**: modelação de dados e mapeamento objeto-relacional com Hibernate, numa aplicação Java/Maven.
- **Componente 2 (Sprint 2) — API REST**: desenvolvimento de uma API RESTful com Spring Boot, testada com Postman e documentada com OpenAPI.
- **Componente 3 (Sprint 3) — Cliente JavaFX**: aplicação cliente com interface gráfica em JavaFX, integrada com a API REST.

### Objetivo desta componente
Este repositório corresponde à **Componente 3**. O cliente apresenta os dados, recolhe e valida a informação dos formulários e comunica com a API por HTTP. O servidor da C2 aplica as regras de negócio e gere a persistência em MySQL.

## Equipa 3

| Nome | Nº Aluno |
|---|---|
| Ana Clara Pereira Souto | 53986 |
| António Jorge Campos dos Santos | 47303 |
| Guilherme Tomé da Silva | 50755 |
| João Gonçalo Guedes Pinto | 53255 |
| Mathias Fernando Concha Pando | 53035 |

---

<div align="center"> 
 
## PROJETO C3
 
</div>

### Estrutura do projeto

```text
LP2627_E3_C3/
├── src/main/java/
│   ├── lp.JavaFxClient/
│   │   └── App.java                         
│   ├── lp.JavaFxClient.controllers/
│   │   ├── AnunciosController.java         
│   │   ├── ContaController.java            
│   │   ├── ConversaController.java          
│   │   ├── DenunciaController.java        
│   │   ├── EstatisticasController.java      
│   │   ├── LoginController.java            
│   │   ├── PerfilController.java           
│   │   ├── PrincipalController.java         
│   │   ├── PublicarController.java        
│   │   └── UtilizadoresController.java      
│   ├── lp.JavaFxClient.dto/
│   │   ├── AnuncioDTO.java
│   │   ├── Categoria.java
│   │   ├── ChatDTO.java
│   │   ├── DadosUtilizadorDTO.java
│   │   ├── DenunciaDTO.java
│   │   ├── Estado.java
│   │   ├── EstatisticaDTO.java
│   │   ├── LoginDTO.java
│   │   ├── MensagemDTO.java
│   │   ├── NovaDenunciaDTO.java
│   │   ├── NovaMensagemDTO.java
│   │   ├── NovoAnuncioDTO.java
│   │   ├── TipoAnuncio.java
│   │   ├── TipoUtilizador.java
│   │   └── UtilizadorDTO.java
│   └── lp.JavaFxClient.service/
│       └── ApiService.java                
├── src/main/resources/
│   ├── anuncios.fxml
│   ├── conta.fxml
│   ├── conversa.fxml
│   ├── denuncias.fxml
│   ├── estatisticas.fxml
│   ├── estilos.css
│   ├── login.fxml
│   ├── perfil.fxml
│   ├── principal.fxml
│   ├── publicar.fxml
│   └── utilizadores.fxml
├── src/test/java/
├── src/test/resources/
├── pom.xml
└── README.md
```
<div align="center"> 
 
### Organização do projeto

---
 
</div>

O projeto está organizado em packages de acordo com as responsabilidades de cada componente da aplicação.

| Package | Descrição |
| --- | --- |
| `lp.JavaFxClient` | Classe principal responsável pela inicialização da aplicação JavaFX |
| `lp.JavaFxClient.controllers` | Controladores das interfaces gráficas, tratamento de eventos e validação dos dados |
| `lp.JavaFxClient.dto` | Objetos de transferência de dados (DTOs) e enumerados utilizados na comunicação com a API REST |
| `lp.JavaFxClient.service` | Serviço responsável pela comunicação HTTP com a API REST |
| `src/main/resources` | Ficheiros FXML das interfaces gráficas e ficheiro CSS de estilos |

<div align="center"> 
 
### Objetos de transferência de dados (DTOs)

---
 
</div>

O cliente utiliza DTOs (*Data Transfer Objects*) para representar os dados enviados e recebidos da API REST da Componente 2.

| DTO | Descrição |
| --- | --- |
| `AnuncioDTO` | Dados de um anúncio de objeto perdido ou encontrado |
| `NovoAnuncioDTO` | Dados necessários para a criação de um anúncio |
| `UtilizadorDTO` | Informação de um utilizador |
| `DadosUtilizadorDTO` | Dados pessoais de um utilizador |
| `LoginDTO` | Dados de autenticação de um utilizador |
| `ChatDTO` | Informação de uma conversa associada a um anúncio |
| `MensagemDTO` | Informação de uma mensagem de um chat |
| `NovaMensagemDTO` | Dados necessários para o envio de uma mensagem |
| `DenunciaDTO` | Informação de uma denúncia |
| `NovaDenunciaDTO` | Dados necessários para a criação de uma denúncia |
| `EstatisticaDTO` | Indicadores estatísticos da aplicação |

#### Enumerados

| Enumerado | Descrição |
| --- | --- |
| `Categoria` | Categorias dos objetos anunciados |
| `Estado` | Estado dos anúncios |
| `TipoAnuncio` | Identificação de um anúncio perdido ou encontrado |
| `TipoUtilizador` | Identificação do tipo de utilizador (Normal ou Gestor) |

<div align="center"> 
 
### Relacionamentos

---
 
</div>

Os relacionamentos entre os dados são geridos pela API REST da Componente 2 e representados no cliente através dos DTOs.

- **Um-para-muitos:** Utilizador → Anuncio
- **Um-para-muitos:** Anuncio → Chat
- **Um-para-muitos:** Chat → Mensagem
- **Muitos-para-muitos:** Chat ↔ Utilizador

A representação dos relacionamentos de um para muitos (1:N) permite, por exemplo, consultar os anúncios associados a um utilizador e as mensagens pertencentes a uma determinada conversa.
<div align="center"> 
 
### Interfaces gráficas e controladores

---
 
</div>

As interfaces gráficas são definidas através de ficheiros FXML, associados aos respetivos controladores Java. A apresentação visual da aplicação é definida no ficheiro `estilos.css`.

| Interface (FXML) | Controller | Descrição |
| --- | --- | --- |
| `login.fxml` | `LoginController` | Autenticação de utilizadores |
| `principal.fxml` | `PrincipalController` | Página principal e navegação entre funcionalidades |
| `conta.fxml` | `ContaController` | Gestão da conta do utilizador |
| `perfil.fxml` | `PerfilController` | Consulta e gestão do perfil |
| `anuncios.fxml` | `AnunciosController` | Consulta e gestão de anúncios |
| `publicar.fxml` | `PublicarController` | Publicação de anúncios de objetos perdidos ou encontrados |
| `conversa.fxml` | `ConversaController` | Consulta de conversas e envio de mensagens |
| `denuncias.fxml` | `DenunciaController` | Consulta e gestão de denúncias |
| `estatisticas.fxml` | `EstatisticasController` | Consulta de indicadores estatísticos |
| `utilizadores.fxml` | `UtilizadoresController` | Consulta e gestão de utilizadores |

<div align="center"> 
 
### Tecnologias e dependências C3 

---
 
</div>

#### Tecnologias

- **Java (versão 21)** — linguagem de desenvolvimento
- **Maven** — gestão de dependências e build
- **JavaFX** — desenvolvimento da interface gráfica
- **FXML** — definição da estrutura das interfaces gráficas
- **CSS** — personalização visual da aplicação
- **JSON** — formato de transferência de dados entre o cliente e a API REST
- **HTTP** — protocolo de comunicação com o servidor

#### Ferramentas

- **Eclipse IDE** — ambiente de desenvolvimento
- **Scene Builder** — criação e edição visual das interfaces FXML
- **Git / GitHub** — controlo de versões e colaboração
- **MS Planner** — gestão do projeto (Product Backlog e estado das tarefas)
- **Postman** — teste dos pedidos e respostas da API REST
- **Swagger UI** — consulta da documentação da API REST

<div align="center"> 
 
### Arquitetura da aplicação

---
 
</div>

O cliente JavaFX encontra-se organizado segundo o princípio da separação de responsabilidades, distinguindo a apresentação das interfaces gráficas, o tratamento dos eventos, a transferência dos dados e a comunicação com o servidor.

- **App.java** — inicialização da aplicação JavaFX e carregamento da interface inicial.
- **FXML** — definição dos componentes e da estrutura das interfaces gráficas.
- **Controllers** — tratamento das ações do utilizador, validação dos formulários e atualização das interfaces.
- **DTOs** — representação dos dados trocados entre o cliente e o servidor.
- **ApiService** — centralização da comunicação HTTP com a API REST.
- **estilos.css** — definição dos estilos e da apresentação visual da aplicação.

#### Fluxo de comunicação

```text
Utilizador
    ↕
Interface Gráfica (FXML + CSS)
    ↕
Controllers
    ↕
ApiService (DTOs / JSON)
    ↕
API REST — Spring Boot (C2)
    ↕
Hibernate / JPA
    ↕
MySQL
```

### Pré-requisitos

- Java 21 (JDK)
- Maven ou Eclipse com Maven integrado
- Git
- IDE Java com suporte Maven (ex.: Eclipse IDE)
- MySQL 8.0 ou superior, em execução na porta 3306
- API REST da Componente 2 (`LP2627_E3_C2`) configurada e em execução
- Scene Builder (opcional, para edição dos ficheiros FXML)
  
<div align="center"> 
 
 ### Configuração da API REST
 
---
 
</div>

Antes de executar o cliente JavaFX, é necessário iniciar o servidor desenvolvido na Componente 2.

1. Iniciar o serviço MySQL.
2. Abrir o projeto `LP2627_E3_C2` no Eclipse.
3. Configurar o ficheiro `application.properties` de acordo com o README da Componente 2.
4. Executar a classe `ObjetosperdidosApplication` através de **Run As → Java Application**.
5. Confirmar que a API REST se encontra em execução na porta 8080.

**URL base da API REST:** `http://localhost:8080/api`

**Swagger UI:** `http://localhost:8080/swagger-ui/index.html`

A comunicação com o servidor é centralizada na classe `ApiService.java`, localizada no package `lp.JavaFxClient.service`.

Caso o endereço ou a porta do servidor sejam alterados, deve ser atualizada a configuração de ligação à API no cliente.

> [!IMPORTANT]
> O cliente JavaFX não estabelece uma ligação direta ao MySQL. As credenciais da base de dados são configuradas exclusivamente na Componente 2.
> 
<div align="center">
 
 ### Como compilar e executar
 
---
 
</div>

#### Pelo Eclipse

1. **File → Import → Maven → Existing Maven Projects** e selecionar a pasta `LP2627_E3_C3`.
2. Aguardar que o Maven descarregue as dependências (se necessário: botão direito no projeto → **Maven → Update Project**).
3. Confirmar que o projeto utiliza o `JRE System Library [JavaSE-21]`.
4. Clicar com o botão direito sobre o projeto → **Run As → Maven build...**.
5. No campo **Goals**, introduzir `javafx:run`.
6. Clicar em **Run**.

A aplicação é inicializada através da classe `App.java`, pertencente ao package `lp.JavaFxClient`.

> [!WARNING]
> A API REST da Componente 2 deve permanecer em execução durante a utilização do cliente JavaFX.
