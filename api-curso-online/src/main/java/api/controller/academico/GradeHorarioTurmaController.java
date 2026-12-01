package api.controller.academico;

import api.dto.academico.horario.*;
import api.service.academico.GradeHorarioTurmaService;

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

import java.util.List;

@RestController
@RequestMapping("/turmas/{idTurma}/horarios")
@Tag(
    name = "Turmas — Grade de Horários",
    description = """
        Gerenciamento dos horários semanais das turmas.

        Os horários representam períodos recorrentes
        durante a execução acadêmica da turma.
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
public class GradeHorarioTurmaController {

    private final GradeHorarioTurmaService service;

    public GradeHorarioTurmaController(
            GradeHorarioTurmaService service
    ) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
        summary = "Consultar grade de horários",
        description = """
            Retorna os horários semanais da turma,
            ordenados pelo dia da semana e horário inicial.
            """
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Grade de horários retornada"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Turma não encontrada",
            content = @Content
        )
    })
    public ResponseEntity<List<GradeHorarioTurmaResponse>> listar(

            @Parameter(
                description = "Identificador da turma",
                example = "1"
            )
            @PathVariable Long idTurma

    ) {
        return ResponseEntity.ok(
                service.listar(idTurma)
        );
    }

    @GetMapping("/{idHorario}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
        summary = "Consultar horário",
        description = """
            Consulta um horário específico pertencente
            à grade semanal da turma.
            """
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Horário encontrado"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Turma ou horário não encontrado",
            content = @Content
        )
    })
    public ResponseEntity<GradeHorarioTurmaResponse> buscarPorId(

            @Parameter(
                description = "Identificador da turma",
                example = "1"
            )
            @PathVariable Long idTurma,

            @Parameter(
                description = "Identificador do horário",
                example = "5"
            )
            @PathVariable Long idHorario

    ) {
        return ResponseEntity.ok(
                service.buscarPorId(idTurma, idHorario)
        );
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
        summary = "Adicionar horário à grade",
        description = """
            Adiciona um período recorrente à grade semanal.

            Os horários devem respeitar intervalos de
            cinco minutos.

            Não são permitidas sobreposições na mesma
            turma ou conflitos de horários do professor.

            Conflitos entre alunos não impedem o cadastro.
            """
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "201",
            description = "Horário cadastrado"
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Horário inválido ou conflito identificado",
            content = @Content
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Turma não encontrada",
            content = @Content
        )
    })
    public ResponseEntity<GradeHorarioTurmaResponse> cadastrar(

            @Parameter(
                description = "Identificador da turma",
                example = "1"
            )
            @PathVariable Long idTurma,

            @RequestBody @Valid GradeHorarioTurmaRequest request

    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        service.cadastrar(
                                idTurma,
                                request
                        )
                );
    }

    @PatchMapping("/{idHorario}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
        summary = "Atualizar horário da grade",
        description = """
            Atualiza o dia da semana, o horário inicial
            ou o horário final de um período.

            As regras de consistência e disponibilidade
            docente também são aplicadas na atualização.
            """
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Horário atualizado"
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Horário inválido ou conflito identificado",
            content = @Content
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Turma ou horário não encontrado",
            content = @Content
        )
    })
    public ResponseEntity<GradeHorarioTurmaResponse> atualizar(

            @Parameter(
                description = "Identificador da turma",
                example = "1"
            )
            @PathVariable Long idTurma,

            @Parameter(
                description = "Identificador do horário",
                example = "5"
            )
            @PathVariable Long idHorario,

            @RequestBody @Valid GradeHorarioTurmaUpdateRequest request

    ) {
        return ResponseEntity.ok(
                service.atualizar(
                        idTurma,
                        idHorario,
                        request
                )
        );
    }

    @DeleteMapping("/{idHorario}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
        summary = "Remover horário da grade",
        description = """
            Remove um período recorrente da grade semanal.

            A turma permanece cadastrada.
            """
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "204",
            description = "Horário removido"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Turma ou horário não encontrado",
            content = @Content
        )
    })
    public ResponseEntity<Void> remover(

            @Parameter(
                description = "Identificador da turma",
                example = "1"
            )
            @PathVariable Long idTurma,

            @Parameter(
                description = "Identificador do horário",
                example = "5"
            )
            @PathVariable Long idHorario

    ) {

        service.remover(
                idTurma,
                idHorario
        );

        return ResponseEntity.noContent().build();
    }
}