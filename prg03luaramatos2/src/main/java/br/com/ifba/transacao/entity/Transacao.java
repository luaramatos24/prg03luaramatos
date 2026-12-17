package br.com.ifba.transacao.entity;

import br.com.ifba.transacao.enums.TipoTransacao;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Transacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Getter
    private Long id;

    @Getter
    @Setter
    @EqualsAndHashCode.Include
    private double valor;

    @Getter
    @Setter
    @EqualsAndHashCode.Include
    private String data;

    @Enumerated(EnumType.STRING)
    @Getter
    @Setter
    @EqualsAndHashCode.Include
    private TipoTransacao tipo;

    public Transacao(double valor, String data, TipoTransacao tipo) {
        this.valor = valor;
        this.data = data;
        this.tipo = tipo;
    }
}
