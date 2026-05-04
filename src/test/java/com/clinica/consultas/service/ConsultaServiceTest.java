package com.clinica.consultas.service;

import com.clinica.consultas.model.Consulta;
import com.clinica.consultas.model.Medico;
import com.clinica.consultas.model.Paciente;
import com.clinica.consultas.repository.ConsultaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDateTime;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConsultaServiceTest {

    @Mock
    private ConsultaRepository consultaRepository;

    @Mock
    private PacienteService pacienteService;

    @Mock
    private MedicoService medicoService;

    @InjectMocks
    private ConsultaService service;

    private Paciente paciente;
    private Medico medico;
    private LocalDateTime dataFutura;

    @BeforeEach
    void setUp() {
        paciente = new Paciente("João Silva", "joao@email.com", "845000001");
        paciente.setId(1L);

        medico = new Medico("Dr. António", "Cardiologia", "antonio@clinica.com");
        medico.setId(1L);

        dataFutura = LocalDateTime.now().plusDays(5);
    }

    @Test
    @DisplayName("Deve agendar consulta com sucesso")
    void deveAgendarConsultaComSucesso() {
        when(pacienteService.buscarPorId(1L)).thenReturn(paciente);
        when(medicoService.buscarPorId(1L)).thenReturn(medico);
        when(consultaRepository.existsByMedicoAndDataHora(medico, dataFutura)).thenReturn(false);
        when(consultaRepository.save(any(Consulta.class))).thenAnswer(i -> i.getArgument(0));

        Consulta resultado = service.agendar(1L, 1L, dataFutura);

        assertNotNull(resultado);
        assertEquals(Consulta.StatusConsulta.AGENDADA, resultado.getStatus());
        assertEquals(paciente, resultado.getPaciente());
        assertEquals(medico, resultado.getMedico());
    }

    @Test
    @DisplayName("Não deve agendar consulta no passado")
    void naoDeveAgendarConsultaNoPastado() {
        LocalDateTime dataPassada = LocalDateTime.now().minusDays(1);

        RuntimeException erro = assertThrows(RuntimeException.class,
            () -> service.agendar(1L, 1L, dataPassada));

        assertEquals("Não é possível agendar consulta para data no passado", erro.getMessage());
        verify(consultaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Não deve agendar consulta em horário já ocupado")
    void naoDeveAgendarEmHorarioOcupado() {
        when(pacienteService.buscarPorId(1L)).thenReturn(paciente);
        when(medicoService.buscarPorId(1L)).thenReturn(medico);
        when(consultaRepository.existsByMedicoAndDataHora(medico, dataFutura)).thenReturn(true);

        RuntimeException erro = assertThrows(RuntimeException.class,
            () -> service.agendar(1L, 1L, dataFutura));

        assertEquals("Médico já tem consulta agendada neste horário", erro.getMessage());
    }

    @Test
    @DisplayName("Deve cancelar consulta com sucesso")
    void deveCancelarConsultaComSucesso() {
        Consulta consulta = new Consulta(paciente, medico, dataFutura);
        consulta.setId(1L);
        when(consultaRepository.findById(1L)).thenReturn(Optional.of(consulta));
        when(consultaRepository.save(any(Consulta.class))).thenAnswer(i -> i.getArgument(0));

        Consulta resultado = service.cancelar(1L);

        assertEquals(Consulta.StatusConsulta.CANCELADA, resultado.getStatus());
    }

    @Test
    @DisplayName("Não deve cancelar consulta já cancelada")
    void naoDeveCancelarConsultaJaCancelada() {
        Consulta consulta = new Consulta(paciente, medico, dataFutura);
        consulta.setStatus(Consulta.StatusConsulta.CANCELADA);
        when(consultaRepository.findById(1L)).thenReturn(Optional.of(consulta));

        RuntimeException erro = assertThrows(RuntimeException.class,
            () -> service.cancelar(1L));

        assertEquals("Consulta já está cancelada", erro.getMessage());
    }

    @Test
    @DisplayName("Deve concluir consulta com sucesso")
    void deveConcluirConsultaComSucesso() {
        Consulta consulta = new Consulta(paciente, medico, dataFutura);
        consulta.setId(1L);
        when(consultaRepository.findById(1L)).thenReturn(Optional.of(consulta));
        when(consultaRepository.save(any(Consulta.class))).thenAnswer(i -> i.getArgument(0));

        Consulta resultado = service.concluir(1L);

        assertEquals(Consulta.StatusConsulta.CONCLUIDA, resultado.getStatus());
    }
}