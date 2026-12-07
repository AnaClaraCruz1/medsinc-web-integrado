# Entrega final — MEDSiNC

## Apresentação

O MEDSiNC é uma aplicação web desenvolvida em Java com Spring Boot, API REST, JDBC e MySQL. A entrega integra a estrutura e as regras de negócio trabalhadas nas Etapas 6 e 7 à interface desenvolvida na Etapa 8, reunindo os módulos em uma aplicação conectada ao banco de dados.

- Repositório: https://github.com/AnaClaraCruz1/medsinc-web-integrado
- Branch de entrega: `main`.
- Integração registrada nos pull requests nº 3 e nº 4.

## Validação da aplicação

A aplicação foi iniciada localmente no Windows e conectada ao MySQL. Os fluxos foram verificados pela interface web e os registros foram conferidos diretamente no banco de dados.

A validação automatizada apresentou os seguintes resultados:

- **54 testes unitários:** aprovados, sem falhas, erros ou testes ignorados na execução local.
- **10 testes de integração com MySQL:** aprovados.
- **64 testes no total** na execução integrada.
- CI na branch `main`: [execução #108 — testes e restauração do backup](https://github.com/AnaClaraCruz1/medsinc-web-integrado/actions/runs/47918284492).

Os testes de integração abrangem conexão e estrutura do MySQL, operações com consultas, conflitos de agendamento por paciente e médico, cancelamento, alteração de status, validação do perfil médico, geração e restauração de backup em schema temporário e concorrência de agendamentos.

Na validação manual local também foram conferidos os módulos de pacientes, consultas, estoque, histórico médico, usuários e relatórios, além de autenticação, permissões e persistência dos dados. Os registros criados durante os testes foram consultados no MySQL para confirmar a gravação e, quando aplicável, a exclusão realizada pela interface.

## Banco de dados

O repositório disponibiliza o script de criação da estrutura original, utilizado como base para o banco `medsinc`, e a migração incremental da Etapa 9.

A migração `V1__ampliar_dados_paciente.sql` acrescenta os campos complementares de pacientes — CPF, data de nascimento, telefone, e-mail e convênio — e o índice único de CPF, preservando as colunas anteriores e os registros legados.

A conexão local com MySQL foi realizada e validada. A integração contínua também prepara uma instância temporária do MySQL, cria o esquema, aplica a migração e executa os testes de integração.

## Critérios de preservação dos registros

O sistema mantém os cadastros de pacientes e o histórico de consultas como registros permanentes da operação. Por decisão de projeto, a interface não oferece exclusão de pacientes nem de consultas.

Essa escolha favorece a continuidade do histórico e a rastreabilidade dos atendimentos. As consultas são acompanhadas por seus status, como agendada, finalizada ou cancelada, em vez de serem removidas do sistema. Situações administrativas excepcionais devem seguir procedimento próprio e considerar os relacionamentos e as obrigações aplicáveis à proteção e à conservação dos dados.

No estoque, a exclusão de itens é disponibilizada para a gestão de registros, conforme as regras implementadas no módulo.

## Backup

A geração do arquivo SQL de backup foi executada localmente e é coberta por teste de integração. A restauração também foi testada no GitHub Actions: o teste cria um schema temporário separado, aplica a estrutura original e a migração V1, importa o backup e confere os registros restaurados. O schema temporário é removido ao final. O arquivo gerado contém dados do banco e deve ser armazenado em local protegido, fora do repositório e do pacote acadêmico.

## Segurança e configuração

- As credenciais de conexão são fornecidas por variáveis de ambiente.
- As senhas dos usuários são protegidas com BCrypt.
- A sessão utiliza cookie HttpOnly e SameSite=Lax.
- Há proteção CSRF nas operações de escrita e controle de acesso conforme o perfil autenticado.
- Arquivos `.env`, senhas e dumps com dados locais não devem ser incluídos no repositório ou no pacote acadêmico.

## Bugtracking e versionamento

As ocorrências registradas durante o desenvolvimento foram acompanhadas no GitHub:

- [Issue #1 — geração de backup](https://github.com/AnaClaraCruz1/medsinc-web-integrado/issues/1): correção concluída e issue encerrada.
- [Issue #2 — serviço de consultas](https://github.com/AnaClaraCruz1/medsinc-web-integrado/issues/2): correção concluída e issue encerrada.

A integração e a evolução do projeto estão registradas no histórico de commits e nos pull requests incorporados à branch principal.

## Pacote de entrega

O código-fonte e a documentação estão disponíveis no repositório. O pacote compactado da branch principal pode ser obtido pelo link:

[Baixar ZIP da branch main](https://github.com/AnaClaraCruz1/medsinc-web-integrado/archive/refs/heads/main.zip)
