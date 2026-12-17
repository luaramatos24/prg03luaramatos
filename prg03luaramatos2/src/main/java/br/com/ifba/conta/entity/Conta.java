package br.com.ifba.conta.entity;

import br.com.ifba.transacao.entity.Transacao;
import br.com.ifba.usuario.entity.Usuario;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Representa uma conta financeira de um usuário,
 * armazenando seu titular, nome, saldo e transações.
 */
@Entity
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"titular", "transacoes"})
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Conta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Getter
    private Long id;

    @ManyToOne
    @JoinColumn(name = "titular_id")
    @Getter
    @Setter
    private Usuario titular;

    @Getter
    @Setter
    @EqualsAndHashCode.Include
    private String nome;

    @Getter
    @Setter
    private double saldo;

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "conta_id")
    @Setter
    private List<Transacao> transacoes = new ArrayList<>();

    public Conta(Usuario titular, String nome, double saldo) {
        this.titular = titular;
        this.nome = nome;
        this.saldo = saldo;
    }

    public void adicionarTransacao(Transacao transacao) {
        this.transacoes.add(transacao);
    }

    public List<Transacao> getTransacoes() {
        return new ArrayList<>(transacoes);
    }
}
