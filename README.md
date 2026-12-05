# MEDSiNC — Aplicação Web Integrada

Projeto Integrador da Etapa 9: aplicação web Java com Spring Boot, API REST, persistência MySQL, interface integrada e testes automatizados das etapas anteriores.

## Tecnologias
- Java 17 (compatível com execução local em Java 24)
- Spring Boot 3.5.7, Spring Web, Spring JDBC e Bean Validation
- MySQL 8, Maven, JUnit 5 e Mockito
- HTML, CSS e JavaScript

## Configuração e execução
A conexão utiliza as variáveis de ambiente `MEDSINC_DB_URL`, `MEDSINC_DB_USER` e `MEDSINC_DB_PASSWORD`. A aplicação não executa migrações automaticamente.

Na pasta que contém `pom.xml`:
```powershell
mvn clean test
mvn spring-boot:run
```
No Windows, se o Maven não estiver no PATH, use o executável Maven instalado com o NetBeans e configure `JAVA_HOME` apenas para a sessão do terminal. A aplicação é servida em http://localhost:8080.

O diretório de backups pode ser configurado por `MEDSINC_BACKUP_DIR`; o padrão é `./backups`. O processo Java precisa ter permissão de escrita nesse local.

## Organização
- `api/controller` e `api/dto`: endpoints REST e contratos.
- `application/service`: regras de negócio.
- `infrastructure/repository`: persistência JDBC.
- `infrastructure/security`: proteção CSRF.
- `resources/static`: páginas, CSS e JavaScript.
- `resources/db/migration`: migrações SQL manuais.
- `src/test`: testes automatizados.
- `docs`: arquitetura, contratos, plano e evidências.

## Autenticação e segurança
- `POST /api/auth/login`, `GET /api/auth/me` e `POST /api/auth/logout` gerenciam a sessão.
- `GET /api/auth/csrf` emite token associado à sessão. Requisições POST, PUT e DELETE — inclusive login — exigem o cabeçalho `X-CSRF-TOKEN`.
- O cookie de sessão é HttpOnly e SameSite=Lax.
- Senhas legadas são migradas para BCrypt após login válido; novas senhas também são armazenadas com BCrypt.
- Respostas de usuários nunca incluem hashes ou senhas.
- Estoque: administrador e farmacêutico.
- Histórico médico: administrador e médico.
- Usuários e backups: somente administrador.
- Relatórios: administrador e técnico.
- Os demais endpoints exigem sessão autenticada.

Esta é uma implementação acadêmica. Antes de produção, ainda são necessários hardening, limitação de tentativas, política de retenção, revisão de permissões e testes de segurança independentes.

## Módulos integrados
| Módulo | Operações principais |
|---|---|
| Pacientes | Consulta, pesquisa e cadastro via API; CPF único e idade calculada no servidor |
| Consultas | Listagem, pesquisa, seleção de paciente/médico por ID e cadastro |
| Estoque | Listagem, cadastro, edição e exclusão; cálculo de nível mínimo |
| Histórico médico | Listagem e cadastro vinculados a paciente e médico |
| Usuários | Listagem sem credenciais e cadastro administrativo com senha BCrypt |
| Relatórios | Indicadores calculados no MySQL e registro de relatórios |
| Backups | Geração de arquivo SQL de dados no servidor e histórico no MySQL |

O backup é um arquivo SQL de dados e pressupõe que o esquema do projeto já exista no banco de destino. Mantenha-o em diretório protegido, não o publique no GitHub e não o inclua no ZIP acadêmico. O script de esquema e a migração estão em `docs/banco-de-dados` e `src/main/resources/db/migration`.

## Pacientes e banco legado
A migração incremental adicionou CPF, nascimento, telefone, e-mail e convênio sem remover as colunas legadas nem os registros existentes. Registros antigos podem permanecer sem CPF. CPF é normalizado e protegido por índice único; não há validação matemática dos dígitos verificadores, conforme decisão funcional. O ID do usuário responsável vem da sessão, nunca do navegador.

## Materiais incorporados
- Interface da Etapa 8.
- Modelos de domínio da Etapa 6.
- Testes JUnit da Etapa 7: PacienteTest, ConsultaTest e ItemEstoqueTest (17 métodos).
- Plano de testes e script SQL original.

Fontes: https://github.com/AnaClaraCruz1/medsinc-refatorado/tree/atividade-7 e https://github.com/AnaClaraCruz1/medsinc-web.

## Validação e situação da entrega
- Integração concluída na branch `main` pelo PR nº 3, mesclado em 05/12/2026. [PR nº 3](https://github.com/AnaClaraCruz1/medsinc-web-integrado/pull/3).
- CI pós-merge aprovada: execução #67, conclusão `success`. [GitHub Actions](https://github.com/AnaClaraCruz1/medsinc-web-integrado/actions/runs/47572874605).
- A suíte executada no pacote extraído no Windows em 05/12/2026: 54 testes, zero falhas, zero erros e zero ignorados; `BUILD SUCCESS`, Java 24.0.2.
- Testes manuais informados: consultas (incluindo rejeição de agendamento passado e alteração administrativa de status), estoque, histórico médico, usuários e relatórios.
- Backup local gerado e localizado em 05/12/2026: `medsinc-backup-20261205-183408.sql`, 43.346 bytes, em `medsinc-auditoria/backups`. A usuária informou que os dados de teste são fictícios. O arquivo não foi enviado ao GitHub.
- **Limitação registrada:** a restauração do backup em banco isolado ainda não foi executada. A existência do arquivo não comprova sua restauração. Não restaurar sobre o banco principal.
- Issues #1 e #2 corrigidas e encerradas; nenhuma issue aberta na consulta de 05/12/2026.

## Como obter o pacote acadêmico
1. Abra o repositório e confirme que está na branch `main`.
2. Clique em **Code → Download ZIP** ou use o [ZIP direto da branch principal](https://github.com/AnaClaraCruz1/medsinc-web-integrado/archive/refs/heads/main.zip).
3. Extraia e confira se o pacote contém o código-fonte e a documentação.
4. Não acrescente arquivos `.env`, senhas, diretórios `target` gerados localmente ou dumps SQL. Mesmo com dados fictícios, o dump não é necessário para compilar e testar o projeto; mantenha-o separado.

A edição e exclusão de pacientes não fazem parte do escopo desta entrega, para evitar operações destrutivas em registros clínicos sem regras específicas de integridade.
