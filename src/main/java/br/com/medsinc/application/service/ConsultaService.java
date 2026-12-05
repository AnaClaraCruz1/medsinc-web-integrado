package br.com.medsinc.application.service;

import br.com.medsinc.api.dto.ConsultaCadastroRequest;
import br.com.medsinc.api.dto.ConsultaResponse;
import br.com.medsinc.infrastructure.repository.ConsultaJdbcRepository;
import java.sql.Date;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ConsultaService {
    private final ConsultaJdbcRepository repository;

    public ConsultaService(ConsultaJdbcRepository repository) {
        this.repository = repository;
    }

    public List<ConsultaResponse> listar(String busca) {
        return List.copyOf(repository.listar(busca));
    }

    public List<ConsultaJdbcRepository.Profissional> listarMedicos() {
        return List.copyOf(repository.listarMedicos());
    }

    @Transactional
    public void alterarStatus(int consultaId, String novoStatus) {
        if (consultaId <= 0) {
            throw new IllegalArgumentException("ID da consulta inválido.");
        }
        String status = novoStatus == null ? "" : novoStatus.trim().toLowerCase(Locale.ROOT);
        if (!List.of("realizada", "cancelada").contains(status)) {
            throw new IllegalArgumentException("O novo status deve ser Realizada ou Cancelada.");
        }

        ConsultaJdbcRepository.ConsultaStatus atual = repository.buscarStatus(consultaId);
        if (atual == null) {
            throw new IllegalArgumentException("Consulta não encontrada.");
        }
        String statusAtual = atual.status() == null || atual.status().isBlank()
                ? "agendada" : atual.status().trim().toLowerCase(Locale.ROOT);
        if (!"agendada".equals(statusAtual)) {
            throw new IllegalArgumentException("Somente consultas agendadas podem ter o status alterado.");
        }
        if ("realizada".equals(status)
                && LocalDateTime.of(atual.data(), atual.hora()).isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Não é possível marcar uma consulta futura como realizada.");
        }
        if (repository.atualizarStatusSeAgendada(consultaId, status) != 1) {
            throw new IllegalArgumentException("A consulta foi alterada por outra operação. Atualize a listagem.");
        }
    }

    @Transactional
    public void cadastrar(ConsultaCadastroRequest dados) {
        if (dados == null || dados.pacienteId() == null || dados.pacienteId() <= 0
                || dados.medicoId() == null || dados.medicoId() <= 0
                || dados.data() == null || dados.hora() == null) {
            throw new IllegalArgumentException("Informe paciente, médico, data e horário válidos.");
        }
        if (dados.data().isBefore(LocalDate.of(1900, 1, 1))) {
            throw new IllegalArgumentException("A data da consulta é inválida.");
        }
        String status = dados.status() == null || dados.status().isBlank()
                ? "agendada"
                : dados.status().trim().toLowerCase(Locale.ROOT);
        if (!List.of("agendada", "realizada", "cancelada").contains(status)) {
            throw new IllegalArgumentException("Status de consulta inválido.");
        }

        LocalDateTime dataHora = LocalDateTime.of(dados.data(), dados.hora());
        LocalDateTime agora = LocalDateTime.now();
        if ("agendada".equals(status) && !dataHora.isAfter(agora)) {
            throw new IllegalArgumentException("Consultas agendadas devem ter data e horário futuros.");
        }
        if ("realizada".equals(status) && dataHora.isAfter(agora)) {
            throw new IllegalArgumentException("Uma consulta futura não pode ser marcada como realizada.");
        }
        if (!repository.usuarioEhMedico(dados.medicoId())) {
            throw new IllegalArgumentException("O profissional selecionado não possui perfil médico.");
        }
        if (!"cancelada".equals(status)) {
            // O bloqueio das linhas do paciente e do médico serializa cadastros
            // concorrentes antes da consulta de conflito e do INSERT.
            repository.bloquearRecursosAgendamento(dados.pacienteId(), dados.medicoId());
            if (repository.existeConflitoHorario(dados.pacienteId(), dados.medicoId(),
                    Date.valueOf(dados.data()), Time.valueOf(dados.hora()))) {
                throw new IllegalArgumentException("Já existe consulta ativa para este paciente ou médico nesse horário.");
            }
        }
        repository.inserir(
                dados.pacienteId(),
                dados.medicoId(),
                Date.valueOf(dados.data()),
                Time.valueOf(dados.hora()),
                status);
    }
}
