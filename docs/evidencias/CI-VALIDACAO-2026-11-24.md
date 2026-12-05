# Evidências de testes, correções e versionamento — MEDSiNC

Atualizado em 05/12/2026 após o merge do PR nº 4 na branch `main`.

## Estado da versão entregue

- Repositório: https://github.com/AnaClaraCruz1/medsinc-web-integrado
- Branch: `main`.
- Commit de integração funcional: `421a1f759c6d53fdbc3a36d4c5ce14cd0a556025`.
- PR nº 3: integração principal.
- PR nº 4: integração MySQL, testes de integração e proteção transacional de agendamentos; mesclado na `main`.

## Testes automatizados

### Execução local no ZIP
- Windows, Java 24.0.2.
- 54 testes unitários: 0 falhas, 0 erros e 0 ignorados.
- Resultado: `BUILD SUCCESS`.

### CI integrada com MySQL
- Execução pré-merge #84: https://github.com/AnaClaraCruz1/medsinc-web-integrado/actions/runs/47577140199
- Resultado: 54 testes unitários + 9 testes de integração MySQL = 63 testes; 0 falhas, 0 erros e 0 ignorados.
- MySQL 8.4 descartável; esquema oficial criado; migração incremental aplicada; fixtures fictícias carregadas.
- `app.js` e `modules.js` aprovados em validação sintática.
- Cenários integrados: conexão e esquema, cadastro/listagem JDBC de consultas, conflito por paciente, conflito por médico, cancelamento que libera horário, alteração de status persistida, perfil médico, geração/inspeção de SQL de backup e concorrência entre duas transações para o mesmo paciente/horário (uma aceita).

### CI após merge
- Execução #86 na `main`: https://github.com/AnaClaraCruz1/medsinc-web-integrado/actions/runs/47577794948
- Commit: `421a1f759c6d53fdbc3a36d4c5ce14cd0a556025`.
- Resultado: `success`; preparação do MySQL, JDK 17, Node.js, validação sintática JavaScript e etapa de testes concluídas com sucesso.

## Testes manuais confirmados pela autora

- [x] Aplicação iniciada localmente e acesso à área administrativa.
- [x] Consultas: rejeição de agendamento com data passada e alteração administrativa de status.
- [x] Estoque.
- [x] Histórico médico.
- [x] Usuários.
- [x] Relatórios.
- [x] Geração do backup SQL local `medsinc-backup-20261205-183408.sql`, 43.346 bytes, localizado em `medsinc-auditoria/backups`.
- Os testes manuais acima são registros da confirmação da autora; não devem ser confundidos com os testes automatizados da CI.

## Bugtracking e correções

- [Issue #1 — tratar IOException na geração de backup](https://github.com/AnaClaraCruz1/medsinc-web-integrado/issues/1): correção aplicada, evidência de CI registrada e issue encerrada.
- [Issue #2 — corrigir trecho Java no serviço de consultas](https://github.com/AnaClaraCruz1/medsinc-web-integrado/issues/2): correção aplicada, evidência de CI registrada e issue encerrada.
- Ambas as issues estão fechadas.
- A evolução e integração foram versionadas por commits e PRs nº 3 e nº 4, ambos incorporados à `main`.

## Observação específica sobre backup

A geração do SQL foi exercitada localmente e em teste automatizado, que verificou existência e conteúdo do arquivo. A restauração do dump em outro banco não foi executada e, portanto, não é declarada como validada. O arquivo local permanece fora do GitHub e do ZIP acadêmico.

## Escopo acadêmico e produção

A implementação atende ao escopo acadêmico registrado para a Etapa 9. Endurecimento adicional para produção (HTTPS/cookie Secure, limitação de tentativas, política de retenção e avaliação de segurança independente) é uma etapa operacional distinta, não um requisito pendente da entrega acadêmica.
