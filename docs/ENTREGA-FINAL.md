# Entrega final — MEDSiNC

## Projeto
- Repositório: https://github.com/AnaClaraCruz1/medsinc-web-integrado
- Branch de entrega: `main`.
- Integração principal e validação MySQL incorporadas por meio dos PRs nº 3 e nº 4.

## Validação

- A autora confirmou em 05/12/2026 que a aplicação foi iniciada localmente, conectou ao MySQL e está funcionando normalmente, com validações dos fluxos.
- Suíte local no Windows com Java 24.0.2: 54 testes unitários, zero falhas, zero erros e zero ignorados; resultado `BUILD SUCCESS`.
- CI integrada: 54 testes unitários + 9 testes de integração MySQL = 63 testes, todos aprovados.
- CI pós-merge na branch `main`: [execução #86](https://github.com/AnaClaraCruz1/medsinc-web-integrado/actions/runs/47577794948), concluída com sucesso.
- Os testes de integração cobrem conexão e esquema MySQL, cadastro e listagem de consultas, conflitos por paciente e médico, cancelamento, alteração de status, perfil médico, geração de backup e concorrência de agendamentos.
- Testes manuais confirmados pela autora: consultas, estoque, histórico médico, usuários e relatórios.
- O bugtracking foi registrado nas [Issues #1](https://github.com/AnaClaraCruz1/medsinc-web-integrado/issues/1) e [#2](https://github.com/AnaClaraCruz1/medsinc-web-integrado/issues/2), ambas corrigidas e encerradas.

## Banco de dados

O projeto contém o script de estrutura da Etapa 6 e a migração incremental da Etapa 9. A migração acrescenta os campos complementares de pacientes e o índice único de CPF, preservando os registros legados.

A conexão local com MySQL foi executada e validada pela autora. A CI também cria um MySQL temporário, prepara o esquema e executa os testes de integração.

## Backup

A geração do arquivo SQL foi testada localmente e na CI. O arquivo de backup local permanece fora do GitHub e do pacote de entrega. A restauração de um dump em outro banco não foi executada; isso não impede a validação da conexão, do funcionamento do sistema ou da geração do backup.

## Segurança e cuidados

- Senhas são armazenadas com BCrypt.
- A sessão utiliza cookie HttpOnly e SameSite=Lax.
- Há proteção CSRF nos métodos de escrita e permissões por perfil.
- Não incluir arquivos `.env`, senhas, pastas `target` ou dumps SQL com dados locais no pacote acadêmico.

## Pacote de entrega

- Repositório: https://github.com/AnaClaraCruz1/medsinc-web-integrado
- [Baixar ZIP da branch principal](https://github.com/AnaClaraCruz1/medsinc-web-integrado/archive/refs/heads/main.zip)

