package com.clinica.consultas.service;

import com.clinica.consultas.model.Consulta;
import com.clinica.consultas.model.Medico;
import com.clinica.consultas.model.Paciente;
import com.clinica.consultas.repository.ConsultaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ConsultaService {

    @Autowired
    private ConsultaRepository consultaRepository;

    @Autowired
    private PacienteService pacienteService;

    @Autowired
    private MedicoService medicoService;

    public List<Consulta> listarTodas() {
        return consultaRepository.findAll();
    }

    public Consulta buscarPorId(Long id) {
        return consultaRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Consulta não encontrada com id: " + id));
    }

    public List<Consulta> listarPorPaciente(Long pacienteId) {
        return consultaRepository.findByPacienteId(pacienteId);
    }

    public List<Consulta> listarPorMedico(Long medicoId) {
        return consultaRepository.findByMedicoId(medicoId);
    }

    public Consulta agendar(Long pacienteId, Long medicoId, LocalDateTime dataHora) {
        // Validar que a data não é no passado
        if (dataHora.isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Não é possível agendar consulta para data no passado");
        }

        Paciente paciente = pacienteService.buscarPorId(pacienteId);
        Medico medico = medicoService.buscarPorId(medicoId);

        // Verificar conflito de horário do médico
        if (consultaRepository.existsByMedicoAndDataHora(medico, dataHora)) {
            throw new RuntimeException("Médico já tem consulta agendada neste horário");
        }

        Consulta consulta = new Consulta(paciente, medico, dataHora);
        return consultaRepository.save(consulta);
    }

    public Consulta cancelar(Long id) {
        Consulta consulta = buscarPorId(id);
        if (consulta.getStatus() == Consulta.StatusConsulta.CANCELADA) {
            throw new RuntimeException("Consulta já está cancelada");
        }
        consulta.setStatus(Consulta.StatusConsulta.CANCELADA);
        return consultaRepository.save(consulta);
    }

    public Consulta concluir(Long id) {
        Consulta consulta = buscarPorId(id);
        if (consulta.getStatus() != Consulta.StatusConsulta.AGENDADA) {
            throw new RuntimeException("Apenas consultas agendadas podem ser concluídas");
        }
        consulta.setStatus(Consulta.StatusConsulta.CONCLUIDA);
        return consultaRepository.save(consulta);
    }
}