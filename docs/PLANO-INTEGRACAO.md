# Plano de integração — Etapa 9

## Origem dos componentes

- **Etapa 6:** estrutura Java e regras de negócio do projeto [medsinc-refatorado](https://github.com/AnaClaraCruz1/medsinc-refatorado).
- **Etapa 7:** testes JUnit e plano de testes incorporados à evolução do projeto.
- **Etapa 8:** interface web do projeto [medsinc-web](https://github.com/AnaClaraCruz1/medsinc-web).

## Integração implementada

A aplicação foi organizada como projeto Maven com Spring Boot, API REST e interface web servida pelo próprio sistema. A comunicação entre a interface e o back-end ocorre por endpoints JSON, e a persistência é realizada no MySQL por JDBC.

Os módulos integrados incluem:

- Autenticação, sessão e permissões por perfil.
- Cadastro, consulta e pesquisa de pacientes.
- Agendamento e gerenciamento de consultas.
- Controle de estoque.
- Histórico médico.
- Gerenciamento de usuários.
- Relatórios.
- Geração de backup SQL.

A migração incremental amplia os dados de pacientes sem remover as colunas anteriores ou descartar os registros legados.

## Validação local e funcional

- [x] Testes de domínio da Etapa 6 executados e aprovados, conforme histórico do projeto.
- [x] Os 17 testes JUnit da Etapa 7 foram preservados e aprovados na etapa correspondente.
- [x] Interface e fluxo web da Etapa 8 integrados à aplicação.
- [x] Aplicação iniciada localmente no Windows e conectada ao MySQL.
- [x] 54 testes unitários executados localmente com Java 24.0.2, sem falhas, erros ou testes ignorados.
- [x] Fluxos de pacientes, consultas, estoque, histórico médico, usuários e relatórios conferidos manualmente.
- [x] Autenticação, permissões, validações de dados, encerramento de sessão e proteção de rotas conferidos.
- [x] Persistência confirmada por consulta direta aos registros no MySQL.
- [x] Geração local de arquivo SQL de backup confirmada.

## Validação automatizada com MySQL

A integração contínua utiliza uma instância temporária do MySQL 8.4. O processo prepara o banco com o script do projeto, aplica a migração incremental e executa os testes automatizados.

- [x] Preparação do esquema e aplicação da migração.
- [x] 54 testes unitários aprovados.
- [x] 10 testes de integração com MySQL aprovados.
- [x] 64 testes aprovados no total.
- [x] Conexão, esquema, persistência, consultas, conflitos de agenda, cancelamento, alteração de status e perfil médico verificados.
- [x] Concorrência de agendamentos verificada com transações simultâneas.
- [x] Geração e restauração de backup verificadas em schema temporário isolado.
- [x] CI na branch `main`, execução #108: https://github.com/AnaClaraCruz1/medsinc-web-integrado/actions/runs/47918284492.

## Decisões de preservação dos registros

O cadastro de pacientes e os registros de consultas são mantidos para preservar a continuidade das informações e a rastreabilidade dos atendimentos. Por essa razão, a interface não disponibiliza exclusão desses registros.

O acompanhamento das consultas ocorre por alteração de status — por exemplo, agendada, finalizada ou cancelada — sem apagar o registro original. A exclusão de itens de estoque permanece disponível conforme as regras do módulo.

## Backup e dados

A geração do arquivo SQL foi validada localmente e na integração contínua. A restauração também foi executada na CI em um schema temporário: o teste cria o schema, aplica a estrutura da Etapa 6 e a migração V1, importa o backup, confere registros e remove o schema de teste. O arquivo contém dados do banco e deve permanecer em local protegido, fora do GitHub e do pacote acadêmico.

## Resultado

A integração entre as etapas, a conexão local com MySQL, os fluxos funcionais verificados e a suíte automatizada estão concluídos e documentados. Os resultados das verificações manuais e automatizadas são apresentados separadamente para manter clara a origem de cada evidência.
