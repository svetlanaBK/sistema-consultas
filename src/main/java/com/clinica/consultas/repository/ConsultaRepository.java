package com.clinica.consultas.repository;

import com.clinica.consultas.model.Consulta;
import com.clinica.consultas.model.Medico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ConsultaRepository extends JpaRepository<Consulta, Long> {
    List<Consulta> findByPacienteId(Long pacienteId);
    List<Consulta> findByMedicoId(Long medicoId);
    boolean existsByMedicoAndDataHora(Medico medico, LocalDateTime dataHora);
}