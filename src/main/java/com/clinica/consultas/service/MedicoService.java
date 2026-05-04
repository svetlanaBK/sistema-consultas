package com.clinica.consultas.service;

import com.clinica.consultas.model.Medico;
import com.clinica.consultas.repository.MedicoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class MedicoService {

    @Autowired
    private MedicoRepository repository;

    public List<Medico> listarTodos() {
        return repository.findAll();
    }

    public List<Medico> listarPorEspecialidade(String especialidade) {
        return repository.findByEspecialidade(especialidade);
    }

    public Medico buscarPorId(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new RuntimeException("Médico não encontrado com id: " + id));
    }

    public Medico criar(Medico medico) {
        if (repository.existsByEmail(medico.getEmail())) {
            throw new RuntimeException("Já existe um médico com este email");
        }
        return repository.save(medico);
    }

    public Medico actualizar(Long id, Medico dados) {
        Medico medico = buscarPorId(id);
        medico.setNome(dados.getNome());
        medico.setEspecialidade(dados.getEspecialidade());
        return repository.save(medico);
    }

    public void eliminar(Long id) {
        buscarPorId(id);
        repository.deleteById(id);
    }
}