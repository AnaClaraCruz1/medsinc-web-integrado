# MEDSiNC — Sistema Web

Projeto Integrador da Etapa 9. Sistema web desenvolvido em Java com Spring Boot, MySQL, HTML, CSS e JavaScript.

## O que precisa ter instalado

- JDK 17 ou superior.
- MySQL 8.
- Maven.
- NetBeans (opcional, para abrir e executar o projeto).

## 1. Preparar o banco de dados

No MySQL Workbench, abra e execute:

`docs/banco-de-dados/medsinc_schema_etapa6.sql`

Esse script cria o banco `medsinc` e as tabelas principais.

Depois, execute uma única vez a migração:

`src/main/resources/db/migration/V1__ampliar_dados_paciente.sql`

Ela acrescenta os dados de CPF, nascimento, telefone, e-mail e convênio à tabela de pacientes.

**Atenção:** se o banco já foi preparado e a migração já foi aplicada, não execute esses scripts novamente. Não apague nem recrie um banco que contenha seus dados.

## 2. Configurar a conexão

A aplicação lê três variáveis de ambiente:

- `MEDSINC_DB_URL`: endereço JDBC do banco.
- `MEDSINC_DB_USER`: usuário do MySQL.
- `MEDSINC_DB_PASSWORD`: senha do MySQL.

Exemplo de endereço:

`jdbc:mysql://localhost:3306/medsinc?serverTimezone=America/Sao_Paulo`

Configure usuário e senha conforme sua instalação do MySQL. Não coloque senhas diretamente no código nem envie arquivos com credenciais ao GitHub.

## 3. Executar o projeto

Abra o terminal na pasta que contém o arquivo `pom.xml` e execute:

```bash
mvn clean test
mvn spring-boot:run
```

A primeira linha executa os testes. A segunda inicia o sistema.

No NetBeans, também é possível abrir a pasta do projeto como projeto Maven e executar a aplicação por ele.

Depois de iniciar, acesse:

http://localhost:8080

## 4. Fazer backup

Os backups SQL são gerados pelo próprio sistema. Por padrão, ficam na pasta `backups`. Para escolher outro local, configure a variável opcional `MEDSINC_BACKUP_DIR`.

Guarde os arquivos de backup em local seguro. Não envie dumps do banco ao GitHub.

## Principais funcionalidades

- Cadastro e consulta de pacientes.
- Agendamento e gerenciamento de consultas.
- Controle de estoque.
- Histórico médico.
- Cadastro e gerenciamento de usuários.
- Relatórios.
- Geração de backup SQL.

## Testes e validação

O projeto possui testes automatizados e integração com MySQL. A suíte local foi executada com sucesso, e a autora também confirmou a execução normal da aplicação conectada ao MySQL.

A [validação automatizada no GitHub Actions](https://github.com/AnaClaraCruz1/medsinc-web-integrado/actions/runs/47577794948) também foi concluída com sucesso: 54 testes unitários e 9 testes de integração com MySQL.

## Estrutura do projeto

- `src/main/java`: código Java.
- `src/main/resources/static`: páginas, estilos e JavaScript.
- `src/main/resources/db/migration`: migrações do banco.
- `src/test`: testes automatizados.
- `docs`: documentação e script de criação do banco.

## Cuidados ao compartilhar

Não inclua no pacote de entrega arquivos `.env`, senhas, pastas `target` ou dumps SQL com dados do banco.

