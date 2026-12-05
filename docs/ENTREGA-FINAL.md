# Entrega final — MEDSiNC

## Versão integrada
- Repositório: https://github.com/AnaClaraCruz1/medsinc-web-integrado
- Branch de entrega atual: `main` (a validação adicional está proposta no PR nº 4).
- Commit de integração original: `2acc92e028184ebaa8f1ac87b8cb22b410a271a9`.
- PR nº 3: integração principal mesclada em 05/12/2026.
- PR nº 4: validação integrada com MySQL e proteção transacional de agendamentos, ainda aguardando revisão/integração.

## Validação comprovada
- Pacote ZIP extraído e testado localmente no Windows em 05/12/2026 com Java 24.0.2.
- Suíte Maven local: 54 testes unitários, zero falhas, zero erros e zero ignorados; `BUILD SUCCESS`.
- CI do PR nº 4: [execução #78](https://github.com/AnaClaraCruz1/medsinc-web-integrado/actions/runs/47576822694), concluída com sucesso.
- Ambiente CI: MySQL 8.4 descartável; criação do banco pelo script oficial; aplicação da migração incremental de pacientes; carga de registros exclusivamente fictícios.
- Resultado CI: 54 testes unitários + 9 testes de integração MySQL, totalizando 63 testes, zero falhas, zero erros e zero ignorados. Validação sintática de `app.js` e `modules.js` aprovada.
- Integração MySQL: conexão e esquema migrado; cadastro/listagem de consultas; conflito de mesmo paciente; conflito de mesmo médico; cancelamento que libera o horário; alteração de status com persistência; validação de perfil médico; geração e inspeção do SQL de backup.
- Concorrência: duas requisições simultâneas para o mesmo paciente e horário foram testadas em transações distintas; exatamente uma foi aceita.

## Consultas: regra e proteção
A autora já havia validado manualmente os fluxos de consulta no navegador, inclusive rejeição de agendamento passado e alteração administrativa de status. A ressalva técnica anterior não significava falha nesses fluxos; dizia respeito ao caso-limite de requisições simultâneas. O PR nº 4 acrescenta bloqueios transacionais de paciente e médico e teste concorrente real em MySQL. A regra de conflito continua sendo para o mesmo dia e horário exatos; o modelo não possui duração para calcular sobreposição de intervalos.

## Backup
- Backup local gerado e localizado: `medsinc-backup-20261205-183408.sql`, 43.346 bytes, em `medsinc-auditoria/backups`.
- A autora informou que os dados usados são fictícios.
- O arquivo permanece fora do GitHub e do ZIP de código.
- O teste automatizado adicional gera um arquivo SQL em diretório temporário e verifica sua existência e conteúdo.
- A restauração não foi executada. A geração e o armazenamento do arquivo estão comprovados; não se afirma que um procedimento de restauração tenha sido validado.

## Segurança e limites
- Senhas novas armazenadas com BCrypt; migração de credencial legada após autenticação válida.
- Sessão HttpOnly e SameSite=Lax; filtro CSRF aplicado aos métodos de escrita, inclusive PATCH.
- Permissões por perfil nos módulos protegidos.
- Trata-se de entrega acadêmica, não de certificação para produção. Implantação real exigiria HTTPS/cookie Secure, limitação de tentativas, revisão de retenção e avaliação de segurança independente.

## Como obter o pacote acadêmico
1. Abra o repositório e confirme a branch `main`.
2. Use **Code → Download ZIP** ou o [ZIP direto da branch principal](https://github.com/AnaClaraCruz1/medsinc-web-integrado/archive/refs/heads/main.zip).
3. Não acrescente `.env`, senhas, diretórios `target` ou dumps SQL ao pacote.

## Estado
A versão principal da integração foi validada localmente e por CI. As melhorias de teste com MySQL e proteção transacional foram executadas com sucesso na branch do PR nº 4; a incorporação dessas alterações à `main` depende da revisão/aprovação do PR.
