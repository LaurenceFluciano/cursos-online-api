package api.controller.identidade;

import api.dto.PageResponse;
import api.dto.identidade.*;
import api.service.identidade.UsuarioService;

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
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/usuarios")
@Tag(
    name = "Usuários",
    description = "Gerenciamento de identidades e papéis institucionais"
)
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(
            UsuarioService usuarioService
    ) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    @Operation(
        summary = "Listar usuários",
        description = """
            Lista os usuários cadastrados na instituição.

            Operação restrita a administradores.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Usuários retornados"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado")
    })
    public ResponseEntity<PageResponse<UsuarioResponse>> listar(
            @ParameterObject
            @PageableDefault(size = 10)
            Pageable pageable
    ) {
        return ResponseEntity.ok(
                usuarioService.listar(pageable)
        );
    }

    @GetMapping("/{id}")
    @Operation(
        summary = "Consultar usuário",
        description = """
            Consulta os dados cadastrais, papéis e situação
            de acesso de um usuário.

            Operação restrita a administradores.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Usuário encontrado"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Usuário não encontrado")
    })
    public ResponseEntity<UsuarioResponse> buscarPorId(
            @Parameter(description = "Identificador do usuário", example = "1")
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                usuarioService.buscarPorId(id)
        );
    }

    @PostMapping
    @Operation(
        summary = "Cadastrar usuário",
        description = """
            Cadastra um usuário e atribui seus papéis.
            O acesso deverá ser ativado posteriormente
            pelo próprio usuário.

            Operação restrita a administradores.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Usuário cadastrado"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "409", description = "E-mail já cadastrado")
    })
    public ResponseEntity<UsuarioResponse> cadastrar(
            @RequestBody @Valid UsuarioRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(usuarioService.cadastrar(request));
    }

    @PatchMapping("/{id}")
    @Operation(
        summary = "Atualizar usuário",
        description = """
            Atualiza os dados cadastrais e os papéis
            institucionais do usuário.

            Operação restrita a administradores.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Usuário atualizado"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Usuário não encontrado"),
        @ApiResponse(responseCode = "409", description = "Conflito cadastral")
    })
    public ResponseEntity<UsuarioResponse> atualizar(
            @Parameter(description = "Identificador do usuário", example = "1")
            @PathVariable Long id,

            @RequestBody @Valid UsuarioUpdateRequest request
    ) {
        return ResponseEntity.ok(
                usuarioService.atualizar(id, request)
        );
    }

    @DeleteMapping("/{id}")
    @Operation(
        summary = "Remover usuário",
        description = """
            Remove um usuário quando não existem impedimentos
            acadêmicos ou administrativos.

            Operação restrita a administradores.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Usuário removido"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Usuário não encontrado"),
        @ApiResponse(responseCode = "409", description = "Usuário possui vínculos ou impedimentos")
    })
    public ResponseEntity<Void> remover(
            @Parameter(description = "Identificador do usuário", example = "1")
            @PathVariable Long id
    ) {
        usuarioService.remover(id);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    @Operation(
        summary = "Consultar meu perfil",
        description = """
            Retorna os dados cadastrais e papéis do usuário
            autenticado, independentemente de seus papéis.

            A identidade é obtida automaticamente pelo JWT.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Dados retornados"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "404", description = "Usuário não encontrado")
    })
    public ResponseEntity<UsuarioResponse> buscarMeuUsuario(
            @Parameter(hidden = true)
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long usuarioId = Long.valueOf(jwt.getSubject());

        return ResponseEntity.ok(
                usuarioService.buscarPorId(usuarioId)
        );
    }
}