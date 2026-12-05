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
- `src/test`: testes unitários e de integração.
- `docs`: arquitetura, contratos, plano e evidências.

## Autenticação e segurança
- `POST /api/auth/login`, `GET /api/auth/me` e `POST /api/auth/logout` gerenciam a sessão.
- `GET /api/auth/csrf` emite token associado à sessão. O filtro exige `X-CSRF-TOKEN` em métodos de escrita (POST, PUT, PATCH e DELETE), inclusive login; GET, HEAD e OPTIONS não exigem token.
- O cookie de sessão é HttpOnly e SameSite=Lax.
- Senhas legadas são migradas para BCrypt após login válido; novas senhas também são armazenadas com BCrypt.
- Respostas de usuários nunca incluem hashes ou senhas.
- Estoque: administrador e farmacêutico.
- Histórico médico: administrador e médico.
- Usuários e backups: somente administrador.
- Relatórios: administrador e técnico.
- Os demais endpoints exigem sessão autenticada.

Esta é uma implementação acadêmica. Antes de produção, ainda são necessários HTTPS com cookie Secure, limitação de tentativas, política de retenção, revisão de permissões e testes de segurança independentes.

## Módulos integrados
| Módulo | Operações principais |
|---|---|
| Pacientes | Consulta, pesquisa e cadastro via API; CPF único e idade calculada no servidor |
| Consultas | Listagem, pesquisa, seleção de paciente/médico por ID e cadastro; controle transacional de conflitos |
| Estoque | Listagem, cadastro, edição e exclusão; cálculo de nível mínimo |
| Histórico médico | Listagem e cadastro vinculados a paciente e médico |
| Usuários | Listagem sem credenciais e cadastro administrativo com senha BCrypt |
| Relatórios | Indicadores calculados no MySQL e registro de relatórios |
| Backups | Geração de arquivo SQL de dados no servidor e histórico no MySQL |

O backup é um arquivo SQL de dados e pressupõe que o esquema do projeto já exista no banco de destino. Ele é gerado no diretório configurado; não é enviado ao GitHub nem incluído no ZIP acadêmico. O script de esquema e a migração estão em `docs/banco-de-dados` e `src/main/resources/db/migration`.

## Pacientes e banco legado
A migração incremental adicionou CPF, nascimento, telefone, e-mail e convênio sem remover as colunas legadas nem os registros existentes. Registros antigos podem permanecer sem CPF. CPF é normalizado e protegido por índice único; não há validação matemática dos dígitos verificadores, conforme decisão funcional. O ID do usuário responsável vem da sessão, nunca do navegador.

## Consultas e integridade
O cadastro valida data, status, paciente e perfil médico. Para consultas não canceladas, a aplicação bloqueia transacionalmente as linhas do paciente e do médico antes de verificar conflitos e inserir o agendamento. Isso serializa operações concorrentes que compartilhem paciente ou médico. A regra considera conflito no mesmo dia e horário exatos; o modelo não define duração, portanto não calcula sobreposição de intervalos. Consultas canceladas não bloqueiam novos agendamentos.

As chaves estrangeiras do MySQL protegem os vínculos entre consultas, pacientes e usuários. O índice único `uq_pacientes_cpf` impede CPFs duplicados. A regra de conflito de agenda é aplicada pela camada de serviço e pelos bloqueios transacionais, não por uma restrição única no esquema.

## Materiais incorporados
- Interface da Etapa 8.
- Modelos de domínio da Etapa 6.
- Testes JUnit da Etapa 7: PacienteTest, ConsultaTest e ItemEstoqueTest (17 métodos).
- Plano de testes e script SQL original.

Fontes: https://github.com/AnaClaraCruz1/medsinc-refatorado/tree/atividade-7 e https://github.com/AnaClaraCruz1/medsinc-web.

## Validação e situação da entrega
- Integração concluída na branch `main` pelo PR nº 3, mesclado em 05/12/2026.
- Suíte unitária executada no ZIP extraído no Windows em 05/12/2026: 54 testes, zero falhas, zero erros e zero ignorados; `BUILD SUCCESS`, Java 24.0.2.
- CI de validação integrada no PR nº 4, já mesclado na `main`: MySQL 8.4 descartável, esquema oficial criado do zero, migração incremental aplicada e fixtures fictícias carregadas; validação sintática JavaScript aprovada; 54 testes unitários e 9 testes de integração, todos aprovados. [Execução #86 pós-merge](https://github.com/AnaClaraCruz1/medsinc-web-integrado/actions/runs/47577794948) (sucesso; commit `421a1f759c6d53fdbc3a36d4c5ce14cd0a556025`).
- Os testes de integração verificam conexão/esquema, cadastro e listagem JDBC de consultas, conflitos por paciente e médico, cancelamento, alteração de status, perfil médico, geração do arquivo SQL de backup e concorrência de agendamento.
- Testes manuais informados pela autora: consultas (incluindo rejeição de agendamento passado e alteração administrativa de status), estoque, histórico médico, usuários e relatórios.
- Backup local gerado e localizado em 05/12/2026: `medsinc-backup-20261205-183408.sql`, 43.346 bytes, em `medsinc-auditoria/backups`. A autora informou que os dados de teste são fictícios. O arquivo permanece fora do GitHub e do ZIP.
- A geração do backup também foi exercitada na CI em diretório temporário. A CI confirmou a geração e a inspeção do arquivo SQL. A restauração do dump não foi executada; essa distinção é mantida para não declarar um procedimento que não foi realizado.

## Como obter o pacote acadêmico
1. Abra o repositório e confirme a branch `main`.
2. Clique em **Code → Download ZIP** ou use o [ZIP direto da branch principal](https://github.com/AnaClaraCruz1/medsinc-web-integrado/archive/refs/heads/main.zip).
3. Extraia e confira se o pacote contém o código-fonte e a documentação.
4. Não acrescente arquivos `.env`, senhas, diretórios `target` ou dumps SQL ao pacote.

A edição e exclusão de pacientes não fazem parte do escopo desta entrega, para evitar operações destrutivas em registros clínicos sem regras específicas de integridade.
