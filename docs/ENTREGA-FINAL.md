# Entrega final — MEDSiNC

## Versão integrada
- Repositório: https://github.com/AnaClaraCruz1/medsinc-web-integrado
- Branch de entrega: `main`
- Commit de integração: `2acc92e028184ebaa8f1ac87b8cb22b410a271a9`
- Pull request de auditoria: https://github.com/AnaClaraCruz1/medsinc-web-integrado/pull/3 (mesclado em 05/12/2026).

## Validação final
- GitHub Actions pós-merge: execução #67 concluída com sucesso.
- Java 17 e validação sintática JavaScript aprovados na CI.
- Pacote ZIP extraído e testado localmente no Windows em 05/12/2026 com Java 24.0.2.
- Suíte Maven local: 54 testes executados, zero falhas, zero erros e zero ignorados; resultado `BUILD SUCCESS`.
- Testes manuais informados: consultas (incluindo rejeição de agendamento passado e alteração administrativa de status), estoque, histórico médico, usuários e relatórios.
- Estrutura do pacote confirmada: `pom.xml`, `README.md` e esta documentação presentes.

## Backup
- Backup local informado: `medsinc-backup-20261205-183408.sql`, 43.346 bytes, em `medsinc-auditoria/backups`.
- A usuária informou que os dados utilizados são fictícios e não correspondem a pessoas reais.
- O arquivo foi mantido fora do GitHub e do ZIP de código; não é necessário para compilar ou executar os testes.
- **Limitação pendente:** a restauração do backup em banco isolado ainda não foi executada. A geração/localização do arquivo não comprova sua restauração. Não restaurar sobre o banco principal.

## Como obter o pacote acadêmico
1. Abra o repositório e confirme que está na branch `main`.
2. Clique em **Code → Download ZIP** ou use o [ZIP direto da branch principal](https://github.com/AnaClaraCruz1/medsinc-web-integrado/archive/refs/heads/main.zip).
3. Extraia e confira se o pacote contém o código-fonte e a documentação.
4. Não acrescente arquivos `.env`, senhas, diretórios `target` gerados localmente ou dumps SQL. O dump fica separado porque não é necessário para a entrega do código.

## Estado da entrega
A integração de código foi concluída, revisada e incorporada à `main`. A CI pós-merge e a execução local dos 54 testes passaram. Os testes manuais dos módulos informados também foram concluídos. A única limitação técnica ainda não executada é a restauração isolada do backup, registrada de forma explícita e sem comprometer o banco principal.
