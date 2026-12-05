# Plano consolidado de integração — Etapa 9

Este documento distingue implementação de validação. Os testes manuais já aprovados em pacientes não devem ser repetidos sem necessidade de regressão.

## Fontes
- Etapa 6 — https://github.com/AnaClaraCruz1/medsinc-refatorado
- Etapa 7 — testes JUnit e plano de testes incorporados no projeto.
- Etapa 8 — https://github.com/AnaClaraCruz1/medsinc-web

## Implementação
- [x] Criar projeto Maven Spring Boot.
- [x] Incorporar interface da Etapa 8, modelos da Etapa 6 e testes JUnit da Etapa 7.
- [x] Criar migração incremental de pacientes; aplicada no MySQL local e conferida pela usuária.
- [x] Implementar autenticação por sessão, BCrypt e migração de senha legada após login válido.
- [x] Implementar proteção CSRF por token de sessão para login e operações POST, PUT e DELETE.
- [x] Implementar autorização por perfil para estoque, histórico, usuários, relatórios e backups.
- [x] Implementar consulta, pesquisa e cadastro de pacientes via JDBC; ID do usuário responsável vem da sessão.
- [x] Integrar tela de cadastro, consulta, login, logout e contador do painel.
- [x] Implementar API JDBC de consultas e tela integrada, com relacionamento por IDs reais.
- [x] Implementar estoque com listagem, cadastro, edição, exclusão e indicação de nível mínimo.
- [x] Implementar histórico médico com listagem e cadastro relacionados a paciente e médico.
- [x] Implementar gestão de usuários com listagem sem credenciais e cadastro com senha BCrypt.
- [x] Implementar indicadores e registro de relatórios persistidos no MySQL.
- [x] Implementar geração de backup SQL de dados no servidor e histórico de execução.
- [x] Adicionar workflow GitHub Actions para validação de sintaxe JS e execução Maven.
- [x] Delimitar edição/exclusão de pacientes fora do escopo desta entrega: não habilitar alterações destrutivas em registros clínicos sem regras e validação de integridade específicas.

## Validação já realizada
- [x] Etapa 6: cinco testes aprovados, conforme histórico do projeto.
- [x] Etapa 7: 17 testes de domínio aprovados, conforme histórico do projeto.
- [x] Etapa 8: páginas e fluxo demonstrativo conferidos manualmente.
- [x] Etapa 9, primeira rodada: 21 testes aprovados antes das alterações dos módulos.
- [x] Etapa 9, pacientes: 29 testes aprovados localmente e 11 verificações manuais aprovadas, incluindo cadastro fictício, CPF duplicado, validações, login e proteção após logout.
- [x] CI do commit `0790a4aaf207e1c6a979bf24ac77af3f2d45fc99`: JavaScript validado com `node --check`; 36 testes Maven aprovados, zero falhas/erros/ignorados, BUILD SUCCESS. Evidência: https://github.com/AnaClaraCruz1/medsinc-web-integrado/actions/runs/45498427285
- [x] CI da atualização documental — execução #37, commit `d3fa3c5bc348eba8ca19566d3ca1aad997dbf447`: workflow concluído com sucesso. https://github.com/AnaClaraCruz1/medsinc-web-integrado/actions/runs/47550621173
- [x] CI da versão documental mais recente — execução #38, commit `72f5b8c24733793837669ad8d9fcaf2d6562cbfb`: etapas de checkout, configuração Java 17, Node.js, validação sintática JavaScript e testes Maven concluídas com sucesso. https://github.com/AnaClaraCruz1/medsinc-web-integrado/actions/runs/47550624552
- [x] Atualizar o clone com `git pull`, gerar o pacote local e iniciar o Spring Boot na versão final; a usuária confirmou a conclusão dessa sequência em 05/12/2026. O log detalhado do Maven não foi anexado à conversa.
- [x] Validar manualmente no navegador a rejeição de consulta agendada com data passada, conforme confirmação anterior da usuária.
- [x] Validar manualmente no navegador a nova ação administrativa de alteração de status de consulta agendada; a usuária confirmou que o teste funcionou em 05/12/2026.
- [x] Smoke tests manuais informados pela usuária em 05/12/2026: histórico médico, usuários e relatórios abriram/funcionaram conforme conferência realizada. Não foram alterados registros nesses módulos.
- [x] A usuária acionou a opção de geração de backup na interface em 05/12/2026.
- [x] Confirmar geração e localização do arquivo SQL em 05/12/2026: `medsinc-auditoria/backups/medsinc-backup-20261205-183408.sql` (43.346 bytes, conforme listagem do PowerShell enviada pela usuária). O arquivo está fora da pasta da versão estável e a pasta `/backups/` é ignorada pelo Git.
- [ ] Verificar conteúdo e restauração controlada do backup em banco de teste isolado. A existência do arquivo não comprova integridade lógica nem restauração.
- [ ] Conferir evidência de preservação dos registros existentes sem executar alterações destrutivas no banco local.
- [ ] Preparar evidências finais de testes locais e versionamento.
- [ ] Preparar ZIP final sem dumps, backups, senhas ou dados pessoais.

## Bugtracking
- [x] Issue #1: falha de compilação no serviço de backup corrigida e encerrada após CI verde.
- [x] Issue #2: trecho Java inválido no serviço de consultas corrigido e encerrado após CI verde.
- [x] Documentar a execução automatizada e as duas correções no relatório de evidências da CI.
- [x] Conferir o bugtracking: Issues #1 e #2 encerradas; nenhuma issue aberta na consulta de 05/12/2026.
- [ ] Registrar outros defeitos somente se forem reproduzidos durante a validação consolidada.

## Segurança e entrega
- [x] Dumps de banco e arquivos de backup excluídos da estratégia de versionamento/entrega.
- [x] Senhas não retornadas na listagem de usuários; novas senhas armazenadas com BCrypt.
- [x] Backup gravado em diretório do servidor configurável por `MEDSINC_BACKUP_DIR`.
- [x] Conferir `.gitignore`: diretório `/backups/`, arquivos de ambiente e saídas de build estão excluídos.
- [ ] Revisar evidências locais para garantir que não contenham dados pessoais, CPFs ou credenciais.

## Regra de evidência
Não marcar validação local, smoke tests ou restauração como concluídos apenas porque existem arquivos, endpoints ou CI verde. Cada item exige execução real ou evidência verificável.
