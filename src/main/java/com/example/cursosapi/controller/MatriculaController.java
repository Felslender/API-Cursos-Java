package com.example.cursosapi.controller;

import com.example.cursosapi.model.Aluno;
import com.example.cursosapi.model.Curso;
import com.example.cursosapi.model.Matricula;
import com.example.cursosapi.repository.AlunoRepository;
import com.example.cursosapi.repository.CursoRepository;
import com.example.cursosapi.repository.MatriculaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/matriculas")
public class MatriculaController {

    private final MatriculaRepository matriculaRepository;
    private final AlunoRepository alunoRepository;
    private final CursoRepository cursoRepository;

    public MatriculaController(MatriculaRepository matriculaRepository,
                               AlunoRepository alunoRepository,
                               CursoRepository cursoRepository) {
        this.matriculaRepository = matriculaRepository;
        this.alunoRepository = alunoRepository;
        this.cursoRepository = cursoRepository;
    }

    @GetMapping
    public List<Matricula> listar() {
        return matriculaRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Matricula> buscar(@PathVariable Long id) {
        return matriculaRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> criar(@RequestBody MatriculaRequest request) {
        Aluno aluno = alunoRepository.findById(request.alunoId()).orElse(null);
        if (aluno == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Aluno não encontrado");
        }

        Curso curso = cursoRepository.findById(request.cursoId()).orElse(null);
        if (curso == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Curso não encontrado");
        }

        Matricula matricula = new Matricula();
        matricula.setAluno(aluno);
        matricula.setCurso(curso);
        matricula.setStatus(request.status());
        matricula.setDataMatricula(LocalDate.now());

        Matricula salvo = matriculaRepository.save(matricula);
        return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(@PathVariable Long id, @RequestBody MatriculaRequest request) {
        return matriculaRepository.findById(id)
                .map(matricula -> {
                    if (request.status() != null) {
                        matricula.setStatus(request.status());
                    }
                    if (request.alunoId() != null) {
                        alunoRepository.findById(request.alunoId())
                                .ifPresent(matricula::setAluno);
                    }
                    if (request.cursoId() != null) {
                        cursoRepository.findById(request.cursoId())
                                .ifPresent(matricula::setCurso);
                    }
                    Matricula salvo = matriculaRepository.save(matricula);
                    return ResponseEntity.ok(salvo);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        if (!matriculaRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        matriculaRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    public record MatriculaRequest(Long alunoId, Long cursoId, String status) {}
}
