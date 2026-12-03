package model;

import java.util.List;
import java.util.Objects;

public class Regiao {
    private String nome;

    public Regiao() {
    }

    public Regiao(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome da região é obrigatório.");
        }
        this.nome = nome.trim();
    }

    public static List<Regiao> listarPadronizadas() {
        return List.of(
                new Regiao("Centro"),
                new Regiao("Zona Norte"),
                new Regiao("Zona Sul"),
                new Regiao("Zona Leste"),
                new Regiao("Zona Oeste")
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
        if (!(o instanceof Regiao regiao)) return false;
        return nome != null && regiao.nome != null && nome.equalsIgnoreCase(regiao.nome);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nome != null ? nome.toLowerCase() : null);
    }
}