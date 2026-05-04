package com.clinica.consultas.controller;

import com.clinica.consultas.model.Paciente;
import com.clinica.consultas.repository.PacienteRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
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
class PacienteControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PacienteRepository pacienteRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        pacienteRepository.deleteAll();
    }

    @Test
    @DisplayName("Deve criar paciente e retornar 201")
    void deveCriarPaciente() throws Exception {
        Paciente paciente = new Paciente("João Silva", "joao@email.com", "845000001");

        mockMvc.perform(post("/api/pacientes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(paciente)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.nome", is("João Silva")))
                .andExpect(jsonPath("$.email", is("joao@email.com")));
    }

    @Test
    @DisplayName("Deve listar todos os pacientes")
    void deveListarTodosPacientes() throws Exception {
        pacienteRepository.save(new Paciente("João Silva", "joao@email.com", "845000001"));
        pacienteRepository.save(new Paciente("Maria Fernanda", "maria@email.com", "845000002"));

        mockMvc.perform(get("/api/pacientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].nome", is("João Silva")))
                .andExpect(jsonPath("$[1].nome", is("Maria Fernanda")));
    }

    @Test
    @DisplayName("Deve buscar paciente por ID")
    void deveBuscarPacientePorId() throws Exception {
        Paciente salvo = pacienteRepository.save(
            new Paciente("João Silva", "joao@email.com", "845000001"));

        mockMvc.perform(get("/api/pacientes/" + salvo.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome", is("João Silva")))
                .andExpect(jsonPath("$.email", is("joao@email.com")));
    }

    @Test
    @DisplayName("Deve retornar erro ao buscar ID inexistente")
    void deveRetornarErroIdInexistente() throws Exception {
        mockMvc.perform(get("/api/pacientes/999"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro", containsString("não encontrado")));
    }

    @Test
    @DisplayName("Deve retornar erro ao criar paciente com email duplicado")
    void deveRetornarErroEmailDuplicado() throws Exception {
        pacienteRepository.save(new Paciente("João Silva", "joao@email.com", "845000001"));

        Paciente duplicado = new Paciente("Outro João", "joao@email.com", "845000003");

        mockMvc.perform(post("/api/pacientes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(duplicado)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro", is("Já existe um paciente com este email")));
    }

    @Test
    @DisplayName("Deve actualizar paciente com sucesso")
    void deveActualizarPaciente() throws Exception {
        Paciente salvo = pacienteRepository.save(
            new Paciente("João Silva", "joao@email.com", "845000001"));

        Paciente actualizado = new Paciente("João Actualizado", "joao@email.com", "845000099");

        mockMvc.perform(put("/api/pacientes/" + salvo.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(actualizado)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome", is("João Actualizado")))
                .andExpect(jsonPath("$.telefone", is("845000099")));
    }

    @Test
    @DisplayName("Deve eliminar paciente com sucesso")
    void deveEliminarPaciente() throws Exception {
        Paciente salvo = pacienteRepository.save(
            new Paciente("João Silva", "joao@email.com", "845000001"));

        mockMvc.perform(delete("/api/pacientes/" + salvo.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/pacientes/" + salvo.getId()))
                .andExpect(status().isBadRequest());
    }
}