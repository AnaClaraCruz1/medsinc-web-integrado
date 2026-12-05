package br.com.medsinc.infrastructure.repository;

import br.com.medsinc.api.dto.ConsultaResponse;
import java.sql.Date;
import java.sql.Time;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class ConsultaJdbcRepository {

    private static final String SELECT_BASE = """
            SELECT c.consulta_id, c.paciente_id, p.nome AS paciente_nome,
                   c.medico_id, u.nome AS medico_nome,
                   c.data_consulta, c.hora_consulta, c.status
              FROM consultas c
              JOIN pacientes p ON p.paciente_id = c.paciente_id
              JOIN usuarios u ON u.usuario_id = c.medico_id
            """;

    private static final RowMapper<ConsultaResponse> MAPPER = (rs, rowNum) ->
            new ConsultaResponse(
                    rs.getInt("consulta_id"),
                    rs.getInt("paciente_id"),
                    rs.getString("paciente_nome"),
                    rs.getInt("medico_id"),
                    rs.getString("medico_nome"),
                    rs.getDate("data_consulta").toLocalDate(),
                    rs.getTime("hora_consulta").toLocalTime(),
                    rs.getString("status"));

    private final JdbcTemplate jdbcTemplate;

    public ConsultaJdbcRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<ConsultaResponse> listar(String busca) {
        String termo = busca == null ? "" : busca.trim();
        if (termo.isEmpty()) {
            return jdbcTemplate.query(SELECT_BASE + " ORDER BY c.data_consulta, c.hora_consulta", MAPPER);
        }
        String filtro = "%" + termo + "%";
        return jdbcTemplate.query(
                SELECT_BASE + " WHERE p.nome LIKE ? OR u.nome LIKE ? OR c.status LIKE ? ORDER BY c.data_consulta, c.hora_consulta",
                MAPPER, filtro, filtro, filtro);
    }

    public int inserir(int pacienteId, int medicoId, Date data, Time hora, String status) {
        return jdbcTemplate.update(
                "INSERT INTO consultas (paciente_id, medico_id, data_consulta, hora_consulta, status) VALUES (?, ?, ?, ?, ?)",
                pacienteId, medicoId, data, hora, status);
    }

    /**
     * Serializa agendamentos que compartilham paciente ou médico.
     * Deve ser chamado dentro da transação de cadastro: os bloqueios FOR UPDATE
     * permanecem ativos até a verificação de conflito e o INSERT serem concluídos.
     */
    public void bloquearRecursosAgendamento(int pacienteId, int medicoId) {
        List<Integer> pacientes = jdbcTemplate.query(
                "SELECT paciente_id FROM pacientes WHERE paciente_id = ? FOR UPDATE",
                (rs, rowNum) -> rs.getInt(1), pacienteId);
        if (pacientes.isEmpty()) {
            throw new IllegalArgumentException("Paciente não encontrado.");
        }

        List<Integer> medicos = jdbcTemplate.query(
                "SELECT usuario_id FROM usuarios WHERE usuario_id = ? AND perfil = 'medico' FOR UPDATE",
                (rs, rowNum) -> rs.getInt(1), medicoId);
        if (medicos.isEmpty()) {
            throw new IllegalArgumentException("O profissional selecionado não possui perfil médico.");
        }
    }

    public boolean existeConflitoHorario(int pacienteId, int medicoId, Date data, Time hora) {
        // SELECT ... FOR UPDATE é uma leitura atual no InnoDB: após aguardar
        // o bloqueio do paciente/médico, enxerga commits concorrentes recentes.
        List<Integer> conflitos = jdbcTemplate.query("""
                SELECT consulta_id
                  FROM consultas
                 WHERE data_consulta = ?
                   AND hora_consulta = ?
                   AND COALESCE(status, 'agendada') <> 'cancelada'
                   AND (paciente_id = ? OR medico_id = ?)
                 LIMIT 1
                 FOR UPDATE
                """, (rs, rowNum) -> rs.getInt(1), data, hora, pacienteId, medicoId);
        return !conflitos.isEmpty();
    }

    public ConsultaStatus buscarStatus(int consultaId) {
        List<ConsultaStatus> registros = jdbcTemplate.query(
                "SELECT data_consulta, hora_consulta, status FROM consultas WHERE consulta_id = ?",
                (rs, rowNum) -> new ConsultaStatus(
                        rs.getDate("data_consulta").toLocalDate(),
                        rs.getTime("hora_consulta").toLocalTime(),
                        rs.getString("status")),
                consultaId);
        return registros.isEmpty() ? null : registros.get(0);
    }

    public int atualizarStatusSeAgendada(int consultaId, String status) {
        return jdbcTemplate.update(
                "UPDATE consultas SET status = ? WHERE consulta_id = ? AND COALESCE(status, 'agendada') = 'agendada'",
                status, consultaId);
    }

    public record ConsultaStatus(java.time.LocalDate data, java.time.LocalTime hora, String status) {
    }

    public boolean usuarioEhMedico(int usuarioId) {
        Integer total = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM usuarios WHERE usuario_id = ? AND perfil = 'medico'",
                Integer.class, usuarioId);
        return total != null && total > 0;
    }

    public List<Profissional> listarMedicos() {
        return jdbcTemplate.query(
                "SELECT usuario_id, nome FROM usuarios WHERE perfil = 'medico' ORDER BY nome",
                (rs, rowNum) -> new Profissional(rs.getInt("usuario_id"), rs.getString("nome")));
    }

    public record Profissional(Integer id, String nome) {
    }
}
