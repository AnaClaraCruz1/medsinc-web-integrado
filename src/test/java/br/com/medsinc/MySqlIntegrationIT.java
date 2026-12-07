package br.com.medsinc;

import br.com.medsinc.api.dto.ConsultaCadastroRequest;
import br.com.medsinc.application.service.BackupBancoService;
import br.com.medsinc.application.service.ConsultaService;
import br.com.medsinc.infrastructure.repository.ConsultaJdbcRepository;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class MySqlIntegrationIT {

    @Autowired private JdbcTemplate jdbc;
    @Autowired private ConsultaService consultaService;
    @Autowired private ConsultaJdbcRepository consultaRepository;

    @Test
    void conectaAoMySqlComEsquemaEvoluidoEFixturesFicticias() {
        Integer pacientes = jdbc.queryForObject("SELECT COUNT(*) FROM pacientes", Integer.class);
        Integer medicos = jdbc.queryForObject(
                "SELECT COUNT(*) FROM usuarios WHERE perfil = 'medico'", Integer.class);
        Integer cpfColumn = jdbc.queryForObject("""
                SELECT COUNT(*) FROM information_schema.columns
                 WHERE table_schema = DATABASE()
                   AND table_name = 'pacientes' AND column_name = 'cpf'
                """, Integer.class);

        assertTrue(pacientes >= 2);
        assertEquals(2, medicos);
        assertEquals(1, cpfColumn);
    }

    @Test
    void gravaEListaConsultaNoMySql() {
        LocalDate data = LocalDate.now().plusDays(20);
        consultaService.cadastrar(new ConsultaCadastroRequest(
                1, 2, data, LocalTime.of(10, 15), "agendada"));

        var encontradas = consultaService.listar("Paciente Ficticio A");
        assertTrue(encontradas.stream().anyMatch(c ->
                c.data().equals(data) && c.hora().equals(LocalTime.of(10, 15))
                        && "agendada".equals(c.status())));
    }

    @Test
    void bloqueiaMesmoPacienteNoMesmoHorarioEPermiteOutroMedico() {
        LocalDate data = LocalDate.now().plusDays(21);
        consultaRepository.inserir(1, 2, java.sql.Date.valueOf(data),
                java.sql.Time.valueOf("11:00:00"), "agendada");

        assertThrows(IllegalArgumentException.class, () ->
                consultaService.cadastrar(new ConsultaCadastroRequest(
                        1, 3, data, LocalTime.of(11, 0), "agendada")));
    }

    @Test
    void bloqueiaMesmoMedicoNoMesmoHorarioMesmoComOutroPaciente() {
        LocalDate data = LocalDate.now().plusDays(22);
        consultaRepository.inserir(1, 2, java.sql.Date.valueOf(data),
                java.sql.Time.valueOf("12:00:00"), "agendada");

        assertThrows(IllegalArgumentException.class, () ->
                consultaService.cadastrar(new ConsultaCadastroRequest(
                        2, 2, data, LocalTime.of(12, 0), "agendada")));
    }

    @Test
    void consultaCanceladaNaoBloqueiaNovoAgendamento() {
        LocalDate data = LocalDate.now().plusDays(23);
        consultaRepository.inserir(1, 2, java.sql.Date.valueOf(data),
                java.sql.Time.valueOf("13:00:00"), "cancelada");

        assertDoesNotThrow(() -> consultaService.cadastrar(new ConsultaCadastroRequest(
                1, 2, data, LocalTime.of(13, 0), "agendada")));
    }

    @Test
    void atualizaStatusApenasUmaVezEConfirmaNoBanco() {
        LocalDate data = LocalDate.now().minusDays(2);
        consultaRepository.inserir(1, 2, java.sql.Date.valueOf(data),
                java.sql.Time.valueOf("09:00:00"), "agendada");
        Integer id = jdbc.queryForObject("SELECT MAX(consulta_id) FROM consultas", Integer.class);

        consultaService.alterarStatus(id, "realizada");
        String status = jdbc.queryForObject(
                "SELECT status FROM consultas WHERE consulta_id = ?", String.class, id);
        assertEquals("realizada", status);
        assertThrows(IllegalArgumentException.class,
                () -> consultaService.alterarStatus(id, "cancelada"));
    }

    @Test
    void rejeitaUsuarioSemPerfilMedicoNoBanco() {
        assertThrows(IllegalArgumentException.class, () ->
                consultaService.cadastrar(new ConsultaCadastroRequest(
                        1, 1, LocalDate.now().plusDays(24), LocalTime.of(14, 0), "agendada")));
    }

    @Test
    void geraArquivoDeBackupEmDiretorioTemporario(@TempDir Path diretorio) throws Exception {
        Path arquivo = new BackupBancoService(jdbc, diretorio.toString()).gerarBackup();

        assertTrue(Files.isRegularFile(arquivo));
        assertTrue(Files.size(arquivo) > 0);
        String sql = Files.readString(arquivo);
        assertTrue(sql.contains("INSERT INTO `pacientes`"));
        assertTrue(sql.contains("Paciente Ficticio A"));
    }


    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void restauraBackupEmSchemaTemporarioSemAlterarBancoOriginal(@TempDir Path diretorio) throws Exception {
        String url = System.getenv("MEDSINC_DB_URL");
        String usuario = System.getenv("MEDSINC_DB_USER");
        String senha = System.getenv("MEDSINC_DB_PASSWORD");
        assertNotNull(url, "MEDSINC_DB_URL deve estar configurada para o teste de restauração.");
        assertNotNull(usuario, "MEDSINC_DB_USER deve estar configurada para o teste de restauração.");
        assertNotNull(senha, "MEDSINC_DB_PASSWORD deve estar configurada para o teste de restauração.");

        String schemaDestino = "medsinc_restore_" +
                java.util.UUID.randomUUID().toString().replace("-", "");
        String urlDestino = url.replaceFirst("/[^/?]+(?=\\?|$)", "/" + schemaDestino);
        assertNotEquals(url, urlDestino, "A restauração deve usar um schema separado.");

        Path arquivo = new BackupBancoService(jdbc, diretorio.toString()).gerarBackup();
        Integer pacientesOrigem = jdbc.queryForObject("SELECT COUNT(*) FROM pacientes", Integer.class);
        Integer usuariosOrigem = jdbc.queryForObject("SELECT COUNT(*) FROM usuarios", Integer.class);

        try (var conexaoAdmin = java.sql.DriverManager.getConnection(url, usuario, senha)) {
            try (var comando = conexaoAdmin.createStatement()) {
                comando.execute("CREATE DATABASE `" + schemaDestino + "`");
            }
            try (var conexaoDestino = java.sql.DriverManager.getConnection(urlDestino, usuario, senha)) {
                String estrutura = Files.readString(
                        Path.of("docs/banco-de-dados/medsinc_schema_etapa6.sql"))
                        .replaceFirst("(?is)CREATE DATABASE medsinc.*?;\\s*USE medsinc;\\s*", "");
                org.springframework.jdbc.datasource.init.ScriptUtils.executeSqlScript(
                        conexaoDestino,
                        new org.springframework.core.io.ByteArrayResource(
                                estrutura.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
                String migracao = Files.readString(
                        Path.of("src/main/resources/db/migration/V1__ampliar_dados_paciente.sql"));
                org.springframework.jdbc.datasource.init.ScriptUtils.executeSqlScript(
                        conexaoDestino,
                        new org.springframework.core.io.ByteArrayResource(
                                migracao.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
                org.springframework.jdbc.datasource.init.ScriptUtils.executeSqlScript(
                        conexaoDestino,
                        new org.springframework.core.io.ByteArrayResource(
                                Files.readAllBytes(arquivo)));
            }

            try (var conexaoDestino = java.sql.DriverManager.getConnection(urlDestino, usuario, senha);
                 var consulta = conexaoDestino.createStatement()) {
                try (var resultado = consulta.executeQuery("SELECT COUNT(*) FROM pacientes")) {
                    assertTrue(resultado.next());
                    assertEquals(pacientesOrigem, resultado.getInt(1));
                }
                try (var resultado = consulta.executeQuery("SELECT COUNT(*) FROM usuarios")) {
                    assertTrue(resultado.next());
                    assertEquals(usuariosOrigem, resultado.getInt(1));
                }
                try (var resultado = consulta.executeQuery(
                        "SELECT COUNT(*) FROM pacientes WHERE nome = 'Paciente Ficticio A'")) {
                    assertTrue(resultado.next());
                    assertEquals(1, resultado.getInt(1));
                }
            }
        } finally {
            try (var conexaoAdmin = java.sql.DriverManager.getConnection(url, usuario, senha);
                 var comando = conexaoAdmin.createStatement()) {
                comando.execute("DROP DATABASE IF EXISTS `" + schemaDestino + "`");
            }
        }
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void doisAgendamentosConcorrentesDoMesmoPacienteNaoConseguemReservarMesmoHorario() throws Exception {
        LocalDate data = LocalDate.now().plusDays(30);
        LocalTime hora = LocalTime.of(15, 45);
        CountDownLatch largada = new CountDownLatch(1);

        var executor = Executors.newFixedThreadPool(2);
        try {
            var primeiro = executor.submit(() -> {
                largada.await();
                try {
                    consultaService.cadastrar(new ConsultaCadastroRequest(1, 2, data, hora, "agendada"));
                    return true;
                } catch (IllegalArgumentException conflito) {
                    return false;
                }
            });
            var segundo = executor.submit(() -> {
                largada.await();
                try {
                    consultaService.cadastrar(new ConsultaCadastroRequest(1, 3, data, hora, "agendada"));
                    return true;
                } catch (IllegalArgumentException conflito) {
                    return false;
                }
            });

            largada.countDown();
            boolean primeiroCriou = primeiro.get();
            boolean segundoCriou = segundo.get();
            assertNotEquals(primeiroCriou, segundoCriou,
                    "Exatamente um dos dois agendamentos concorrentes deve ser aceito.");
        } finally {
            executor.shutdownNow();
            jdbc.update("DELETE FROM consultas WHERE data_consulta = ? AND hora_consulta = ?",
                    java.sql.Date.valueOf(data), java.sql.Time.valueOf(hora));
        }
    }
}
