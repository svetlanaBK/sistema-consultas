package com.clinica.consultas.controller;

import com.clinica.consultas.model.Consulta;
import com.clinica.consultas.service.ConsultaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/consultas")
public class ConsultaController {

    @Autowired
    private ConsultaService service;

    @GetMapping
    public ResponseEntity<List<Consulta>> listarTodas() {
        return ResponseEntity.ok(service.listarTodas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Consulta> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @GetMapping("/paciente/{pacienteId}")
    public ResponseEntity<List<Consulta>> listarPorPaciente(@PathVariable Long pacienteId) {
        return ResponseEntity.ok(service.listarPorPaciente(pacienteId));
    }

    @GetMapping("/medico/{medicoId}")
    public ResponseEntity<List<Consulta>> listarPorMedico(@PathVariable Long medicoId) {
        return ResponseEntity.ok(service.listarPorMedico(medicoId));
    }

    @PostMapping
    public ResponseEntity<Consulta> agendar(@RequestBody Map<String, String> dados) {
        Long pacienteId = Long.parseLong(dados.get("pacienteId"));
        Long medicoId = Long.parseLong(dados.get("medicoId"));
        LocalDateTime dataHora = LocalDateTime.parse(dados.get("dataHora"));
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(service.agendar(pacienteId, medicoId, dataHora));
    }

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<Consulta> cancelar(@PathVariable Long id) {
        return ResponseEntity.ok(service.cancelar(id));
    }

    @PatchMapping("/{id}/concluir")
    public ResponseEntity<Consulta> concluir(@PathVariable Long id) {
        return ResponseEntity.ok(service.concluir(id));
    }
}