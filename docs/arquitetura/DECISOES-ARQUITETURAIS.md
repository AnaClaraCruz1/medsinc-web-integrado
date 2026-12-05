# Arquitetura — MEDSiNC Web Integrado

## Decisão arquitetural
Aplicação Spring Boot com API REST e interface estática servida pelo próprio Spring Boot. O navegador consome endpoints JSON por `fetch()`, mantendo a interface da Etapa 8 no mesmo servidor.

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

## Regras de integração
1. Reaproveitar componentes validados da Etapa 6 e preservar os 17 métodos de teste da Etapa 7.
2. Manter a interface da Etapa 8 e consumir os dados pela API; os módulos integrados não dependem de localStorage para persistência.
3. Usar DTOs e projeções; não expor credenciais ou hashes.
4. Consultas e histórico trafegam com IDs relacionais, mesmo quando a interface exibe nomes.
5. Identidade autenticada determina os campos de auditoria; nunca fixar IDs de usuário no navegador.
6. Migrações são manuais e devem ser aplicadas uma única vez conforme instruções.

## Pacientes
A migração incremental adicionou CPF, nascimento, telefone, e-mail e convênio, mantendo colunas antigas e registros existentes. CPF é normalizado e único; a validação matemática dos dígitos não é aplicada, conforme decisão funcional. A idade é calculada no servidor a partir da data de nascimento. Registros legados podem continuar com os novos campos nulos.

## Sessão e segurança
- Login, usuário atual e logout são implementados em `/api/auth`.
- Senhas legadas são comparadas em tempo constante e migradas para BCrypt após autenticação válida.
- Novas senhas também são gravadas com BCrypt.
- Cookie de sessão HttpOnly e SameSite=Lax.
- `GET /api/auth/csrf` cria/retorna token da sessão; o filtro exige `X-CSRF-TOKEN` em todos os métodos de escrita (POST, PUT, PATCH e DELETE), inclusive login; GET, HEAD e OPTIONS são isentos.
- Autorização por perfil: estoque (administrador/farmacêutico), histórico (administrador/médico), usuários e backups (administrador), relatórios (administrador/técnico).
- As rotas de pacientes e consultas exigem sessão autenticada.

## Consultas e concorrência
- O serviço valida datas, status e perfil médico.
- Para agendamentos não cancelados, a transação bloqueia a linha do paciente e a linha do médico com `SELECT ... FOR UPDATE`, em ordem consistente, antes de verificar conflito e inserir.
- A verificação de conflito usa leitura atual com bloqueio (`SELECT ... FOR UPDATE`), para enxergar agendamentos confirmados enquanto a transação aguardava.
- Operações concorrentes que compartilhem paciente ou médico são serializadas pela aplicação. O teste de integração usa duas transações concorrentes no MySQL e confirma que apenas uma reserva para o mesmo paciente/horário é aceita.
- O conflito definido pelo domínio é no mesmo dia e horário exatos. Como não há duração de consulta no modelo, não se calcula sobreposição de intervalos.
- Consultas canceladas não bloqueiam um novo agendamento.
- Escritas manuais diretamente no banco, fora do serviço, não passam por esses bloqueios da aplicação.

## Persistência por módulo
- Pacientes: `PacienteJdbcRepository`.
- Consultas: `ConsultaJdbcRepository`, com relacionamento para pacientes e usuários médicos.
- Estoque, histórico, usuários, relatórios e backups: `GestaoJdbcRepository`.
- Backup: `BackupBancoService` gera arquivo SQL de dados no servidor, sem comando destrutivo de exclusão; registros existentes são atualizados com `INSERT ... ON DUPLICATE KEY UPDATE`, sem excluir e reinserir as linhas. O esquema precisa existir no banco de destino.
- A geração do arquivo é coberta por teste de integração em diretório temporário. A restauração não é declarada como testada.

## Cuidados com dados
- Credenciais somente por variáveis de ambiente.
- Dumps e arquivos de backup contêm dados e hashes de senha; não versionar nem anexar à entrega acadêmica.
- Usar dados fictícios em testes e capturas.
- Não utilizar o sistema como serviço clínico real ou ambiente de produção sem revisão de segurança, privacidade e conformidade.

## Critério de conclusão
A CI utiliza MySQL descartável, cria o esquema com o script do projeto, aplica a migração incremental, carrega dados fictícios e executa testes unitários e de integração. A validação de concorrência, persistência JDBC e geração de backup é registrada separadamente das verificações manuais da interface.
