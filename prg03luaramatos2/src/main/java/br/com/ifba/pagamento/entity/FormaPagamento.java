package br.com.ifba.pagamento.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import infrastructure.entity.PersistenceEntity;

@Entity
@Table(name = "forma_pagamento")
@Getter
@NoArgsConstructor
public class FormaPagamento extends PersistenceEntity {
    @Column(nullable = false)
    private String nome;

    public FormaPagamento(String nome) {
        this.nome = nome;
    }

    @Override
    public String toString() {
        return nome;
    }
}
