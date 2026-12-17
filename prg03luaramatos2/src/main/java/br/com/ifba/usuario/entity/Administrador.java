package br.com.ifba.usuario.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(name = "administradores")
@NoArgsConstructor
@ToString(callSuper = true)
public class Administrador extends Usuario {

    public Administrador(String nome, String cpf, String login, String senha) {
        super(nome, cpf, login, senha);
    }

    // Admin ignora maiúsculas/minúsculas no login.
    @Override
    public boolean autenticar(String login, String senha) {
        return getLogin() != null
                && getLogin().equalsIgnoreCase(login)
                && senhaConfere(senha);
    }
}
