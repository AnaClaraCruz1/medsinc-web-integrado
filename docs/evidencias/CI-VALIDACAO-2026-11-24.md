# Evidências de testes, correções e versionamento — MEDSiNC

Atualizado em 07/12/2026.

## Versão documentada

- Repositório: https://github.com/AnaClaraCruz1/medsinc-web-integrado
- Branch: `main`.
- Integração registrada nos pull requests nº 3 e nº 4.

## Testes automatizados

### Execução local

- Ambiente: Windows, Java 24.0.2.
- 54 testes unitários.
- Zero falhas, zero erros e zero testes ignorados.
- Resultado: `BUILD SUCCESS`.

### Integração com MySQL no GitHub Actions

- [Execução pré-merge #84](https://github.com/AnaClaraCruz1/medsinc-web-integrado/actions/runs/47577140199).
- 54 testes unitários e 10 testes de integração MySQL: 64 testes aprovados.
- MySQL 8.4 temporário; esquema criado pelo script do projeto e migração incremental aplicada.
- [Execução #108 — CI na branch main](https://github.com/AnaClaraCruz1/medsinc-web-integrado/actions/runs/47918284492).
- Foram verificados conexão, estrutura do banco, consultas, conflitos de agenda, cancelamento, alteração de status, perfil médico, geração e restauração do backup em schema temporário e concorrência.
- A validação sintática de `app.js` e `modules.js` foi aprovada.

### Integração após o merge

- [Execução #86 na branch main](https://github.com/AnaClaraCruz1/medsinc-web-integrado/actions/runs/47577794948).
- Resultado: execução concluída com sucesso.

## Testes manuais locais

A aplicação foi iniciada localmente e conectada ao MySQL. Os fluxos foram conferidos pela interface e os registros foram consultados diretamente no banco para confirmar a persistência.

Foram confirmados os seguintes módulos e cenários:

- [x] Pacientes: cadastro, pesquisa e consulta dos registros no banco.
- [x] Consultas: agendamento, validação de data passada e alteração administrativa de status.
- [x] Estoque: cadastro, alerta de estoque mínimo e exclusão de item de teste, com conferência da remoção no banco.
- [x] Histórico médico: validação de registro e de campo obrigatório.
- [x] Usuários e relatórios.
- [x] Autenticação, senha incorreta, controle de acesso por perfil, encerramento de sessão e proteção de rotas.
- [x] Responsividade da interface conferida no modo de dispositivo do navegador.
- [x] Geração local de backup SQL.

Os testes manuais correspondem às verificações realizadas na aplicação local e estão separados dos testes automatizados executados pela integração contínua.

## Política de preservação de pacientes e consultas

O cadastro de pacientes e os registros de consultas são preservados pela aplicação para manter a continuidade das informações e a rastreabilidade dos atendimentos. A interface não disponibiliza exclusão desses registros. As consultas permanecem no histórico e são acompanhadas por status, como agendada, finalizada ou cancelada.

A exclusão de itens de estoque foi verificada separadamente, inclusive com consulta ao banco após a operação.

## Bugtracking e versionamento

- [Issue #1 — correção na geração de backup](https://github.com/AnaClaraCruz1/medsinc-web-integrado/issues/1): corrigida e encerrada.
- [Issue #2 — correção no serviço de consultas](https://github.com/AnaClaraCruz1/medsinc-web-integrado/issues/2): corrigida e encerrada.
- A integração foi registrada no histórico Git por commits e pull requests nº 3 e nº 4, incorporados à branch `main`.

## Backup

A geração do arquivo SQL foi executada localmente e a geração e restauração foram verificadas pela integração contínua. O teste cria um schema temporário, aplica a estrutura e a migração, importa o arquivo, confere registros e remove o schema de teste. O dump local deve permanecer fora do GitHub e do ZIP acadêmico.
