# Contrato de integração — Pacientes

## Compatibilidade com a Etapa 6

A tabela `pacientes` original mantém `paciente_id`, `nome`, `idade`,
`endereco`, `contato`, `usuario_cadastro_id` e as colunas de auditoria.
A migração `V1__ampliar_dados_paciente.sql` acrescenta CPF, data de nascimento,
telefone, e-mail e convênio. Nenhuma coluna antiga é removida ou renomeada.

Registros antigos continuam consultáveis. Como não há data de nascimento,
CPF ou convênio confiáveis no legado, os campos novos permanecem nulos nesses
registros. A idade legada não é convertida em uma data de nascimento presumida.

## Regras para o novo cadastro

- Nome: obrigatório, até 55 caracteres no formulário.
- CPF: obrigatório no novo cadastro; normalizado para dígitos e armazenado
  somente com dígitos (11 caracteres). A máscara é apenas de apresentação no navegador. Não é aplicada validação matemática dos dígitos.
  A duplicidade é bloqueada no serviço e por índice UNIQUE no banco.
- Nascimento: obrigatório, data válida e não futura. A idade é calculada
  na camada de serviço no momento da gravação para manter compatibilidade
  com a coluna legada `idade`.
- Telefone e endereço: obrigatórios conforme formulário.
- E-mail: opcional; o formato é validado quando informado.
- Convênio: obrigatório conforme formulário.
- `usuario_cadastro_id`: obtido da identidade autenticada no servidor.
  O identificador não é aceito como dado confiável enviado pelo navegador.

## API implementada

- `POST /api/auth/login`, `GET /api/auth/me` e `POST /api/auth/logout` — autenticação e sessão.
- `GET /api/pacientes` — lista registros e aceita `?busca=` para filtrar por nome ou CPF. Exige sessão.
- `GET /api/pacientes/{id}` — consulta um registro. Exige sessão.
- `POST /api/pacientes` — cria um registro. Exige sessão e utiliza o ID do usuário autenticado.

## Política de preservação dos pacientes

A API e a interface disponibilizam cadastro, listagem, pesquisa e consulta de pacientes. Não são disponibilizadas operações de atualização ou exclusão de cadastro nesta versão.

A ausência de exclusão é uma decisão funcional intencional: o cadastro é mantido como referência para consultas e histórico médico, contribuindo para a continuidade das informações e a rastreabilidade dos atendimentos. Uma exclusão direta poderia afetar registros relacionados e eliminar contexto necessário para compreender o histórico do paciente.

Situações excepcionais que exijam alteração ou eliminação de dados devem seguir procedimento administrativo próprio, com avaliação das relações existentes e das obrigações aplicáveis de proteção e conservação de dados. Essa decisão não equivale a afirmar que dados pessoais devam ser conservados indefinidamente.

## Relacionamentos e integridade

O esquema original possui relacionamentos entre pacientes, consultas e históricos médicos, incluindo regras de exclusão em cascata. Por isso, operações diretas no banco que removam pacientes podem afetar registros relacionados. A interface não oferece essa operação como ação cotidiana do sistema.

## Execução da migração

Fazer backup antes de alterar uma base existente. Executar o arquivo SQL uma única vez em um banco já criado com o esquema da Etapa 6. Não executar novamente se as colunas ou o índice já existirem. Em bases com dados preenchidos por evoluções anteriores, conferir duplicidades de CPF antes da aplicação.
