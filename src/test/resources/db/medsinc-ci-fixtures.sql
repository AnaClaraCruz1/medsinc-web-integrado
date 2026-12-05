-- Dados inteiramente fictícios, exclusivos do MySQL descartável do GitHub Actions.
-- Não usar este arquivo no banco local nem em ambientes reais.

INSERT INTO usuarios (usuario_id, nome, email, senha, perfil) VALUES
    (1, 'Administrador CI', 'admin-ci@medsinc.invalid', 'senha-ficticia-ci', 'administrador'),
    (2, 'Medico CI A', 'medico-a@medsinc.invalid', 'senha-ficticia-ci', 'medico'),
    (3, 'Medico CI B', 'medico-b@medsinc.invalid', 'senha-ficticia-ci', 'medico');

INSERT INTO pacientes (
    paciente_id, nome, cpf, data_nascimento, idade, endereco, contato,
    telefone, email, convenio, usuario_cadastro_id
) VALUES
    (1, 'Paciente Ficticio A', '111.111.111-11', '1990-01-01', 36,
     'Endereco ficticio', '31999990001', '31999990001',
     'paciente-a@medsinc.invalid', 'Particular', 1),
    (2, 'Paciente Ficticio B', '222.222.222-22', '1985-02-02', 41,
     'Endereco ficticio', '31999990002', '31999990002',
     'paciente-b@medsinc.invalid', 'Particular', 1);

INSERT INTO estoque (item_id, nome_item, quantidade, unidade_medida, quantidade_minima, atualizado_por)
VALUES (1, 'Item de teste CI', 10, 'unidade', 2, 1);
