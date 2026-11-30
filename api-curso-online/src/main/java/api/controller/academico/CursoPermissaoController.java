package api.controller.academico;

import api.dto.academico.curso.*;
import api.service.academico.CursoPermissaoService;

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
@RequestMapping("/cursos/{idCurso}/permissoes")
@Tag(
    name = "Cursos — Permissões",
    description = "Gerenciamento das permissões delegadas aos coordenadores"
)
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class CursoPermissaoController {

    private final CursoPermissaoService service;

    public CursoPermissaoController(
            CursoPermissaoService service
    ) {
        this.service = service;
    }

    @GetMapping
    @Operation(
        summary = "Listar permissões do curso",
        description = """
            Retorna todas as permissões concedidas aos
            coordenadores responsáveis pela colaboração no curso.

            Operação restrita a administradores.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Permissões retornadas"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso administrativo necessário"),
        @ApiResponse(responseCode = "404", description = "Curso não encontrado")
    })
    public ResponseEntity<List<CursoPermissaoResponse>> listar(
            @Parameter(description = "Identificador do curso", example = "1")
            @PathVariable Long idCurso
    ) {
        return ResponseEntity.ok(
                service.listar(idCurso)
        );
    }

    @PostMapping
    @Operation(
        summary = "Conceder permissão",
        description = """
            Concede uma permissão específica sobre o curso
            a um usuário que possui o papel COORDENADOR.

            Operação restrita a administradores.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Permissão concedida"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos ou usuário não elegível"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso administrativo necessário"),
        @ApiResponse(responseCode = "404", description = "Curso ou usuário não encontrado"),
        @ApiResponse(responseCode = "409", description = "Permissão já concedida")
    })
    public ResponseEntity<CursoPermissaoResponse> conceder(
            @Parameter(description = "Identificador do curso", example = "1")
            @PathVariable Long idCurso,

            @RequestBody @Valid CursoPermissaoRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.conceder(idCurso, request));
    }

    @DeleteMapping("/{idPermissao}")
    @Operation(
        summary = "Revogar permissão",
        description = """
            Revoga uma permissão anteriormente concedida
            a um coordenador sobre determinado curso.

            Operação restrita a administradores.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Permissão revogada"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso administrativo necessário"),
        @ApiResponse(responseCode = "404", description = "Curso ou permissão não encontrada")
    })
    public ResponseEntity<Void> revogar(
            @Parameter(description = "Identificador do curso", example = "1")
            @PathVariable Long idCurso,

            @Parameter(description = "Identificador da permissão", example = "5")
            @PathVariable Long idPermissao
    ) {
        service.revogar(idCurso, idPermissao);

        return ResponseEntity.noContent().build();
    }
}