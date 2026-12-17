package br.com.ifba.usuario.entity;

import br.com.ifba.usuario.interfaces.Autenticavel;
import infrastructure.entity.PersistenceEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = "senha")
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
public class Usuario extends PersistenceEntity implements Autenticavel {

    @Getter
    @Setter
    private String nome;

    @Getter
    @Setter
    private String cpf;

    @Getter
    @Setter
    private String genero;

    @Column(name = "dataNascimento")
    @Getter
    @Setter
    private String dataNascimento;

    @Getter
    @Setter
    private String telefone;

    @Getter
    @Setter
    private String email;

    @Column(unique = true)
    @Getter
    @Setter
    @EqualsAndHashCode.Include
    private String login;

    @Setter
    private String senha;

    // Mantido para compatibilidade com as chamadas existentes do projeto.
    public Usuario(String nome, String cpf, String login, String senha) {
        this.nome = nome;
        this.cpf = cpf;
        this.login = login;
        this.senha = senha;
    }

    protected boolean senhaConfere(String senhaInformada) {
        return this.senha != null && this.senha.equals(senhaInformada);
    }

    @Override
    public boolean autenticar(String login, String senha) {
        return this.login != null
                && this.login.equals(login)
                && senhaConfere(senha);
    }
}
