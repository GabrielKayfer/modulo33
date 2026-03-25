package org.example.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "carro")
@SequenceGenerator(name = "carro_seq", sequenceName = "sq_carro", allocationSize = 1)
public class Carro {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "carro_seq")
    private Long id;

    @Column(nullable = false, length = 120)
    private String modelo;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "marca_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_carro_marca")
    )
    private Marca marca;

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "carro_acessorio",
            joinColumns = @JoinColumn(
                    name = "carro_id",
                    foreignKey = @ForeignKey(name = "fk_carro_acessorio_carro")
            ),
            inverseJoinColumns = @JoinColumn(
                    name = "acessorio_id",
                    foreignKey = @ForeignKey(name = "fk_carro_acessorio_acessorio")
            ),
            uniqueConstraints = @UniqueConstraint(
                    name = "uk_carro_acessorio",
                    columnNames = {"carro_id", "acessorio_id"}
            )
    )
    private Set<Acessorio> acessorios = new HashSet<>();

    public Carro() {
    }

    public Carro(String modelo, BigDecimal preco) {
        this.modelo = modelo;
        this.preco = preco;
    }

    public Long getId() {
        return id;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public void setPreco(BigDecimal preco) {
        this.preco = preco;
    }

    public Marca getMarca() {
        return marca;
    }

    public void setMarca(Marca marca) {
        this.marca = marca;
    }

    public Set<Acessorio> getAcessorios() {
        return acessorios;
    }

    public void adicionarAcessorio(Acessorio acessorio) {
        acessorios.add(acessorio);
        acessorio.getCarros().add(this);
    }

    public void removerAcessorio(Acessorio acessorio) {
        acessorios.remove(acessorio);
        acessorio.getCarros().remove(this);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Carro carro)) {
            return false;
        }
        return id != null && Objects.equals(id, carro.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
