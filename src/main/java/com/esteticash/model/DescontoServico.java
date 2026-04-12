package com.esteticash.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "descontos_servico")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DescontoServico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "servico_id", nullable = false)
    private Servico servico;

    private Integer qtdSessoes;

    @Column(precision = 5, scale = 2)
    private BigDecimal percentualDesconto;
}