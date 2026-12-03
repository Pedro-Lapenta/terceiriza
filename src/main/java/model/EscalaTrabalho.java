package model;

import java.util.List;
import java.util.Objects;

public class EscalaTrabalho {
    private String nome;
    private Turno turno;
    private String horarioReferencia;
    private double jornadaHoras;
    private double cargaSemanalHoras;
    private double interjornadaHoras;

    public EscalaTrabalho() {
    }

    public EscalaTrabalho(String nome, Turno turno, String horarioReferencia,
                          double jornadaHoras, double cargaSemanalHoras, double interjornadaHoras) {
        this.nome = nome;
        this.turno = turno;
        this.horarioReferencia = horarioReferencia;
        this.jornadaHoras = jornadaHoras;
        this.cargaSemanalHoras = cargaSemanalHoras;
        this.interjornadaHoras = interjornadaHoras;
    }

    public static List<EscalaTrabalho> listarPadronizadas() {
        return List.of(
                new EscalaTrabalho("12x36 Diurno", Turno.DIURNO, "07:00 às 19:00", 12.0, 42.0, 36.0),
                new EscalaTrabalho("12x36 Noturno", Turno.NOTURNO, "19:00 às 07:00", 12.0, 42.0, 36.0),
                new EscalaTrabalho("Comercial 44h 5x2", Turno.DIURNO, "08:00 às 17:48", 8.8, 44.0, 14.2),
                new EscalaTrabalho("Comercial 44h 6x1", Turno.DIURNO, "08:00 às 16:20", 7.33, 44.0, 15.67)
        );
    }

    public boolean isCargaValidaCLT() {
        return cargaSemanalHoras <= 44.0;
    }

    public boolean isInterjornadaValidaCLT() {
        return interjornadaHoras >= 11.0;
    }

    public boolean isTurnoCompativel(Turno disp) {
        if (disp == null || turno == null) {
            return false;
        }
        return disp == Turno.AMBOS || disp == turno;
    }

    public String getNome() {
        return nome;
    }

    public Turno getTurno() {
        return turno;
    }

    public String getHorarioReferencia() {
        return horarioReferencia;
    }

    public double getJornadaHoras() {
        return jornadaHoras;
    }

    public double getCargaSemanalHoras() {
        return cargaSemanalHoras;
    }

    public double getInterjornadaHoras() {
        return interjornadaHoras;
    }

    @Override
    public String toString() {
        return nome + " (" + horarioReferencia + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EscalaTrabalho that)) return false;
        return nome != null && that.nome != null && nome.equalsIgnoreCase(that.nome);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nome != null ? nome.toLowerCase() : null);
    }
}