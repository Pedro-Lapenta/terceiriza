package model;

public enum Turno {
    DIURNO("Diurno"),
    NOTURNO("Noturno"),
    AMBOS("Ambos");

    private final String descricao;

    Turno(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}