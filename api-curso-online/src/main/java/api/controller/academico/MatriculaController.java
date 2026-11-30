package api.controller.academico;

import api.dto.PageResponse;
import api.dto.academico.matricula.*;
import api.service.academico.MatriculaService;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import org.springdoc.core.annotations.ParameterObject;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;

import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cursos/{idCurso}/matriculas")
@Tag(
    name = "Cursos — Matrículas",
    description = "Gerenciamento das matrículas dos alunos nos cursos"
)
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
@ApiResponses({
    @ApiResponse(
        responseCode = "401",
        description = "Não autenticado",
        content = @Content
    ),
    @ApiResponse(
        responseCode = "403",
        description = "Acesso negado",
        content = @Content
    )
})
public class MatriculaController {

    private final MatriculaService service;

    public MatriculaController(MatriculaService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(
        summary = "Listar matrículas do curso",
        description = """
            Lista os alunos matriculados no curso informado,
            incluindo os dados de suas matrículas.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Matrículas retornadas"),
        @ApiResponse(responseCode = "404", description = "Curso não encontrado", content = @Content)
    })
    public ResponseEntity<PageResponse<MatriculaResponse>> listar(

            @Parameter(description = "Identificador do curso", example = "1")
            @PathVariable Long idCurso,

            @ParameterObject
            @PageableDefault(size = 10)
            Pageable pageable

    ) {
        return ResponseEntity.ok(
                service.listar(idCurso, pageable)
        );
    }

    @GetMapping("/{idMatricula}")
    @Operation(
        summary = "Consultar matrícula",
        description = "Consulta uma matrícula pertencente ao curso informado."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Matrícula encontrada"),
        @ApiResponse(responseCode = "404", description = "Matrícula não encontrada neste curso", content = @Content)
    })
    public ResponseEntity<MatriculaResponse> buscarPorId(

            @Parameter(description = "Identificador do curso", example = "1")
            @PathVariable Long idCurso,

            @Parameter(description = "Identificador da matrícula", example = "5")
            @PathVariable Long idMatricula

    ) {
        return ResponseEntity.ok(
                service.buscarPorId(idCurso, idMatricula)
        );
    }

    @PostMapping
    @Operation(
        summary = "Matricular aluno no curso",
        description = """
            Cria o vínculo acadêmico entre um aluno
            e determinado curso.

            A matrícula não enturma automaticamente o aluno.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Matrícula cadastrada"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content),
        @ApiResponse(responseCode = "404", description = "Curso ou aluno não encontrado", content = @Content)
    })
    public ResponseEntity<MatriculaResponse> cadastrar(

            @Parameter(description = "Identificador do curso", example = "1")
            @PathVariable Long idCurso,

            @RequestBody @Valid MatriculaRequest request

    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.cadastrar(idCurso, request));
    }

    @PatchMapping("/{idMatricula}")
    @Operation(
        summary = "Atualizar matrícula",
        description = "Atualiza o número ou a data da matrícula."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Matrícula atualizada"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content),
        @ApiResponse(responseCode = "404", description = "Matrícula não encontrada", content = @Content)
    })
    public ResponseEntity<MatriculaResponse> atualizar(

            @Parameter(description = "Identificador do curso", example = "1")
            @PathVariable Long idCurso,

            @Parameter(description = "Identificador da matrícula", example = "5")
            @PathVariable Long idMatricula,

            @RequestBody @Valid MatriculaUpdateRequest request

    ) {
        return ResponseEntity.ok(
                service.atualizar(
                        idCurso,
                        idMatricula,
                        request
                )
        );
    }

    @DeleteMapping("/{idMatricula}")
    @Operation(
        summary = "Remover matrícula",
        description = "Remove o vínculo acadêmico entre aluno e curso, quando possível."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Matrícula removida", content = @Content),
        @ApiResponse(responseCode = "400", description = "Matrícula ainda possui enturmações", content = @Content),
        @ApiResponse(responseCode = "404", description = "Matrícula não encontrada", content = @Content)
    })
    public ResponseEntity<Void> remover(

            @Parameter(description = "Identificador do curso", example = "1")
            @PathVariable Long idCurso,

            @Parameter(description = "Identificador da matrícula", example = "5")
            @PathVariable Long idMatricula

    ) {
        service.remover(idCurso, idMatricula);

        return ResponseEntity.noContent().build();
    }
}
