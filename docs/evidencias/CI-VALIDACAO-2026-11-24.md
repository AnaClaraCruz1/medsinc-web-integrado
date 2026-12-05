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

## Bugtracking

- Issue #1 — https://github.com/AnaClaraCruz1/medsinc-web-integrado/issues/1 — falha de compilação no serviço de backup; corrigida e encerrada.
- Issue #2 — https://github.com/AnaClaraCruz1/medsinc-web-integrado/issues/2 — trecho Java inválido no serviço de consultas; corrigido e encerrado.
- Consulta em 05/12/2026: Issues #1 e #2 encerradas; nenhuma issue aberta.

## Limite desta evidência

Esta evidência comprova compilação, testes automatizados e sintaxe dos arquivos JavaScript no ambiente da CI. Não substitui a execução local conectada ao MySQL nem os testes manuais de interface, permissões, CSRF e geração/restauração de backup. Esses itens permanecem no plano de integração até sua execução e registro.

