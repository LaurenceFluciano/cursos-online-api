package api.controller.academico;

import api.dto.PageResponse;
import api.dto.academico.disciplina.*;
import api.service.academico.DisciplinaService;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import org.springdoc.core.annotations.ParameterObject;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;

import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/disciplinas")
@Tag(
    name = "Disciplinas",
    description = "Gerenciamento das disciplinas da instituição"
)
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAnyRole('ADMIN', 'COORDENADOR')")
public class DisciplinaController {

    private final DisciplinaService service;

    public DisciplinaController(
            DisciplinaService service
    ) {
        this.service = service;
    }

    @GetMapping
    @Operation(
        summary = "Listar disciplinas",
        description = """
            Lista as disciplinas cadastradas na instituição.

            Administradores e coordenadores podem consultar
            disciplinas independentemente de sua autoria.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Disciplinas retornadas"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado")
    })
    public ResponseEntity<PageResponse<DisciplinaResponse>> listar(
            @ParameterObject
            @PageableDefault(size = 10)
            Pageable pageable
    ) {
        return ResponseEntity.ok(
                service.listar(pageable)
        );
    }

    @PostMapping
    @Operation(
        summary = "Cadastrar disciplina",
        description = """
            Cadastra uma disciplina na instituição.
            O usuário autenticado será identificado como
            proprietário da disciplina.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Disciplina cadastrada"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado")
    })
    public ResponseEntity<DisciplinaResponse> cadastrar(
            @RequestBody @Valid DisciplinaRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.cadastrar(request));
    }

    @PatchMapping("/{id}")
    @Operation(
        summary = "Atualizar disciplina",
        description = """
            Atualiza os dados de uma disciplina.

            Administradores podem atualizar qualquer disciplina.
            Coordenadores podem atualizar somente aquelas
            que cadastraram.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Disciplina atualizada"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "403", description = "Permissão insuficiente"),
        @ApiResponse(responseCode = "404", description = "Disciplina não encontrada")
    })
    public ResponseEntity<DisciplinaResponse> atualizar(
            @Parameter(description = "Identificador da disciplina", example = "1")
            @PathVariable Long id,

            @RequestBody @Valid DisciplinaUpdateRequest request
    ) {
        return ResponseEntity.ok(
                service.atualizar(id, request)
        );
    }

    @DeleteMapping("/{id}")
    @Operation(
        summary = "Remover disciplina",
        description = """
            Remove uma disciplina da instituição.

            Administradores podem remover qualquer disciplina.
            Coordenadores podem remover somente aquelas
            que cadastraram.

            A remoção depende da inexistência de vínculos
            que impeçam a operação.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Disciplina removida"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "403", description = "Permissão insuficiente"),
        @ApiResponse(responseCode = "404", description = "Disciplina não encontrada"),
        @ApiResponse(responseCode = "409", description = "Disciplina possui vínculos acadêmicos")
    })
    public ResponseEntity<Void> remover(
            @Parameter(description = "Identificador da disciplina", example = "1")
            @PathVariable Long id
    ) {
        service.remover(id);

        return ResponseEntity.noContent().build();
    }
}