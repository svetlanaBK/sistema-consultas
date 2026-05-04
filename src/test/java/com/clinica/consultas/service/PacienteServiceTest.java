package com.clinica.consultas.service;

import com.clinica.consultas.model.Paciente;
import com.clinica.consultas.repository.PacienteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PacienteServiceTest {

    @Mock
    private PacienteRepository repository;

    @InjectMocks
    private PacienteService service;

    private Paciente paciente;

    @BeforeEach
    void setUp() {
        paciente = new Paciente("João Silva", "joao@email.com", "845000001");
        paciente.setId(1L);
    }

    @Test
    @DisplayName("Deve listar todos os pacientes com sucesso")
    void deveListarTodosPacientes() {
        when(repository.findAll()).thenReturn(List.of(paciente));

        List<Paciente> resultado = service.listarTodos();

        assertEquals(1, resultado.size());
        assertEquals("João Silva", resultado.get(0).getNome());
        verify(repository, times(1)).findAll();
    }

    @Test
    @DisplayName("Deve buscar paciente por ID com sucesso")
    void deveBuscarPacientePorId() {
        when(repository.findById(1L)).thenReturn(Optional.of(paciente));

        Paciente resultado = service.buscarPorId(1L);

        assertNotNull(resultado);
        assertEquals("João Silva", resultado.getNome());
        assertEquals("joao@email.com", resultado.getEmail());
    }

    @Test
    @DisplayName("Deve lançar erro quando paciente não existe")
    void deveLancarErroQuandoPacienteNaoExiste() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException erro = assertThrows(RuntimeException.class,
            () -> service.buscarPorId(99L));

        assertEquals("Paciente não encontrado com id: 99", erro.getMessage());
    }

    @Test
    @DisplayName("Deve criar paciente com sucesso")
    void deveCriarPacienteComSucesso() {
        when(repository.existsByEmail("joao@email.com")).thenReturn(false);
        when(repository.save(paciente)).thenReturn(paciente);

        Paciente resultado = service.criar(paciente);

        assertNotNull(resultado);
        assertEquals("João Silva", resultado.getNome());
        verify(repository, times(1)).save(paciente);
    }

    @Test
    @DisplayName("Deve lançar erro ao criar paciente com email duplicado")
    void deveLancarErroEmailDuplicado() {
        when(repository.existsByEmail("joao@email.com")).thenReturn(true);

        RuntimeException erro = assertThrows(RuntimeException.class,
            () -> service.criar(paciente));

        assertEquals("Já existe um paciente com este email", erro.getMessage());
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Deve eliminar paciente com sucesso")
    void deveEliminarPacienteComSucesso() {
        when(repository.findById(1L)).thenReturn(Optional.of(paciente));
        doNothing().when(repository).deleteById(1L);

        assertDoesNotThrow(() -> service.eliminar(1L));
        verify(repository, times(1)).deleteById(1L);
    }
}