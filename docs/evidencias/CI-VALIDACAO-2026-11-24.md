# Evidência de validação automatizada — atualização em 05/12/2026

## Execução principal com relatório detalhado

- Workflow: Build and test
- Execução: https://github.com/AnaClaraCruz1/medsinc-web-integrado/actions/runs/45498427285
- Commit validado: `0790a4aaf207e1c6a979bf24ac77af3f2d45fc99`
- Ambiente: Ubuntu, Temurin Java 17 e Node.js 22
- Resultado: sucesso

### Etapas executadas
1. Checkout do repositório.
2. Configuração do JDK 17.
3. Configuração do Node.js 22.
4. Verificação sintática de `src/main/resources/static/assets/js/app.js` com `node --check`.
5. Verificação sintática de `src/main/resources/static/assets/js/modules.js` com `node --check`.
6. Execução de `mvn --batch-mode --no-transfer-progress clean test`.

### Resultado dos testes
- Testes executados: 36
- Falhas: 0
- Erros: 0
- Ignorados: 0
- Build: `BUILD SUCCESS`

Distribuição registrada:
- AutenticacaoWebServiceTest: 4
- PacienteConsultaServiceTest: 4
- ConsultaServiceTest: 7
- PacienteCadastroServiceTest: 4
- ConsultaTest: 4
- PacienteTest: 5
- ItemEstoqueTest: 8

## Revalidação após atualização da documentação

As duas alterações documentais subsequentes também dispararam o workflow completo `Build and test`. Ambas as execuções terminaram com conclusão `success`:

- Execução #37, commit `d3fa3c5bc348eba8ca19566d3ca1aad997dbf447`: https://github.com/AnaClaraCruz1/medsinc-web-integrado/actions/runs/47550621173
- Execução #38, commit `72f5b8c24733793837669ad8d9fcaf2d6562cbfb`: https://github.com/AnaClaraCruz1/medsinc-web-integrado/actions/runs/47550624552

Na execução #38, os resumos de etapas confirmam sucesso em checkout, configuração do JDK 17, configuração do Node.js, validação sintática JavaScript e execução dos testes Maven. A contagem detalhada de 36 testes acima corresponde à execução principal #45498427285; não se atribui uma contagem específica às execuções documentais sem consultar seus logs detalhados.

## CI da auditoria e da alteração de status — 05/12/2026

- Execução: https://github.com/AnaClaraCruz1/medsinc-web-integrado/actions/runs/47568486098
- Commit validado: `703eebb632af8c40604efe103e2e7bdf543ff774`
- Resultado: `success`.
- Ambiente: Java 17, Node.js, validação sintática JavaScript e Maven.
- Testes Maven: 54 executados, 0 falhas, 0 erros e 0 ignorados; `BUILD SUCCESS`.
- A suíte inclui testes adicionais para regras de datas/conflitos, alteração de status e autorização do endpoint de status.

## Validação manual informada pela usuária — 05/12/2026

- [x] A usuária confirmou que a aplicação iniciou no ambiente local e que conseguiu acessar a tela administrativa.
- [x] A usuária confirmou que a ação de alteração de status funcionou no navegador e marcou o item correspondente no checklist da conversa.
- [x] A rejeição de consulta agendada com data passada já havia sido testada manualmente e confirmada em conversa anterior.
- Limite: esta confirmação cobre os fluxos acima. Não comprova smoke tests de todos os módulos, permissões de todos os perfis, nem geração/restauração de backup.

## Bugtracking

- Issue #1 — https://github.com/AnaClaraCruz1/medsinc-web-integrado/issues/1 — falha de compilação no serviço de backup; corrigida e encerrada.
- Issue #2 — https://github.com/AnaClaraCruz1/medsinc-web-integrado/issues/2 — trecho Java inválido no serviço de consultas; corrigido e encerrado.
- Consulta em 05/12/2026: Issues #1 e #2 encerradas; nenhuma issue aberta.

## Limite desta evidência

Esta evidência comprova as execuções automatizadas listadas e registra somente os testes manuais efetivamente confirmados pela usuária. Não substitui a validação dos demais módulos, permissões de todos os perfis, CSRF e geração/restauração de backup. Esses itens permanecem no plano de integração até sua execução e registro.



## Validação manual complementar — 05/12/2026

- [x] A usuária confirmou a conferência dos módulos Histórico médico, Usuários e Relatórios.
- [x] A usuária confirmou a geração do backup SQL `medsinc-backup-20261205-183408.sql`, com 43.346 bytes, localizado em `medsinc-auditoria/backups` (listagem do PowerShell fornecida em conversa).
- [ ] A restauração do backup em banco de teste isolado não foi executada nem comprovada; a existência do arquivo não substitui esse teste.
- [ ] O backup contém potencialmente dados pessoais e hashes de senha e, por isso, não deve ser versionado nem incluído no pacote acadêmico.
