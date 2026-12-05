# Plano de integração — Etapa 9

## Fontes
- Etapa 6: https://github.com/AnaClaraCruz1/medsinc-refatorado
- Etapa 7: testes JUnit e plano de testes incorporados ao projeto.
- Etapa 8: https://github.com/AnaClaraCruz1/medsinc-web.

## Implementação concluída

- [x] Projeto Maven com Spring Boot e interface web integrados.
- [x] Banco MySQL conectado por JDBC.
- [x] Migração incremental de pacientes, preservando dados legados.
- [x] Autenticação, controle de sessão e permissões por perfil.
- [x] Cadastro e consulta de pacientes.
- [x] Agendamento e gerenciamento de consultas.
- [x] Estoque.
- [x] Histórico médico.
- [x] Usuários.
- [x] Relatórios.
- [x] Geração de backup SQL.
- [x] Testes automatizados e integração contínua.

## Validação local e manual

- [x] Etapa 6: cinco testes aprovados, conforme histórico.
- [x] Etapa 7: 17 testes de domínio aprovados, conforme histórico.
- [x] Etapa 8: páginas e fluxo demonstrativo conferidos.
- [x] Etapa 9: 54 testes unitários executados localmente no Windows com Java 24.0.2; zero falhas, erros ou ignorados.
- [x] Aplicação iniciada localmente e conectada ao MySQL; autora confirmou funcionamento normal e validação dos fluxos em 05/12/2026.
- [x] Consultas, estoque, histórico médico, usuários e relatórios validados manualmente pela autora.
- [x] Geração local de backup SQL confirmada.

## Validação automatizada com MySQL

- [x] MySQL 8.4 temporário configurado no GitHub Actions.
- [x] Esquema criado pelo script `docs/banco-de-dados/medsinc_schema_etapa6.sql`.
- [x] Migração `V1__ampliar_dados_paciente.sql` aplicada.
- [x] 54 testes unitários e 9 testes de integração executados: 63 aprovados.
- [x] Conexão, esquema, consultas, conflitos de agenda, cancelamento, status, perfil médico e backup testados.
- [x] Concorrência de agendamentos testada com duas transações simultâneas.
- [x] CI pré-merge #84: https://github.com/AnaClaraCruz1/medsinc-web-integrado/actions/runs/47577140199.
- [x] CI pós-merge #86: https://github.com/AnaClaraCruz1/medsinc-web-integrado/actions/runs/47577794948.

## Backup

A geração do arquivo SQL foi validada localmente e na CI. A restauração do dump em outro banco não foi executada. O arquivo de backup local não deve ser enviado ao GitHub nem incluído no ZIP acadêmico.

## Entrega

A implementação e os testes previstos para a entrega acadêmica foram concluídos. Não há pendência de validação da conexão MySQL.