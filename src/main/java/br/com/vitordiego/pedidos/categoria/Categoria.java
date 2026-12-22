package br.com.vitordiego.pedidos.categoria;

import jakarta.persistence.*;

@Entity
@Table(name = "categorias")
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE,
            generator = "categoria_seq")
    @SequenceGenerator(name = "categoria_seq",
            sequenceName = "categoria_seq",
            allocationSize = 1)
    private Long id;

    @Column(nullable = false)
    private String nome;

    protected Categoria() {
    }

    public Categoria(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException(
                    "Nome da categoria é obrigatório");
        }

        this.nome = nome;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    @Override
    public String toString() {
        return nome;
    }
}