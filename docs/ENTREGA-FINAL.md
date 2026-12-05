# Entrega final — MEDSiNC

## Versão integrada
- Repositório: https://github.com/AnaClaraCruz1/medsinc-web-integrado
- Branch de entrega: `main`
- Commit de integração: `2acc92e028184ebaa8f1ac87b8cb22b410a271a9`
- Pull request de auditoria: https://github.com/AnaClaraCruz1/medsinc-web-integrado/pull/3 (mesclado em 05/12/2026).

## Validação
- GitHub Actions pós-merge: execução #67 concluída com sucesso.
- Java 17 e validação sintática JavaScript aprovados.
- Suíte Maven: 54 testes aprovados, sem falhas, erros ou ignorados na execução da auditoria.
- Testes manuais informados: consultas (incluindo rejeição de agendamento passado e alteração administrativa de status), estoque, histórico médico, usuários e relatórios.

## Backup e proteção de dados
- Backup local informado: `medsinc-backup-20261205-183408.sql`, 43.346 bytes, em `medsinc-auditoria/backups`.
- O arquivo não foi enviado ao GitHub nem incluído no código versionado.
- O dump pode conter dados pessoais e hashes de senha. Deve permanecer em armazenamento protegido e fora de qualquer pacote acadêmico compartilhado.
- **Limitação pendente:** não foi comprovada a restauração em banco isolado. A existência do arquivo não comprova sua integridade nem a possibilidade de restauração. Não restaurar sobre o banco principal.

## Como obter o pacote acadêmico
1. Abra o repositório e confirme que está na branch `main`.
2. Clique em **Code → Download ZIP**.
3. Extraia e confira se o pacote contém o código-fonte e a documentação.
4. Não acrescente pastas locais `backups`, arquivos `.env`, senhas, dumps SQL, dados pessoais ou diretórios `target` gerados localmente.

Link direto para o ZIP da branch principal:
https://github.com/AnaClaraCruz1/medsinc-web-integrado/archive/refs/heads/main.zip

## Estado da entrega
A integração de código foi concluída e a CI pós-merge passou. A restauração isolada do backup permanece como limitação técnica documentada; não foi simulada nem declarada como concluída.
