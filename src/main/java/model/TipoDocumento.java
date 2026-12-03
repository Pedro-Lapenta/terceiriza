package model;

import java.util.List;

public enum TipoDocumento {
    ASO("ASO", false),
    NR10("NR-10", true),
    NR35("NR-35", true),
    CNH("CNH", true);

    private final String codigo;
    private final boolean certificacaoAdicional;

    TipoDocumento(String codigo, boolean certificacaoAdicional) {
        this.codigo = codigo;
        this.certificacaoAdicional = certificacaoAdicional;
    }

    public String getCodigo() {
        return codigo;
    }

    public boolean isCertificacaoAdicional() {
        return certificacaoAdicional;
    }

    public static List<TipoDocumento> listarCertificacoesAdicionais() {
        return List.of(NR10, NR35, CNH);
    }

    @Override
    public String toString() {
        return codigo;
    }
}