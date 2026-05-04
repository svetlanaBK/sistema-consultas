package com.clinica.consultas.service;

import com.clinica.consultas.model.Paciente;
import com.clinica.consultas.repository.PacienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class PacienteService {

    @Autowired
    private PacienteRepository repository;

    public List<Paciente> listarTodos() {
        return repository.findAll();
    }

    public Paciente buscarPorId(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new RuntimeException("Paciente não encontrado com id: " + id));
    }

    public Paciente criar(Paciente paciente) {
        if (repository.existsByEmail(paciente.getEmail())) {
            throw new RuntimeException("Já existe um paciente com este email");
        }
        return repository.save(paciente);
    }

    public Paciente actualizar(Long id, Paciente dados) {
        Paciente paciente = buscarPorId(id);
        paciente.setNome(dados.getNome());
        paciente.setTelefone(dados.getTelefone());
        return repository.save(paciente);
    }

    public void eliminar(Long id) {
        buscarPorId(id);
        repository.deleteById(id);
    }
}