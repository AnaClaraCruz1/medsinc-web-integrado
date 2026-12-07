# MEDSiNC — Sistema Web

Este é o projeto integrador MEDSiNC, desenvolvido em Java com Spring Boot, Spring REST, JDBC e MySQL, com interface web em HTML, CSS e JavaScript. Nesta etapa, reuni a aplicação web, as funcionalidades de gestão e a persistência dos dados em banco de dados.

## Banco de dados — baixar e importar no MySQL

Para começar, disponibilizei o script SQL da estrutura do banco de dados, baseado na Etapa 6.

- **[Baixar o script SQL — medsinc_schema_etapa6.sql](https://raw.githubusercontent.com/AnaClaraCruz1/medsinc-web-integrado/main/docs/banco-de-dados/medsinc_schema_etapa6.sql)**
- [Visualizar o script SQL no GitHub](https://github.com/AnaClaraCruz1/medsinc-web-integrado/blob/main/docs/banco-de-dados/medsinc_schema_etapa6.sql)

### Como criar o banco pelo MySQL Workbench

1. Baixe o arquivo SQL pelo link acima.
2. Abra o MySQL Workbench e conecte-se ao seu servidor MySQL.
3. Abra o arquivo `medsinc_schema_etapa6.sql` no Workbench.
4. Execute o script para criar o banco `medsinc` e suas tabelas.
5. Confira o schema `medsinc` no painel **Schemas**.

Em seguida, aplique a migração da Etapa 9, uma única vez, no banco criado:

- [Visualizar a migração V1 — ampliar dados de pacientes](https://github.com/AnaClaraCruz1/medsinc-web-integrado/blob/main/src/main/resources/db/migration/V1__ampliar_dados_paciente.sql)
- [Baixar a migração V1](https://raw.githubusercontent.com/AnaClaraCruz1/medsinc-web-integrado/main/src/main/resources/db/migration/V1__ampliar_dados_paciente.sql)

Essa migração acrescenta os campos de CPF, data de nascimento, telefone, e-mail e convênio à tabela de pacientes, mantendo a estrutura e os registros legados.

> Se o banco já foi criado e a migração já foi aplicada, não execute os scripts novamente. Antes de aplicar alterações em um banco que já contém dados, faça uma cópia de segurança.

## Executar o projeto pelo Maven ou NetBeans

Também é possível preparar e executar toda a aplicação diretamente pelo ambiente Java.

### Requisitos

- JDK 17 ou superior.
- MySQL 8.
- Maven.
- NetBeans (opcional, para abrir e executar o projeto pela IDE).

### Configurar a conexão com o MySQL

A aplicação utiliza estas variáveis de ambiente para acessar o banco:

- `MEDSINC_DB_URL`: endereço JDBC do banco.
- `MEDSINC_DB_USER`: usuário do MySQL.
- `MEDSINC_DB_PASSWORD`: senha do MySQL.

Exemplo de endereço JDBC:

```text
jdbc:mysql://localhost:3306/medsinc?serverTimezone=America/Sao_Paulo
```

Configure o usuário e a senha de acordo com sua instalação do MySQL. As credenciais ficam no ambiente de execução, fora do código-fonte.

### Executar pelo terminal

Abra o terminal na pasta principal do projeto, onde está o arquivo `pom.xml`, e execute:

```bash
mvn clean test
mvn spring-boot:run
```

O primeiro comando compila o projeto e executa os testes unitários. O segundo inicia a aplicação. A suíte de integração com MySQL é executada no GitHub Actions pelo perfil `integration` (`mvn -Pintegration clean verify`), em banco temporário isolado. Não execute esse perfil apontando para banco de produção: o teste de restauração cria e remove um schema temporário e exige permissão para isso.

### Executar pelo NetBeans

1. Abra o NetBeans.
2. Selecione **File > Open Project** e escolha a pasta do projeto.
3. Aguarde o Maven carregar as dependências.
4. Configure as variáveis de ambiente da conexão com o MySQL na execução.
5. Execute a classe principal `MedsincWebApplication`.

Depois que a aplicação iniciar, acesse:

[http://localhost:8080](http://localhost:8080)

## Funcionalidades

A aplicação reúne os seguintes módulos:

- Autenticação de usuários e controle de acesso por perfil.
- Cadastro, consulta e pesquisa de pacientes.
- Agendamento e gerenciamento de consultas.
- Controle de medicamentos e estoque, com alerta de estoque mínimo.
- Histórico médico.
- Cadastro e gerenciamento de usuários.
- Indicadores e relatórios.
- Geração de backup SQL do banco de dados.

As operações são realizadas pela interface web e integradas aos serviços e repositórios Java, com persistência no MySQL.

## Testes e validação

Implementei testes automatizados para as regras de negócio, os serviços e os controladores, além de testes de integração com MySQL.

A validação integrada executou **54 testes unitários e 10 testes de integração com MySQL**, totalizando **64 testes aprovados**, sem falhas, erros ou testes ignorados.

- [Execução #108 — validação integrada e restauração de backup na branch main](https://github.com/AnaClaraCruz1/medsinc-web-integrado/actions/runs/47918284492)

Também realizei verificações manuais da aplicação conectada ao MySQL, incluindo cadastro e consulta de pacientes, agendamento, estoque, histórico médico, usuários, relatórios, autenticação e controle de acesso. A suíte de integração também gera um backup, prepara um schema temporário vazio com a estrutura e a migração V1, restaura o arquivo SQL nesse schema e confere as quantidades de pacientes e usuários e a presença de um registro fictício.

## Tecnologias utilizadas

- Java 17.
- Spring Boot 3.5.7 e Spring REST.
- JDBC e MySQL 8.
- HTML5, CSS3 e JavaScript.
- Maven.
- JUnit e Spring Boot Test.
- Git e GitHub Actions.

## Estrutura do projeto

- `src/main/java`: classes Java, controladores, serviços, modelos e repositórios JDBC.
- `src/main/resources/static`: páginas web, estilos CSS e scripts JavaScript.
- `src/main/resources/db/migration`: migrações do banco de dados.
- `src/test`: testes automatizados e de integração.
- `docs/banco-de-dados`: script SQL para criação da estrutura do banco.
- `docs`: documentação técnica, plano de integração e evidências.

## Backup e segurança

A aplicação permite gerar arquivos SQL de backup no servidor. O diretório pode ser configurado pela variável opcional `MEDSINC_BACKUP_DIR`. A restauração foi validada automaticamente no GitHub Actions em um schema temporário separado, removido ao final do teste.

As senhas dos usuários são protegidas com BCrypt, a sessão utiliza cookie HttpOnly e há proteção CSRF nas operações de escrita, além de permissões conforme o perfil autenticado.

Por conter informações pessoais e hashes de senha, os arquivos de backup devem ser armazenados em local protegido. Não inclua credenciais, arquivos `.env` ou dumps com dados locais no repositório ou no pacote acadêmico.

## Repositório

O código-fonte, a documentação e o histórico de desenvolvimento estão disponíveis em:

[GitHub — AnaClaraCruz1/medsinc-web-integrado](https://github.com/AnaClaraCruz1/medsinc-web-integrado)

