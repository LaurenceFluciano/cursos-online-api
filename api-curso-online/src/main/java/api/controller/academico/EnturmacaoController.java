package api.controller.academico;

import api.dto.PageResponse;
import api.dto.academico.enturmacao.*;
import api.service.academico.EnturmacaoService;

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

import java.util.List;

@RestController
@RequestMapping("/turmas/{idTurma}/alunos")
@Tag(
    name = "Turmas — Enturmações",
    description = "Gerenciamento das enturmações e da situação acadêmica dos alunos"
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
public class EnturmacaoController {

    private final EnturmacaoService service;

    public EnturmacaoController(
            EnturmacaoService service
    ) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDENADOR', 'PROFESSOR')")
    @Operation(
        summary = "Listar alunos da turma",
        description = """
            Lista os alunos enturmados, incluindo seus dados
            cadastrais, matrículas e situações acadêmicas.

            Administradores e coordenadores responsáveis têm acesso completo.
            O professor vinculado consulta a turma em planejamento ou em andamento.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Enturmações retornadas"),
        @ApiResponse(responseCode = "404", description = "Turma não encontrada", content = @Content)
    })
    public ResponseEntity<PageResponse<EnturmacaoResponse>> listar(

            @Parameter(description = "Identificador da turma", example = "1")
            @PathVariable Long idTurma,

            @ParameterObject
            @PageableDefault(size = 10)
            Pageable pageable

    ) {
        return ResponseEntity.ok(
                service.listar(idTurma, pageable)
        );
    }

    @GetMapping("/{idEnturmacao}")
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDENADOR', 'PROFESSOR', 'ALUNO')")
    @Operation(
        summary = "Consultar aluno enturmado",
        description = """
            Consulta os dados da enturmação e a situação
            acadêmica do aluno na turma informada.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Enturmação encontrada"),
        @ApiResponse(responseCode = "404", description = "Enturmação não encontrada nesta turma", content = @Content)
    })
    public ResponseEntity<EnturmacaoResponse> buscarPorId(

            @Parameter(description = "Identificador da turma", example = "1")
            @PathVariable Long idTurma,

            @Parameter(description = "Identificador da enturmação", example = "5")
            @PathVariable Long idEnturmacao

    ) {
        return ResponseEntity.ok(
                service.buscarPorId(
                        idTurma,
                        idEnturmacao
                )
        );
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDENADOR')")
    @Operation(
        summary = "Enturmar aluno",
        description = """
            Vincula um aluno matriculado em um curso
            à turma informada.

            A operação utiliza uma matrícula existente
            e estabelece a situação inicial do aluno como enturmado.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Aluno enturmado"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos ou enturmação não permitida", content = @Content),
        @ApiResponse(responseCode = "404", description = "Turma ou matrícula não encontrada", content = @Content)
    })
    public ResponseEntity<EnturmacaoResponse> cadastrar(

            @Parameter(description = "Identificador da turma", example = "1")
            @PathVariable Long idTurma,

            @RequestBody @Valid EnturmacaoRequest request

    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.cadastrar(idTurma, request));
    }

    @PostMapping("/{idEnturmacao}/iniciar")
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDENADOR')")
    @Operation(
        summary = "Iniciar disciplina",
        description = """
            Registra o início da participação do aluno
            nas atividades acadêmicas da turma.

            Somente alunos enturmados podem iniciar a disciplina,
            desde que as aulas estejam em andamento.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Disciplina iniciada"),
        @ApiResponse(responseCode = "400", description = "Início da disciplina não permitido", content = @Content),
        @ApiResponse(responseCode = "404", description = "Enturmação não encontrada", content = @Content)
    })
    public ResponseEntity<EnturmacaoResponse> iniciar(

            @Parameter(description = "Identificador da turma", example = "1")
            @PathVariable Long idTurma,

            @Parameter(description = "Identificador da enturmação", example = "5")
            @PathVariable Long idEnturmacao

    ) {
        return ResponseEntity.ok(
                service.iniciar(
                        idTurma,
                        idEnturmacao
                )
        );
    }

    @PostMapping("/iniciar")
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDENADOR')")
    @Operation(
        summary = "Iniciar várias disciplinas",
        description = """
            Inicia as enturmações selecionadas ou todas as que ainda estão
            no status ENTURMADO. O campo enturmacaoIds vazio inicia todos
            os alunos elegíveis. A turma precisa estar EM_ANDAMENTO.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Enturmações iniciadas"),
        @ApiResponse(responseCode = "400", description = "Status de turma ou aluno incompatível", content = @Content),
        @ApiResponse(responseCode = "404", description = "Turma ou enturmação não encontrada", content = @Content)
    })
    public ResponseEntity<List<EnturmacaoResponse>> iniciarEmLote(
            @Parameter(description = "Identificador da turma", example = "1")
            @PathVariable Long idTurma,

            @RequestBody @Valid IniciarEnturmacoesRequest request
    ) {
        return ResponseEntity.ok(service.iniciarEmLote(idTurma, request));
    }

    @GetMapping("/colegas")
    @PreAuthorize("hasRole('ALUNO')")
    @Operation(
        summary = "Consultar colegas da turma",
        description = "Retorna somente os nomes dos demais alunos enturmados na turma do aluno autenticado."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Colegas retornados"),
        @ApiResponse(responseCode = "403", description = "O aluno não está enturmado nesta turma", content = @Content),
        @ApiResponse(responseCode = "404", description = "Turma não encontrada", content = @Content)
    })
    public ResponseEntity<PageResponse<TurmaColegaResponse>> listarColegas(
            @Parameter(description = "Identificador da turma", example = "1")
            @PathVariable Long idTurma,

            @ParameterObject
            @PageableDefault(size = 10)
            Pageable pageable
    ) {
        return ResponseEntity.ok(service.listarColegas(idTurma, pageable));
    }

    @PostMapping("/{idEnturmacao}/aprovar")
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDENADOR')")
    @Operation(
        summary = "Aprovar aluno",
        description = """
            Registra a aprovação do aluno na disciplina.

            Somente alunos que estejam cursando a disciplina
            poderão ser aprovados, durante o período de aulas
            ou de finalização da turma.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Aluno aprovado"),
        @ApiResponse(responseCode = "400", description = "Aprovação não permitida", content = @Content),
        @ApiResponse(responseCode = "404", description = "Enturmação não encontrada", content = @Content)
    })
    public ResponseEntity<EnturmacaoResponse> aprovar(

            @Parameter(description = "Identificador da turma", example = "1")
            @PathVariable Long idTurma,

            @Parameter(description = "Identificador da enturmação", example = "5")
            @PathVariable Long idEnturmacao

    ) {
        return ResponseEntity.ok(
                service.aprovar(
                        idTurma,
                        idEnturmacao
                )
        );
    }

    @PostMapping("/{idEnturmacao}/reprovar")
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDENADOR')")
    @Operation(
        summary = "Reprovar aluno",
        description = """
            Registra a reprovação do aluno na disciplina.

            Somente alunos que estejam cursando a disciplina
            poderão ser reprovados, durante o período de aulas
            ou de finalização da turma.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Aluno reprovado"),
        @ApiResponse(responseCode = "400", description = "Reprovação não permitida", content = @Content),
        @ApiResponse(responseCode = "404", description = "Enturmação não encontrada", content = @Content)
    })
    public ResponseEntity<EnturmacaoResponse> reprovar(

            @Parameter(description = "Identificador da turma", example = "1")
            @PathVariable Long idTurma,

            @Parameter(description = "Identificador da enturmação", example = "5")
            @PathVariable Long idEnturmacao

    ) {
        return ResponseEntity.ok(
                service.reprovar(
                        idTurma,
                        idEnturmacao
                )
        );
    }

    @PostMapping("/{idEnturmacao}/afastar")
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDENADOR')")
    @Operation(
        summary = "Afastar aluno",
        description = """
            Registra o afastamento temporário do aluno
            das atividades acadêmicas da turma.

            O afastamento não remove a enturmação
            nem cancela a matrícula no curso.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Aluno afastado"),
        @ApiResponse(responseCode = "400", description = "Afastamento não permitido", content = @Content),
        @ApiResponse(responseCode = "404", description = "Enturmação não encontrada", content = @Content)
    })
    public ResponseEntity<EnturmacaoResponse> afastar(

            @Parameter(description = "Identificador da turma", example = "1")
            @PathVariable Long idTurma,

            @Parameter(description = "Identificador da enturmação", example = "5")
            @PathVariable Long idEnturmacao

    ) {
        return ResponseEntity.ok(
                service.afastar(
                        idTurma,
                        idEnturmacao
                )
        );
    }

    @PostMapping("/{idEnturmacao}/retornar")
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDENADOR')")
    @Operation(
        summary = "Registrar retorno do aluno",
        description = """
            Permite que um aluno anteriormente afastado
            retorne às atividades acadêmicas da turma.

            O retorno somente poderá ocorrer enquanto
            as aulas estiverem em andamento.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Retorno do aluno registrado"),
        @ApiResponse(responseCode = "400", description = "Retorno não permitido", content = @Content),
        @ApiResponse(responseCode = "404", description = "Enturmação não encontrada", content = @Content)
    })
    public ResponseEntity<EnturmacaoResponse> retornar(

            @Parameter(description = "Identificador da turma", example = "1")
            @PathVariable Long idTurma,

            @Parameter(description = "Identificador da enturmação", example = "5")
            @PathVariable Long idEnturmacao

    ) {
        return ResponseEntity.ok(
                service.retornar(
                        idTurma,
                        idEnturmacao
                )
        );
    }

    @PostMapping("/{idEnturmacao}/cancelar")
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDENADOR')")
    @Operation(
        summary = "Cancelar enturmação",
        description = """
            Cancela a participação do aluno na turma,
            preservando o registro da enturmação.

            O cancelamento não remove a matrícula do aluno
            no curso e não poderá ocorrer em turmas
            em finalização ou encerradas.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Enturmação cancelada"),
        @ApiResponse(responseCode = "400", description = "Cancelamento não permitido", content = @Content),
        @ApiResponse(responseCode = "404", description = "Enturmação não encontrada", content = @Content)
    })
    public ResponseEntity<EnturmacaoResponse> cancelar(

            @Parameter(description = "Identificador da turma", example = "1")
            @PathVariable Long idTurma,

            @Parameter(description = "Identificador da enturmação", example = "5")
            @PathVariable Long idEnturmacao

    ) {
        return ResponseEntity.ok(
                service.cancelar(
                        idTurma,
                        idEnturmacao
                )
        );
    }

    @DeleteMapping("/{idEnturmacao}")
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDENADOR')")
    @Operation(
        summary = "Excluir enturmação",
        description = """
            Exclui permanentemente o registro da enturmação.

            Diferentemente do cancelamento, esta operação
            não preserva o registro da participação do aluno
            na turma.

            A matrícula no curso permanece existente.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Enturmação excluída"),
        @ApiResponse(responseCode = "400", description = "Exclusão não permitida", content = @Content),
        @ApiResponse(responseCode = "404", description = "Enturmação não encontrada", content = @Content)
    })
    public ResponseEntity<Void> remover(

            @Parameter(description = "Identificador da turma", example = "1")
            @PathVariable Long idTurma,

            @Parameter(description = "Identificador da enturmação", example = "5")
            @PathVariable Long idEnturmacao

    ) {
        service.remover(
                idTurma,
                idEnturmacao
        );

        return ResponseEntity.noContent().build();
    }
}
