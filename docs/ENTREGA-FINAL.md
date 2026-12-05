# Entrega final — MEDSiNC

## Versão integrada
- Repositório: https://github.com/AnaClaraCruz1/medsinc-web-integrado
- Branch de entrega: `main`.
- Commit atual da integração: `421a1f759c6d53fdbc3a36d4c5ce14cd0a556025`.
- PR nº 3: integração principal.
- PR nº 4: validação integrada com MySQL e proteção transacional de agendamentos; mesclado na `main` em 05/12/2026.

## Validação comprovada
- Pacote ZIP extraído e testado localmente no Windows em 05/12/2026 com Java 24.0.2.
- Suíte Maven local registrada: 54 testes unitários, zero falhas, zero erros e zero ignorados; `BUILD SUCCESS`.
- CI pré-merge: 54 testes unitários + 9 testes de integração MySQL, total de 63, zero falhas, zero erros e zero ignorados; validação sintática de `app.js` e `modules.js` aprovada.
- CI pós-merge na branch `main`: [execução #86](https://github.com/AnaClaraCruz1/medsinc-web-integrado/actions/runs/47577794948), concluída com sucesso no commit `421a1f759c6d53fdbc3a36d4c5ce14cd0a556025`. O job executou com sucesso preparação do MySQL, configuração do JDK 17 e Node.js, validação sintática JavaScript e testes unitários e de integração.
- Ambiente CI: MySQL 8.4 descartável; criação do banco pelo script oficial; aplicação da migração incremental de pacientes; carga exclusiva de registros fictícios.
- Integração MySQL: conexão e esquema migrado; cadastro/listagem de consultas; conflito de mesmo paciente; conflito de mesmo médico; cancelamento que libera o horário; alteração de status com persistência; validação de perfil médico; geração e inspeção do SQL de backup.
- Concorrência: duas requisições simultâneas para o mesmo paciente e horário foram testadas em transações distintas; exatamente uma foi aceita.
- Validação manual informada pela autora: fluxos de consulta, incluindo rejeição de agendamento passado e alteração administrativa de status; estoque; histórico médico; usuários; relatórios.
- O bugtracking está registrado no GitHub: [Issue #1 — correção de IOException no serviço de backup](https://github.com/AnaClaraCruz1/medsinc-web-integrado/issues/1) e [Issue #2 — correção de trecho Java no serviço de consultas](https://github.com/AnaClaraCruz1/medsinc-web-integrado/issues/2), ambas encerradas após correção e evidência de CI.
- As alterações e integrações foram versionadas no histórico Git, com PRs nº 3 e nº 4 mesclados na `main`.

## Consultas: regra e proteção
Os fluxos manuais de consulta foram validados pela autora. O teste integrado adicional cobre o caso-limite de requisições simultâneas, com bloqueios transacionais de paciente e médico. A regra de conflito considera o mesmo dia e horário exatos; o modelo não possui duração para calcular sobreposição de intervalos.

## Backup
- Backup local gerado e localizado: `medsinc-backup-20261205-183408.sql`, 43.346 bytes, em `medsinc-auditoria/backups`.
- O arquivo permanece fora do GitHub e do ZIP de código.
- A CI gera um SQL em diretório temporário e verifica sua existência e conteúdo.
- A restauração do dump não foi executada; não é declarada como teste concluído.

## Segurança e limites
- Senhas novas armazenadas com BCrypt; migração de credencial legada após autenticação válida.
- Sessão HttpOnly e SameSite=Lax; filtro CSRF aplicado aos métodos de escrita.
- Permissões por perfil nos módulos protegidos.
- Esta é uma entrega acadêmica, não uma certificação para produção. Implantação real exigiria HTTPS/cookie Secure, limitação de tentativas, revisão de retenção e avaliação de segurança independente.

## Pacote acadêmico
- Repositório: https://github.com/AnaClaraCruz1/medsinc-web-integrado
- ZIP da branch principal: https://github.com/AnaClaraCruz1/medsinc-web-integrado/archive/refs/heads/main.zip
- Não incluir arquivos `.env`, senhas, diretórios `target` ou dumps SQL no pacote.

A edição e exclusão de pacientes permanecem fora do escopo desta entrega, para evitar operações destrutivas em registros clínicos sem regras específicas de integridade.
