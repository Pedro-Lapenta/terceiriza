package model;

import java.util.List;
import java.util.Objects;

public class Funcao {
    private String nome;

    public Funcao() {
    }

    public Funcao(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome da função é obrigatório.");
        }
        this.nome = nome.trim();
    }

    public static List<Funcao> listarPadronizadas() {
        return List.of(
                new Funcao("Porteiro"),
                new Funcao("Limpeza"),
                new Funcao("Vigilante"),
                new Funcao("Eletricista predial")
        );
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    @Override
    public String toString() {
        return nome;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Funcao funcao)) return false;
        return nome != null && funcao.nome != null && nome.equalsIgnoreCase(funcao.nome);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nome != null ? nome.toLowerCase() : null);
    }
}