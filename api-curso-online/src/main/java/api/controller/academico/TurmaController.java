package api.controller.academico;

import api.dto.PageResponse;
import api.dto.academico.turma.*;
import api.service.academico.TurmaService;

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
@RequestMapping("/turmas")
@Tag(
    name = "Turmas",
    description = "Planejamento e gerenciamento das turmas acadêmicas"
)
@SecurityRequirement(name = "bearerAuth")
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
public class TurmaController {

    private final TurmaService service;

    public TurmaController(TurmaService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDENADOR', 'PROFESSOR', 'ALUNO')")
    @Operation(
        summary = "Listar turmas",
        description = """
            Lista as turmas acadêmicas.

            Administradores visualizam todas as turmas.
            Coordenadores visualizam as próprias turmas.
            Professores visualizam suas turmas em planejamento ou em andamento.
            Alunos visualizam as turmas em que possuem enturmação ativa.
            """
    )
    @ApiResponse(
        responseCode = "200",
        description = "Turmas retornadas"
    )
    public ResponseEntity<PageResponse<TurmaResponse>> listar(

            @ParameterObject
            @PageableDefault(size = 10)
            Pageable pageable

    ) {
        return ResponseEntity.ok(
                service.listar(pageable)
        );
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDENADOR', 'PROFESSOR', 'ALUNO')")
    @Operation(
        summary = "Consultar turma",
        description = """
            Consulta os dados da turma, incluindo disciplina,
            professor, período letivo, datas e status atual.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Turma encontrada"),
        @ApiResponse(responseCode = "404", description = "Turma não encontrada", content = @Content)
    })
    public ResponseEntity<TurmaResponse> buscarPorId(

            @Parameter(description = "Identificador da turma", example = "1")
            @PathVariable Long id

    ) {
        return ResponseEntity.ok(
                service.buscarPorId(id)
        );
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDENADOR')")
    @Operation(
        summary = "Cadastrar turma",
        description = """
            Cria uma turma vinculada a uma disciplina.

            Não é necessário informar um professor
            durante a criação da turma.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Turma cadastrada"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content),
        @ApiResponse(responseCode = "404", description = "Disciplina não encontrada", content = @Content)
    })
    public ResponseEntity<TurmaResponse> cadastrar(

            @RequestBody @Valid TurmaRequest request

    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.cadastrar(request));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDENADOR')")
    @Operation(
        summary = "Atualizar turma",
        description = """
            Atualiza os dados acadêmicos e de planejamento
            da turma.

            O professor é gerenciado por uma operação específica.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Turma atualizada"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content),
        @ApiResponse(responseCode = "404", description = "Turma ou disciplina não encontrada", content = @Content)
    })
    public ResponseEntity<TurmaResponse> atualizar(

            @Parameter(description = "Identificador da turma", example = "1")
            @PathVariable Long id,

            @RequestBody @Valid TurmaUpdateRequest request

    ) {
        return ResponseEntity.ok(
                service.atualizar(id, request)
        );
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDENADOR')")
    @Operation(
        summary = "Remover turma",
        description = "Remove uma turma quando não existem vínculos impeditivos."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Turma removida", content = @Content),
        @ApiResponse(responseCode = "400", description = "Turma possui enturmações ou planejamento", content = @Content),
        @ApiResponse(responseCode = "404", description = "Turma não encontrada", content = @Content)
    })
    public ResponseEntity<Void> remover(

            @Parameter(description = "Identificador da turma", example = "1")
            @PathVariable Long id

    ) {
        service.remover(id);

        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/professor")
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDENADOR')")
    @Operation(
        summary = "Vincular professor à turma",
        description = """
            Atribui um professor responsável à turma.

            Caso exista um professor vinculado anteriormente,
            ele será substituído.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Professor vinculado"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content),
        @ApiResponse(responseCode = "404", description = "Turma ou usuário não encontrado", content = @Content)
    })
    public ResponseEntity<TurmaResponse> vincularProfessor(

            @Parameter(description = "Identificador da turma", example = "1")
            @PathVariable Long id,

            @RequestBody @Valid TurmaProfessorRequest request

    ) {
        return ResponseEntity.ok(
                service.vincularProfessor(id, request)
        );
    }

    @DeleteMapping("/{id}/professor")
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDENADOR')")
    @Operation(
        summary = "Desvincular professor da turma",
        description = """
            Remove o vínculo entre o professor e a turma,
            sem remover o cadastro do professor.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Professor desvinculado", content = @Content),
        @ApiResponse(responseCode = "404", description = "Turma não encontrada", content = @Content)
    })
    public ResponseEntity<Void> desvincularProfessor(

            @Parameter(description = "Identificador da turma", example = "1")
            @PathVariable Long id

    ) {
        service.desvincularProfessor(id);

        return ResponseEntity.noContent().build();
    }
}
