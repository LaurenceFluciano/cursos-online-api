package api.controller.academico;

import api.dto.PageResponse;
import api.dto.academico.curso.*;
import api.service.academico.CursoService;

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
@RequestMapping("/cursos")
@Tag(
    name = "Cursos",
    description = "Gerenciamento, planejamento e publicação de cursos"
)
@SecurityRequirement(name = "bearerAuth")
public class CursoController {

    private final CursoService service;

    public CursoController(CursoService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(
        summary = "Listar cursos",
        description = """
            Lista os cursos disponíveis para o usuário autenticado.

            Administradores visualizam todos os cursos.
            Coordenadores visualizam cursos publicados,
            próprios e aqueles para os quais possuem permissões.
            Professores e alunos visualizam cursos publicados.
            Usuários sem vínculo institucional recebem uma lista vazia.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Cursos retornados"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado")
    })
    public ResponseEntity<PageResponse<CursoResponse>> listar(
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
        summary = "Consultar detalhes do curso",
        description = """
            Retorna os dados do curso e sua grade curricular,
            respeitando as permissões do usuário e o status
            de publicação do curso.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Curso encontrado"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Curso não encontrado ou indisponível")
    })
    public ResponseEntity<CursoDetalheResponse> buscarPorId(
            @Parameter(description = "Identificador do curso", example = "1")
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                service.buscarPorId(id)
        );
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDENADOR')")
    @Operation(
        summary = "Cadastrar curso",
        description = """
            Cria um curso inicialmente em planejamento.
            A duração deve incluir a unidade DIA, SEMANA, MES ou ANO,
            e a carga horária não pode ultrapassar o limite convertido.
            O usuário responsável é identificado automaticamente
            pela autenticação.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Curso cadastrado"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado")
    })
    public ResponseEntity<CursoResponse> cadastrar(
            @RequestBody @Valid CursoRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.cadastrar(request));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDENADOR')")
    @Operation(
        summary = "Atualizar curso",
        description = """
            Atualiza os dados do curso.

            Permitido para administradores, coordenadores
            proprietários ou coordenadores com a permissão
            EDITAR_CURSO.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Curso atualizado"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "403", description = "Permissão insuficiente"),
        @ApiResponse(responseCode = "404", description = "Curso não encontrado")
    })
    public ResponseEntity<CursoResponse> atualizar(
            @Parameter(description = "Identificador do curso", example = "1")
            @PathVariable Long id,

            @RequestBody @Valid CursoUpdateRequest request
    ) {
        return ResponseEntity.ok(
                service.atualizar(id, request)
        );
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDENADOR')")
    @Operation(
        summary = "Remover curso",
        description = """
            Remove um curso.

            Permitido para administradores, coordenadores
            proprietários ou coordenadores com a permissão REMOVER.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Curso removido"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "403", description = "Permissão insuficiente"),
        @ApiResponse(responseCode = "404", description = "Curso não encontrado"),
        @ApiResponse(responseCode = "400", description = "Curso possui vínculos que impedem sua remoção")
    })
    public ResponseEntity<Void> remover(
            @Parameter(description = "Identificador do curso", example = "1")
            @PathVariable Long id
    ) {
        service.remover(id);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/publicar")
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDENADOR')")
    @Operation(
        summary = "Publicar curso",
        description = """
            Altera o status do curso para PUBLICADO,
            disponibilizando seus dados e sua grade curricular
            aos membros da instituição.

            Requer acesso administrativo, propriedade
            ou permissão PUBLICAR.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Curso publicado"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "403", description = "Permissão insuficiente"),
        @ApiResponse(responseCode = "404", description = "Curso não encontrado")
    })
    public ResponseEntity<CursoResponse> publicar(
            @Parameter(description = "Identificador do curso", example = "1")
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                service.publicar(id)
        );
    }

    @PostMapping("/{id}/despublicar")
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDENADOR')")
    @Operation(
        summary = "Despublicar curso",
        description = """
            Retorna o curso ao status EM_PLANEJAMENTO,
            restringindo sua visualização aos responsáveis
            e coordenadores autorizados.

            Requer acesso administrativo, propriedade
            ou permissão PUBLICAR.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Curso despublicado"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "403", description = "Permissão insuficiente"),
        @ApiResponse(responseCode = "404", description = "Curso não encontrado")
    })
    public ResponseEntity<CursoResponse> despublicar(
            @Parameter(description = "Identificador do curso", example = "1")
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                service.despublicar(id)
        );
    }
}
