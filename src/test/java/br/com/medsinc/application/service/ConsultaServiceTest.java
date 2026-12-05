package br.com.medsinc.application.service;

import br.com.medsinc.api.dto.ConsultaCadastroRequest;
import br.com.medsinc.api.dto.ConsultaResponse;
import br.com.medsinc.infrastructure.repository.ConsultaJdbcRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConsultaServiceTest {

    @Mock
    private ConsultaJdbcRepository repository;

    private ConsultaService service;

    @BeforeEach
    void setUp() {
        service = new ConsultaService(repository);
        lenient().when(repository.usuarioEhMedico(anyInt())).thenReturn(true);
        lenient().when(repository.existeConflitoHorario(anyInt(), anyInt(), any(), any())).thenReturn(false);
    }

    private ConsultaCadastroRequest request(LocalDateTime dataHora, String status) {
        return new ConsultaCadastroRequest(2, 3, dataHora.toLocalDate(), dataHora.toLocalTime(), status);
    }

    @Test
    void deveListarConsultasDoRepositorio() {
        ConsultaResponse consulta = new ConsultaResponse(
                1, 2, "Paciente Teste", 3, "Medico Teste",
                LocalDate.now().plusDays(1), java.time.LocalTime.of(9, 30), "agendada");
        when(repository.listar("Paciente")).thenReturn(List.of(consulta));
        assertEquals(List.of(consulta), service.listar("Paciente"));
    }

    @Test
    void deveListarMedicosDisponiveis() {
        var medico = new ConsultaJdbcRepository.Profissional(3, "Medico Teste");
        when(repository.listarMedicos()).thenReturn(List.of(medico));
        assertEquals(List.of(medico), service.listarMedicos());
    }

    @Test
    void deveCadastrarConsultaComStatusPadraoAgendada() {
        var request = request(LocalDateTime.now().plusDays(1), null);
        service.cadastrar(request);
        ArgumentCaptor<String> status = ArgumentCaptor.forClass(String.class);
        verify(repository).inserir(eq(2), eq(3), any(), any(), status.capture());
        assertEquals("agendada", status.getValue());
    }

    @Test
    void deveNormalizarStatusInformado() {
        service.cadastrar(request(LocalDateTime.now().minusDays(1), "REALIZADA"));
        verify(repository).inserir(eq(2), eq(3), any(), any(), eq("realizada"));
    }

    @Test
    void deveAceitarConsultaCanceladaComDataPassada() {
        service.cadastrar(request(LocalDateTime.now().minusDays(2), "cancelada"));
        verify(repository).inserir(eq(2), eq(3), any(), any(), eq("cancelada"));
    }

    @Test
    void deveRejeitarConsultaAgendadaNoPassado() {
        var request = request(LocalDateTime.now().minusMinutes(2), "agendada");
        assertThrows(IllegalArgumentException.class, () -> service.cadastrar(request));
        verifyNoInteractions(repository);
    }

    @Test
    void deveRejeitarConsultaRealizadaNoFuturo() {
        var request = request(LocalDateTime.now().plusDays(1), "realizada");
        assertThrows(IllegalArgumentException.class, () -> service.cadastrar(request));
        verifyNoInteractions(repository);
    }

    @Test
    void deveRejeitarStatusInvalido() {
        var request = request(LocalDateTime.now().plusDays(1), "pendente");
        assertThrows(IllegalArgumentException.class, () -> service.cadastrar(request));
        verifyNoInteractions(repository);
    }

    @Test
    void deveRejeitarUsuarioQueNaoSejaMedico() {
        when(repository.usuarioEhMedico(99)).thenReturn(false);
        var request = new ConsultaCadastroRequest(
                2, 99, LocalDate.now().plusDays(1), java.time.LocalTime.of(9, 30), "agendada");
        assertThrows(IllegalArgumentException.class, () -> service.cadastrar(request));
        verify(repository, never()).inserir(anyInt(), anyInt(), any(), any(), anyString());
    }

    @Test
    void deveRejeitarConflitoDeHorario() {
        when(repository.existeConflitoHorario(eq(2), eq(3), any(), any())).thenReturn(true);
        var request = new ConsultaCadastroRequest(
                2, 3, LocalDate.now().plusDays(1), java.time.LocalTime.of(9, 30), "agendada");
        assertThrows(IllegalArgumentException.class, () -> service.cadastrar(request));
        verify(repository, never()).inserir(anyInt(), anyInt(), any(), any(), anyString());
    }

    @Test
    void devePermitirConsultaCanceladaMesmoComConflitoDeHorario() {
        var request = new ConsultaCadastroRequest(
                2, 3, LocalDate.now().minusDays(1), java.time.LocalTime.of(9, 30), "cancelada");
        assertDoesNotThrow(() -> service.cadastrar(request));
        verify(repository).inserir(eq(2), eq(3), any(), any(), eq("cancelada"));
    }

    @Test
    void deveRejeitarDataAnteriorAoLimiteDoSistema() {
        var request = new ConsultaCadastroRequest(
                2, 3, LocalDate.of(1899, 12, 31), java.time.LocalTime.of(9, 30), "cancelada");
        assertThrows(IllegalArgumentException.class, () -> service.cadastrar(request));
        verifyNoInteractions(repository);
    }

    @Test
    void deveRejeitarDadosObrigatoriosAusentes() {
        assertThrows(IllegalArgumentException.class,
                () -> service.cadastrar(new ConsultaCadastroRequest(2, 3, null, null, "agendada")));
        verifyNoInteractions(repository);
    }

    @Test
    void administradorPodeMarcarConsultaAgendadaComoRealizadaQuandoDataJaPassou() {
        when(repository.buscarStatus(12)).thenReturn(
                new ConsultaJdbcRepository.ConsultaStatus(
                        LocalDate.now().minusDays(1), java.time.LocalTime.of(9, 0), "agendada"));
        when(repository.atualizarStatusSeAgendada(12, "realizada")).thenReturn(1);

        assertDoesNotThrow(() -> service.alterarStatus(12, "REALIZADA"));
        verify(repository).atualizarStatusSeAgendada(12, "realizada");
    }

    @Test
    void administradorPodeCancelarConsultaAgendada() {
        when(repository.buscarStatus(13)).thenReturn(
                new ConsultaJdbcRepository.ConsultaStatus(
                        LocalDate.now().plusDays(2), java.time.LocalTime.of(9, 0), "agendada"));
        when(repository.atualizarStatusSeAgendada(13, "cancelada")).thenReturn(1);

        assertDoesNotThrow(() -> service.alterarStatus(13, "cancelada"));
        verify(repository).atualizarStatusSeAgendada(13, "cancelada");
    }

    @Test
    void naoPodeMarcarConsultaFuturaComoRealizada() {
        when(repository.buscarStatus(14)).thenReturn(
                new ConsultaJdbcRepository.ConsultaStatus(
                        LocalDate.now().plusDays(1), java.time.LocalTime.of(9, 0), "agendada"));

        assertThrows(IllegalArgumentException.class,
                () -> service.alterarStatus(14, "realizada"));
        verify(repository, never()).atualizarStatusSeAgendada(anyInt(), anyString());
    }

    @Test
    void naoPodeAlterarConsultaJaFinalizadaOuCancelada() {
        when(repository.buscarStatus(15)).thenReturn(
                new ConsultaJdbcRepository.ConsultaStatus(
                        LocalDate.now().minusDays(1), java.time.LocalTime.of(9, 0), "cancelada"));

        assertThrows(IllegalArgumentException.class,
                () -> service.alterarStatus(15, "realizada"));
        verify(repository, never()).atualizarStatusSeAgendada(anyInt(), anyString());
    }

    @Test
    void rejeitaConsultaInexistenteEStatusInvalido() {
        when(repository.buscarStatus(999)).thenReturn(null);
        assertThrows(IllegalArgumentException.class,
                () -> service.alterarStatus(999, "cancelada"));
        assertThrows(IllegalArgumentException.class,
                () -> service.alterarStatus(16, "agendada"));
        verify(repository, never()).atualizarStatusSeAgendada(anyInt(), anyString());
    }

    @Test
    void rejeitaConcorrenciaQuandoConsultaDeixaDeEstarAgendada() {
        when(repository.buscarStatus(17)).thenReturn(
                new ConsultaJdbcRepository.ConsultaStatus(
                        LocalDate.now().minusDays(1), java.time.LocalTime.of(9, 0), "agendada"));
        when(repository.atualizarStatusSeAgendada(17, "cancelada")).thenReturn(0);

        assertThrows(IllegalArgumentException.class,
                () -> service.alterarStatus(17, "cancelada"));
    }
}
