package br.com.ifba.gasto.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import infrastructure.entity.PersistenceEntity;
import br.com.ifba.usuario.entity.Usuario;
import br.com.ifba.categoria.entity.Categoria;
import br.com.ifba.conta.entity.Conta;
import br.com.ifba.etiqueta.entity.Etiqueta;
import br.com.ifba.pagamento.entity.FormaPagamento;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/** Uma despesa do usuário (RF01). */
@Entity
@Table(name = "gasto")
@Getter
@Setter
@NoArgsConstructor
public class Gasto extends PersistenceEntity {
    @Column(nullable = false)
    private String descricao;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;

    @Column(name = "data_gasto", nullable = false)
    private LocalDate data;

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @ManyToOne(optional = false)
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    @ManyToOne
    @JoinColumn(name = "conta_id")
    private Conta conta;

    @ManyToOne
    @JoinColumn(name = "forma_pagamento_id")
    private FormaPagamento formaPagamento;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "gasto_etiqueta",
            joinColumns = @JoinColumn(name = "gasto_id"),
            inverseJoinColumns = @JoinColumn(name = "etiqueta_id"))
    private Set<Etiqueta> etiquetas = new HashSet<>();
}
