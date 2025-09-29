# TravelEasy ✈️

TravelEasy é uma plataforma digital completa para o planeamento e reserva de viagens, desenvolvida como um projeto full-stack utilizando Java com Spring Boot para o backend e Thymeleaf para a interface do utilizador.

O sistema integra-se com a API da Amadeus para fornecer dados em tempo real sobre voos e hotéis, e utiliza um sistema simulado para reservas de carros, demonstrando um fluxo de aplicação de ponta a ponta.

---

## ✨ Funcionalidades Principais

* **Gestão de Utilizadores:** Sistema completo de registo e autenticação segura com JSON Web Tokens (JWT).
* **Pesquisa de Voos:** Pesquisa de voos de ida ou ida e volta com dados reais da API da Amadeus.
* **Pesquisa de Hotéis:** Pesquisa de hotéis por cidade, com apresentação de detalhes ricos obtidos da API da Amadeus.
* **Pesquisa de Carros (Simulada):** Sistema simulado para pesquisa e reserva de carros de aluguer.
* **Fluxo de Reserva Completo:** Processo de reserva passo a passo para todos os serviços, com formulários dinâmicos e validação de dados.
* **Perfil de Utilizador:** Área pessoal para visualização de histórico de reservas (ativas e canceladas) e acesso aos detalhes de cada uma.
* **Notificações por Email:** Envio automático de emails para confirmação de registo, reserva e cancelamento.

## 🛠️ Tecnologias Utilizadas

* **Backend:** Java 17, Spring Boot 3, Spring Security (JWT), Spring Data JPA (Hibernate), Maven.
* **Frontend:** Thymeleaf, HTML5, CSS3, Bootstrap 5, JavaScript.
* **Base de Dados:** MySQL.
* **APIs Externas:** Amadeus Self-Service APIs.

---

## 🚀 Getting Started

Siga estas instruções para obter uma cópia do projeto e executá-la na sua máquina local para fins de desenvolvimento e teste.

### Pré-requisitos

* Java (JDK 17 ou superior)
* Maven
* MySQL

### Instalação e Configuração

1.  **Clone o repositório:**
    ```bash
    git clone [https://github.com/renatalamb/easy-travel.git](https://github.com/renatalamb/easy-travel.git)
    ```

2.  **Navegue para a pasta do projeto:**
    ```bash
    cd easy-travel
    ```

3.  **Configure a Base de Dados:**
    * Certifique-se de que o seu servidor MySQL está a correr.
    * A aplicação irá criar automaticamente uma base de dados chamada `reservas_viagens` no primeiro arranque, graças à configuração no `application.properties`.

4.  **Configure as Variáveis de Ambiente:**
    * O projeto espera que as seguintes variáveis de ambiente estejam configuradas para aceder aos serviços externos. A forma mais fácil é configurar estas variáveis diretamente no seu IDE (IntelliJ, Eclipse, etc.).
        * `DB_PASSWORD`: A senha do seu utilizador `root` do MySQL.
        * `JWT_SECRET`: Uma chave secreta longa e aleatória para assinar os tokens JWT.
        * `AMADEUS_CLIENT_ID`: A sua Client ID da API da Amadeus.
        * `AMADEUS_CLIENT_SECRET`: A sua Client Secret da API da Amadeus.
        * `MAIL_USERNAME`: O seu email do Gmail para o envio de notificações.
        * `MAIL_PASSWORD`: Uma "Senha de App" gerada na sua conta Google para a aplicação.

5.  **Instale as dependências do projeto:**
    * O Maven irá descarregar todas as dependências necessárias.
    ```bash
    mvn clean install
    ```

### Utilização

Para executar a aplicação, use o plugin do Spring Boot para o Maven:
```bash
mvn spring-boot:run
```

A aplicação estará disponível em http://localhost:8080.
