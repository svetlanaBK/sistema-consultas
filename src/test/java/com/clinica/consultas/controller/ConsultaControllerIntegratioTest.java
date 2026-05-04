package com.clinica.consultas.controller;

import com.clinica.consultas.model.Medico;
import com.clinica.consultas.model.Paciente;
import com.clinica.consultas.repository.ConsultaRepository;
import com.clinica.consultas.repository.MedicoRepository;
import com.clinica.consultas.repository.PacienteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ConsultaControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ConsultaRepository consultaRepository;

    @Autowired
    private PacienteRepository pacienteRepository;

    @Autowired
    private MedicoRepository medicoRepository;

    private Paciente paciente;
    private Medico medico;

    @BeforeEach
    void setUp() {
        consultaRepository.deleteAll();
        pacienteRepository.deleteAll();
        medicoRepository.deleteAll();

        paciente = pacienteRepository.save(
            new Paciente("João Silva", "joao@email.com", "845000001"));
        medico = medicoRepository.save(
            new Medico("Dr. António", "Cardiologia", "antonio@clinica.com"));
    }

    @Test
    @DisplayName("Deve agendar consulta com sucesso")
    void deveAgendarConsulta() throws Exception {
        String corpo = String.format("""
            {
                "pacienteId": "%d",
                "medicoId": "%d",
                "dataHora": "2026-12-10T09:00:00"
            }
            """, paciente.getId(), medico.getId());

        mockMvc.perform(post("/api/consultas")
                .contentType(MediaType.APPLICATION_JSON)
                .content(corpo))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is("AGENDADA")))
                .andExpect(jsonPath("$.paciente.nome", is("João Silva")))
                .andExpect(jsonPath("$.medico.nome", is("Dr. António")));
    }

    @Test
    @DisplayName("Não deve agendar consulta em horário já ocupado")
    void naoDeveAgendarHorarioOcupado() throws Exception {
        String corpo = String.format("""
            {
                "pacienteId": "%d",
                "medicoId": "%d",
                "dataHora": "2026-12-10T09:00:00"
            }
            """, paciente.getId(), medico.getId());

        // Primeira marcação
        mockMvc.perform(post("/api/consultas")
                .contentType(MediaType.APPLICATION_JSON)
                .content(corpo))
                .andExpect(status().isCreated());

        // Segunda marcação no mesmo horário
        mockMvc.perform(post("/api/consultas")
                .contentType(MediaType.APPLICATION_JSON)
                .content(corpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro", is("Médico já tem consulta agendada neste horário")));
    }

    @Test
    @DisplayName("Não deve agendar consulta no passado")
    void naoDeveAgendarNoPasado() throws Exception {
        String corpo = String.format("""
            {
                "pacienteId": "%d",
                "medicoId": "%d",
                "dataHora": "2020-01-01T09:00:00"
            }
            """, paciente.getId(), medico.getId());

        mockMvc.perform(post("/api/consultas")
                .contentType(MediaType.APPLICATION_JSON)
                .content(corpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro", containsString("passado")));
    }

    @Test
    @DisplayName("Deve cancelar consulta com sucesso")
    void deveCancelarConsulta() throws Exception {
        String corpo = String.format("""
            {
                "pacienteId": "%d",
                "medicoId": "%d",
                "dataHora": "2026-12-10T09:00:00"
            }
            """, paciente.getId(), medico.getId());

        String resposta = mockMvc.perform(post("/api/consultas")
                .contentType(MediaType.APPLICATION_JSON)
                .content(corpo))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        // Extrair o ID da resposta
        Long id = new com.fasterxml.jackson.databind.ObjectMapper()
                .readTree(resposta).get("id").asLong();

        mockMvc.perform(patch("/api/consultas/" + id + "/cancelar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("CANCELADA")));
    }

    @Test
    @DisplayName("Deve listar consultas por paciente")
    void deveListarConsultasPorPaciente() throws Exception {
        String corpo = String.format("""
            {
                "pacienteId": "%d",
                "medicoId": "%d",
                "dataHora": "2026-12-10T09:00:00"
            }
            """, paciente.getId(), medico.getId());

        mockMvc.perform(post("/api/consultas")
                .contentType(MediaType.APPLICATION_JSON)
                .content(corpo))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/consultas/paciente/" + paciente.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].paciente.nome", is("João Silva")));
    }
}