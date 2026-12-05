package br.com.medsinc.api.controller;

import br.com.medsinc.application.service.ConsultaService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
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
class ConsultaControllerTest {
    @Mock ConsultaService service;
    @Mock HttpServletRequest request;
    @Mock HttpSession session;

    private ConsultaController controller;

    @BeforeEach
    void setUp() {
        controller = new ConsultaController(service);
        lenient().when(request.getSession(false)).thenReturn(session);
        lenient().when(session.getAttribute("usuarioId")).thenReturn(1);
    }

    @Test
    void administradorPodeAlterarStatus() {
        when(session.getAttribute("usuarioPerfil")).thenReturn("administrador");

        var response = controller.alterarStatus(
                12, new ConsultaController.AlterarStatusRequest("cancelada"), request);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(service).alterarStatus(12, "cancelada");
    }

    @Test
    void outrosPerfisNaoPodemAlterarStatus() {
        when(session.getAttribute("usuarioPerfil")).thenReturn("medico");

        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
                () -> controller.alterarStatus(
                        12, new ConsultaController.AlterarStatusRequest("cancelada"), request));

        assertEquals(HttpStatus.FORBIDDEN, erro.getStatusCode());
        verifyNoInteractions(service);
    }

    @Test
    void usuarioSemSessaoNaoPodeAlterarStatus() {
        when(request.getSession(false)).thenReturn(null);

        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
                () -> controller.alterarStatus(
                        12, new ConsultaController.AlterarStatusRequest("cancelada"), request));

        assertEquals(HttpStatus.UNAUTHORIZED, erro.getStatusCode());
        verifyNoInteractions(service);
    }
}
