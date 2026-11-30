package api.model.academico;

import api.model.identidade.Usuario;
import jakarta.persistence.*;

@Entity
@Table(name = "disciplina")
public class Disciplina {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dono_id", nullable = false)
    private Usuario dono;

    protected Disciplina() { }

    public Disciplina(String nome, Usuario dono) {
        setNome(nome);
        setDono(dono);
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public Usuario getDono() { return dono; }
    public void setNome(String nome) { this.nome = nome; }
    public void setDono(Usuario dono) { this.dono = dono; }
}
