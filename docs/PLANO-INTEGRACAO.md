# Plano consolidado de integração — Etapa 9

Este documento separa implementação, testes automatizados e validações manuais. Os testes manuais já aprovados pela autora permanecem registrados e não precisam ser repetidos sem motivo de regressão.

## Fontes
- Etapa 6 — https://github.com/AnaClaraCruz1/medsinc-refatorado
- Etapa 7 — testes JUnit e plano de testes incorporados no projeto.
- Etapa 8 — https://github.com/AnaClaraCruz1/medsinc-web

## Implementação concluída
- [x] Projeto Maven Spring Boot e interface da Etapa 8 integrados com modelos da Etapa 6 e testes da Etapa 7.
- [x] Migração incremental de pacientes, preservando colunas legadas e registros existentes.
- [x] Autenticação por sessão, BCrypt e migração de senha legada após login válido.
- [x] Proteção CSRF para métodos de escrita, incluindo POST, PUT, PATCH e DELETE.
- [x] Autorização por perfil para estoque, histórico, usuários, relatórios e backups.
- [x] Consulta, pesquisa e cadastro de pacientes via JDBC; usuário responsável obtido da sessão.
- [x] Consultas com relacionamento por IDs reais, validação de datas/status, conflito por paciente ou médico e alteração administrativa de status.
- [x] Estoque com listagem, cadastro, edição, exclusão e indicação de nível mínimo.
- [x] Histórico médico, gestão de usuários, relatórios e geração de backup SQL.
- [x] Workflow GitHub Actions com validação JavaScript, testes Maven e banco MySQL descartável.
- [x] Bloqueios transacionais para serializar agendamentos concorrentes que compartilhem paciente ou médico.

## Validação local e manual
- [x] Etapa 6: cinco testes aprovados, conforme histórico.
- [x] Etapa 7: 17 testes de domínio aprovados, conforme histórico.
- [x] Etapa 8: páginas e fluxo demonstrativo conferidos manualmente.
- [x] Etapa 9: suíte Maven executada no ZIP extraído no Windows em 05/12/2026: 54 testes, zero falhas, zero erros, zero ignorados; BUILD SUCCESS com Java 24.0.2.
- [x] A autora validou no navegador a rejeição de consulta agendada com data passada e a alteração administrativa do status de consulta.
- [x] A autora confirmou os testes manuais de estoque, histórico médico, usuários e relatórios em 05/12/2026.
- [x] A autora gerou e localizou o arquivo `medsinc-backup-20261205-183408.sql` (43.346 bytes) em `medsinc-auditoria/backups`. O arquivo permanece local e fora do GitHub/ZIP.

## Validação automatizada integrada — PR nº 4 (mesclado na main)
- [x] Criar serviço MySQL 8.4 descartável no GitHub Actions.
- [x] Criar banco e tabelas usando `docs/banco-de-dados/medsinc_schema_etapa6.sql`.
- [x] Aplicar a migração incremental `V1__ampliar_dados_paciente.sql`.
- [x] Carregar somente registros fictícios de CI, sem usar credenciais ou dados do banco local.
- [x] Executar validação sintática de `app.js` e `modules.js`.
- [x] Executar 54 testes unitários e 9 testes de integração MySQL: total de 63, zero falhas, zero erros e zero ignorados.
- [x] Validar conexão e esquema migrado, cadastro/listagem JDBC, conflitos por paciente/médico, cancelamento, alteração de status e validação de perfil médico.
- [x] Testar duas transações concorrentes tentando reservar o mesmo paciente e horário; exatamente uma foi aceita.
- [x] Gerar backup SQL em diretório temporário e conferir existência e conteúdo do arquivo, sem tocar em banco principal e sem executar restauração.
- [x] Execução #84 concluída com sucesso antes do merge (63 testes): https://github.com/AnaClaraCruz1/medsinc-web-integrado/actions/runs/47577140199.
- [x] Execução #86 concluída com sucesso após o merge na `main`: https://github.com/AnaClaraCruz1/medsinc-web-integrado/actions/runs/47577794948.

## Backup e dados
O arquivo local está gerado e armazenado fora do repositório. A CI também comprovou que o serviço consegue gerar um SQL não vazio com dados de teste. A restauração não foi executada e não é tratada como requisito para concluir a entrega acadêmica; não afirmar que a recuperação foi testada. O dump não deve ser enviado ao GitHub nem incluído no ZIP.

## Segurança e escopo
- [x] Dumps, backups, arquivos de ambiente e saídas de build excluídos da entrega versionada.
- [x] Senhas não retornadas pela listagem de usuários; novas senhas armazenadas com BCrypt.
- [x] Permissões por perfil e proteção CSRF nos métodos de escrita.
- [x] Edição/exclusão de pacientes mantidas fora do escopo para evitar operações destrutivas sem regras específicas de integridade.
- [ ] Hardening para produção (HTTPS/cookie Secure, limitação de tentativas, política de retenção e avaliação de segurança independente) permanece fora do escopo acadêmico.

## Regra de evidência
Não marcar restauração, validação manual ou cobertura de fluxo como concluídas sem execução real. Os testes unitários, os testes de integração com MySQL e os testes manuais da autora são evidências distintas e devem continuar identificados dessa forma.
