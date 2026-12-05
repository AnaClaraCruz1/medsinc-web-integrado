# Evidências de testes, correções e versionamento — MEDSiNC

Atualizado em 05/12/2026.

## Versão entregue

- Repositório: https://github.com/AnaClaraCruz1/medsinc-web-integrado
- Branch: `main`.
- Integração realizada pelos PRs nº 3 e nº 4.

## Testes automatizados

### Execução local
- Windows, Java 24.0.2.
- 54 testes unitários.
- Zero falhas, zero erros e zero ignorados.
- Resultado: `BUILD SUCCESS`.

### Integração com MySQL no GitHub Actions
- [Execução pré-merge #84](https://github.com/AnaClaraCruz1/medsinc-web-integrado/actions/runs/47577140199).
- 54 testes unitários + 9 testes de integração MySQL = 63 testes aprovados.
- MySQL 8.4 temporário; esquema criado pelo script do projeto e migração incremental aplicada.
- Testes de conexão, esquema, consultas, conflitos de agenda, cancelamento, alteração de status, perfil médico, geração de backup e concorrência.
- Validação sintática de `app.js` e `modules.js` aprovada.

### Integração após o merge
- [Execução #86 na branch main](https://github.com/AnaClaraCruz1/medsinc-web-integrado/actions/runs/47577794948).
- Resultado: sucesso.

## Teste manual local confirmado pela autora

Em 05/12/2026, a autora confirmou que conseguiu iniciar a aplicação conectada ao MySQL e que o sistema está funcionando normalmente, com validações dos fluxos.

Também foram confirmados os seguintes módulos:
- [x] Consultas, incluindo rejeição de data passada e alteração administrativa de status.
- [x] Estoque.
- [x] Histórico médico.
- [x] Usuários.
- [x] Relatórios.
- [x] Geração local de backup SQL.

Os testes manuais são evidências da execução da autora e estão separados dos testes automatizados.

## Bugtracking e versionamento

- [Issue #1 — correção na geração de backup](https://github.com/AnaClaraCruz1/medsinc-web-integrado/issues/1): corrigida e encerrada.
- [Issue #2 — correção no serviço de consultas](https://github.com/AnaClaraCruz1/medsinc-web-integrado/issues/2): corrigida e encerrada.
- A integração foi registrada no histórico Git por commits e PRs nº 3 e nº 4, incorporados à branch `main`.

## Backup

A geração do arquivo SQL foi executada localmente e também verificada pela CI. A restauração do arquivo em outro banco não foi executada. Isso não altera o resultado positivo da conexão local com MySQL nem dos testes de funcionamento do sistema.

O dump local deve permanecer fora do GitHub e do ZIP acadêmico.

