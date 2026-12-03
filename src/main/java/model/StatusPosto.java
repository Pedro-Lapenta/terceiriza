package model;

public enum StatusPosto {
    ABERTO_VAGO("Aberto / Vago"),
    PARCIALMENTE_PREENCHIDO("Parcialmente Preenchido"),
    PREENCHIDO("Preenchido");

    private final String descricao;

    StatusPosto(String descricao) {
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