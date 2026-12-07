# Arquitetura — MEDSiNC Web Integrado

## Visão geral

A aplicação utiliza Spring Boot com API REST e interface estática servida pelo próprio Spring Boot. O navegador consome endpoints JSON por meio de `fetch()`, mantendo a interface da Etapa 8 no mesmo servidor.

## Camadas

| Camada | Responsabilidade |
|---|---|
| `api/controller` | Endpoints REST, códigos HTTP e validação de entrada |
| `api/dto` | Contratos de requisição e resposta |
| `application/service` | Regras de negócio e casos de uso |
| `infrastructure/repository` | Persistência JDBC |
| `infrastructure/security` | Filtro de proteção CSRF |
| `domain/model` | Modelos de domínio |
| `resources/static` | HTML, CSS e JavaScript |
| `resources/db` | Migrações SQL manuais |

## Integração entre as etapas

1. Componentes e regras de negócio da Etapa 6 foram reaproveitados e integrados.
2. Os 17 métodos de teste da Etapa 7 foram preservados na evolução do projeto.
3. A interface da Etapa 8 foi integrada e passou a consumir os dados pela API; os módulos integrados não dependem de localStorage para persistência.
4. DTOs e projeções são utilizados para evitar a exposição direta de credenciais ou hashes.
5. Consultas e histórico utilizam IDs relacionais, mesmo quando a interface apresenta nomes.
6. Os campos de auditoria são definidos a partir da identidade autenticada no servidor.
7. As migrações são manuais e devem ser aplicadas uma única vez, conforme as instruções do banco.

## Pacientes e preservação cadastral

A migração incremental acrescenta CPF, nascimento, telefone, e-mail e convênio, mantendo as colunas anteriores e os registros legados. O CPF é normalizado e único; não é aplicada validação matemática dos dígitos, conforme decisão funcional. A idade é calculada no servidor a partir da data de nascimento. Registros legados podem manter os campos novos sem preenchimento.

O cadastro de pacientes é preservado como referência para consultas e histórico médico. A interface disponibiliza cadastro, listagem, pesquisa e consulta, sem operações de exclusão ou atualização de cadastro nesta versão. A ausência de exclusão é intencional e busca manter a continuidade e a rastreabilidade das informações relacionadas ao paciente.

## Consultas e histórico

Os registros de consultas são preservados. O acompanhamento do atendimento ocorre por meio de status, incluindo agendada, finalizada e cancelada, sem remover o registro original. Essa política mantém o histórico das marcações e alterações de situação.

## Sessão e segurança

- Login, usuário atual e logout são implementados em `/api/auth`.
- Senhas legadas são comparadas em tempo constante e migradas para BCrypt após autenticação válida.
- Novas senhas são gravadas com BCrypt.
- O cookie de sessão utiliza HttpOnly e SameSite=Lax.
- `GET /api/auth/csrf` cria ou retorna token da sessão; o filtro exige `X-CSRF-TOKEN` nos métodos de escrita (POST, PUT, PATCH e DELETE), inclusive login. GET, HEAD e OPTIONS são isentos.
- Autorização por perfil: estoque (administrador/farmacêutico), histórico (administrador/médico), usuários e backups (administrador), relatórios (administrador/técnico).
- As rotas de pacientes e consultas exigem sessão autenticada.

## Consultas e concorrência

- O serviço valida datas, status e perfil médico.
- Para agendamentos não cancelados, a transação bloqueia a linha do paciente e a linha do médico com `SELECT ... FOR UPDATE`, em ordem consistente, antes de verificar conflito e inserir.
- A verificação de conflito utiliza leitura atual com bloqueio (`SELECT ... FOR UPDATE`), permitindo identificar agendamentos confirmados enquanto a transação aguardava.
- Operações concorrentes que compartilham paciente ou médico são serializadas pela aplicação. O teste de integração utiliza duas transações concorrentes no MySQL e confirma que apenas uma reserva para o mesmo paciente e horário é aceita.
- O conflito definido pelo domínio ocorre no mesmo dia e horário exatos. Como o modelo não define duração de consulta, não é calculada sobreposição de intervalos.
- Consultas canceladas não bloqueiam um novo agendamento.
- Escritas manuais diretamente no banco, fora do serviço, não passam pelos bloqueios da aplicação.

## Persistência por módulo

- Pacientes: `PacienteJdbcRepository`.
- Consultas: `ConsultaJdbcRepository`, com relacionamento para pacientes e usuários médicos.
- Estoque, histórico, usuários, relatórios e backups: `GestaoJdbcRepository`.
- Backup: `BackupBancoService` gera arquivo SQL de dados no servidor, sem comando destrutivo de exclusão. Registros existentes são atualizados com `INSERT ... ON DUPLICATE KEY UPDATE`, sem excluir e reinserir as linhas. O esquema precisa existir no banco de destino.
- A integração contínua testa a geração e a restauração do arquivo em um schema temporário separado. O teste cria a estrutura original, aplica a migração V1, importa os dados do backup, confere registros e remove o schema temporário ao final.

## Cuidados com os dados

- Credenciais são fornecidas por variáveis de ambiente.
- Dumps e arquivos de backup contêm dados e hashes de senha; devem ser armazenados com proteção e não versionados.
- Testes e capturas utilizam dados fictícios.
- A utilização em ambiente clínico real ou de produção exige avaliação própria de segurança, privacidade e conformidade.

## Validação

A integração contínua utiliza MySQL temporário, cria o esquema com o script do projeto, aplica a migração incremental, carrega dados fictícios e executa testes unitários e de integração. A suíte também restaura o backup em um schema temporário independente e confere os registros recuperados. A validação de concorrência, persistência JDBC, geração e restauração de backup é registrada separadamente das verificações manuais da interface.
