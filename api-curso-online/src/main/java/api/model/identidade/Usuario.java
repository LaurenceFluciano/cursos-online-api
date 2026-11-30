package api.model.identidade;

import java.util.HashSet;
import java.util.Set;

import api.model.acesso.Papel;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

@Entity
@Table (name = "usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false, unique = true)
    private String email;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
        name = "usuario_papel",
        joinColumns = @JoinColumn(name = "usuario_id")
    )
    @Enumerated(EnumType.STRING)
    @Column(name = "papel", nullable = false)
    private Set<Papel> papeis = new HashSet<>();

    protected Usuario() { }

    public Usuario(String nome, String email)
    {
        this.setNome(nome);
        this.setEmail(email);
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPapeis(Set<Papel> papeis)
    {
        this.papeis = papeis;
    }

    public Long getId() {
        return this.id;
    }


    public String getNome() {
        return this.nome;
    }

    public String getEmail() {
        return this.email;
    }

    public Set<Papel> getPapeis()
    {
        return this.papeis;
    }
    

}