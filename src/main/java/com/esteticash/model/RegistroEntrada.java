package com.esteticash.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "registros_entrada")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RegistroEntrada {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "servico_id")
    private Servico servico;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "forma_pagamento_id")
    private FormaPagamento formaPagamento;

    private Integer qtdSessoes;

    @Column(precision = 5, scale = 2)
    private BigDecimal percentualDesconto;

    @Column(precision = 10, scale = 2)
    private BigDecimal valorTotal;

    private LocalDate data;
    private boolean notaFiscalEmitida;
    private boolean primeiraSessaoRealizada;

    @OneToMany(mappedBy = "entrada", cascade = CascadeType.ALL)
    private List<RegistroPresenca> presencas = new ArrayList<>();

    @Column(updatable = false)
    private LocalDateTime criadoEm;

    @PrePersist
    void prePersist() {
        criadoEm = LocalDateTime.now();
    }
}
