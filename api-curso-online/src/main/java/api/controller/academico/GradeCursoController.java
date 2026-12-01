package api.controller.academico;

import api.dto.academico.grade.*;
import api.service.academico.GradeCursoService;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cursos/{idCurso}/grades")
@Tag(
    name = "Cursos — Grade Curricular",
    description = "Planejamento e gerenciamento das grades curriculares"
)
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAnyRole('ADMIN', 'COORDENADOR')")
public class GradeCursoController {

    private final GradeCursoService service;

    public GradeCursoController(
            GradeCursoService service
    ) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDENADOR', 'PROFESSOR', 'ALUNO')")
    @Operation(
        summary = "Consultar grade curricular",
        description = """
            Retorna as disciplinas que compõem a grade do curso,
            incluindo suas fases e cargas horárias.

            A visibilidade da grade depende do status
            de publicação e das permissões sobre o curso.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Grade curricular retornada"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Curso não encontrado ou indisponível")
    })
    public ResponseEntity<List<GradeCursoResponse>> listar(
            @Parameter(description = "Identificador do curso", example = "1")
            @PathVariable Long idCurso
    ) {
        return ResponseEntity.ok(
                service.listar(idCurso)
        );
    }

    @GetMapping("/{idGrade}")
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDENADOR', 'PROFESSOR', 'ALUNO')")
    @Operation(
        summary = "Consultar item da grade",
        description = "Retorna um item específico que pertence à grade do curso informado."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Item da grade encontrado"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Curso ou item da grade não encontrado")
    })
    public ResponseEntity<GradeCursoResponse> buscarPorId(
            @Parameter(description = "Identificador do curso", example = "1")
            @PathVariable Long idCurso,

            @Parameter(description = "Identificador do item da grade", example = "3")
            @PathVariable Long idGrade
    ) {
        return ResponseEntity.ok(service.buscarPorId(idCurso, idGrade));
    }

    @PostMapping
    @Operation(
        summary = "Adicionar disciplina à grade",
        description = """
            Adiciona uma disciplina à grade curricular do curso,
            especificando sua fase e carga horária.

            Permitido para administradores, coordenadores
            proprietários ou coordenadores com a permissão
            EDITAR_GRADE.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Disciplina adicionada à grade"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "403", description = "Permissão insuficiente"),
        @ApiResponse(responseCode = "404", description = "Curso ou disciplina não encontrado")
    })
    public ResponseEntity<GradeCursoResponse> cadastrar(
            @Parameter(description = "Identificador do curso", example = "1")
            @PathVariable Long idCurso,

            @RequestBody @Valid GradeCursoRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.cadastrar(idCurso, request));
    }

    @PatchMapping("/{idGrade}")
    @Operation(
        summary = "Atualizar item da grade curricular",
        description = """
            Atualiza a disciplina, fase ou carga horária
            de um item da grade curricular.

            Requer acesso administrativo, propriedade
            do curso ou permissão EDITAR_GRADE.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Item da grade atualizado"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "403", description = "Permissão insuficiente"),
        @ApiResponse(responseCode = "404", description = "Curso, disciplina ou item não encontrado")
    })
    public ResponseEntity<GradeCursoResponse> atualizar(
            @Parameter(description = "Identificador do curso", example = "1")
            @PathVariable Long idCurso,

            @Parameter(description = "Identificador do item da grade", example = "3")
            @PathVariable Long idGrade,

            @RequestBody @Valid GradeCursoUpdateRequest request
    ) {
        return ResponseEntity.ok(
                service.atualizar(idCurso, idGrade, request)
        );
    }

    @DeleteMapping("/{idGrade}")
    @Operation(
        summary = "Remover disciplina da grade",
        description = """
            Remove um item da grade curricular.

            A disciplina continuará cadastrada na instituição.

            Requer acesso administrativo, propriedade
            do curso ou permissão EDITAR_GRADE.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Item removido da grade"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "403", description = "Permissão insuficiente"),
        @ApiResponse(responseCode = "404", description = "Curso ou item da grade não encontrado"),
        @ApiResponse(responseCode = "400", description = "Disciplina da grade vinculada a uma turma existente")
    })
    public ResponseEntity<Void> remover(
            @Parameter(description = "Identificador do curso", example = "1")
            @PathVariable Long idCurso,

            @Parameter(description = "Identificador do item da grade", example = "3")
            @PathVariable Long idGrade
    ) {
        service.remover(idCurso, idGrade);

        return ResponseEntity.noContent().build();
    }
}
