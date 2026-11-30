package api.model.academico;

import api.model.identidade.Usuario;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "curso_permissao", uniqueConstraints = @UniqueConstraint(
        columnNames = {"curso_id", "usuario_id", "permissao"}))
public class CursoPermissao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "curso_id", nullable = false)
    private Curso curso;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoPermissaoCurso permissao;
    @Column(name = "concedido_em", nullable = false)
    private Instant concedidoEm;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "concedido_por_id", nullable = false)
    private Usuario concedidoPor;

    protected CursoPermissao() { }
    public CursoPermissao(Curso curso, Usuario usuario, TipoPermissaoCurso permissao,
                          Instant concedidoEm, Usuario concedidoPor) {
        this.curso = curso;
        this.usuario = usuario;
        this.permissao = permissao;
        this.concedidoEm = concedidoEm;
        this.concedidoPor = concedidoPor;
    }
    public Long getId() { return id; }
    public Curso getCurso() { return curso; }
    public Usuario getUsuario() { return usuario; }
    public TipoPermissaoCurso getPermissao() { return permissao; }
    public Instant getConcedidoEm() { return concedidoEm; }
    public Usuario getConcedidoPor() { return concedidoPor; }
}
