package api.controller.academico;

import api.dto.academico.planejamento.*;
import api.service.academico.PlanejamentoService;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/turmas/{idTurma}/planejamento")
@Tag(
    name = "Turmas — Planejamento Acadêmico",
    description = """
        Elaboração e gerenciamento do planejamento acadêmico
        pelo professor responsável pela turma.
        """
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
public class PlanejamentoController {

    private final PlanejamentoService service;

    public PlanejamentoController(
            PlanejamentoService service
    ) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESSOR')")
    @Operation(
        summary = "Consultar planejamento acadêmico",
        description = """
            Retorna os objetivos, a metodologia,
            o conteúdo programático e os critérios
            de avaliação da turma.

            A consulta é permitida aos administradores
            e ao professor responsável pela turma.
            """
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Planejamento encontrado"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Turma ou planejamento não encontrado",
            content = @Content
        )
    })
    public ResponseEntity<PlanejamentoResponse> buscar(

            @Parameter(
                description = "Identificador da turma",
                example = "1"
            )
            @PathVariable Long idTurma

    ) {
        return ResponseEntity.ok(
                service.buscar(idTurma)
        );
    }

    @PostMapping
    @PreAuthorize("hasRole('PROFESSOR')")
    @Operation(
        summary = "Cadastrar planejamento acadêmico",
        description = """
            Cria o planejamento acadêmico da turma.

            Somente o professor responsável poderá realizar
            esta operação durante o período de planejamento.

            Cada turma poderá possuir somente um planejamento.
            """
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "201",
            description = "Planejamento cadastrado"
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Turma fora do período permitido para gerenciamento do planejamento",
            content = @Content
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Turma não encontrada",
            content = @Content
        )
    })
    public ResponseEntity<PlanejamentoResponse> cadastrar(

            @Parameter(
                description = "Identificador da turma",
                example = "1"
            )
            @PathVariable Long idTurma,

            @RequestBody @Valid PlanejamentoRequest request

    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.cadastrar(idTurma, request));
    }

    @PatchMapping
    @PreAuthorize("hasRole('PROFESSOR')")
    @Operation(
        summary = "Atualizar planejamento acadêmico",
        description = """
            Atualiza os objetivos, a metodologia,
            o conteúdo programático ou os critérios
            de avaliação da turma.

            Somente o professor responsável poderá atualizar
            o planejamento durante o período permitido.
            """
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Planejamento atualizado"
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Turma fora do período de planejamento",
            content = @Content
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Turma ou planejamento não encontrado",
            content = @Content
        )
    })
    public ResponseEntity<PlanejamentoResponse> atualizar(

            @Parameter(
                description = "Identificador da turma",
                example = "1"
            )
            @PathVariable Long idTurma,

            @RequestBody @Valid PlanejamentoUpdateRequest request

    ) {
        return ResponseEntity.ok(
                service.atualizar(idTurma, request)
        );
    }



}