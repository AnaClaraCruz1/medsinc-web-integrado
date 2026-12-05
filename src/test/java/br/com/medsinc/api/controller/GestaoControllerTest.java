package br.com.medsinc.api.controller;

import br.com.medsinc.application.service.BackupBancoService;
import br.com.medsinc.infrastructure.repository.GestaoJdbcRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.sql.Date;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GestaoControllerTest {
    @Mock GestaoJdbcRepository repository;
    @Mock BackupBancoService backupService;
    @Mock HttpServletRequest request;
    @Mock HttpSession session;

    private GestaoController controller;

    @BeforeEach
    void setUp() {
        controller = new GestaoController(repository, backupService);
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("usuarioId")).thenReturn(7);
    }

    @Test
    void medicoAutenticadoNaoPodeRegistrarHistoricoEmNomeDeOutroMedico() {
        when(session.getAttribute("usuarioPerfil")).thenReturn("medico");
        when(repository.usuarioEhMedico(7)).thenReturn(true);
        var body = new GestaoController.HistoricoRequest(
                10, 99, LocalDate.now().minusDays(1), "Evolução clínica");

        assertEquals(201, controller.criarHistorico(body, request).getStatusCode().value());
        verify(repository).inserirHistorico(eq(10), eq(7), eq("Evolução clínica"), any(Date.class));
        verify(repository, never()).inserirHistorico(eq(10), eq(99), anyString(), any(Date.class));
    }

    @Test
    void administradorPodeSelecionarMedicoResponsavel() {
        when(session.getAttribute("usuarioPerfil")).thenReturn("administrador");
        when(repository.usuarioEhMedico(99)).thenReturn(true);
        var body = new GestaoController.HistoricoRequest(
                10, 99, LocalDate.now().minusDays(1), "Evolução clínica");

        assertEquals(HttpStatus.CREATED, controller.criarHistorico(body, request).getStatusCode());
        verify(repository).inserirHistorico(eq(10), eq(99), eq("Evolução clínica"), any(Date.class));
    }

    @Test
    void rejeitaDataFuturaNoHistorico() {
        when(session.getAttribute("usuarioPerfil")).thenReturn("administrador");
        var body = new GestaoController.HistoricoRequest(
                10, 99, LocalDate.now().plusDays(1), "Evolução clínica");

        ResponseStatusException erro = assertThrows(
                ResponseStatusException.class, () -> controller.criarHistorico(body, request));
        assertEquals(HttpStatus.BAD_REQUEST, erro.getStatusCode());
        verify(repository, never()).inserirHistorico(anyInt(), anyInt(), anyString(), any(Date.class));
    }
}
