package br.com.ifba.etiqueta.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import infrastructure.entity.PersistenceEntity;
import br.com.ifba.usuario.entity.Usuario;

@Entity
@Table(name = "etiqueta")
@Getter
@Setter
@NoArgsConstructor
public class Etiqueta extends PersistenceEntity {
    @Column(nullable = false)
    private String nome;

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    public Etiqueta(String nome, Usuario usuario) {
        this.nome = nome;
        this.usuario = usuario;
    }

    @Override
    public String toString() {
        return nome;
    }
}
