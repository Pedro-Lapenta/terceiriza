package model;

import java.util.Set;

public enum PerfilOperador {
    ANALISTA_RH("Analista de RH", Set.of(
            "GERENCIAR_EMPRESAS_POSTOS",
            "EDITAR_COLABORADOR",
            "CONSULTAR_COLABORADOR",
            "GERENCIAR_DOCUMENTOS",
            "CONSULTAR_DOCUMENTOS",
            "EXECUTAR_TRIAGEM",
            "CONSULTAR_PAINEL",
            "GERAR_RELATORIOS"
    )),
    GESTOR_OPERACIONAL("Gestor Operacional", Set.of(
            "GERENCIAR_OPERADORES",
            "GERENCIAR_EMPRESAS_POSTOS",
            "CONSULTAR_COLABORADOR",
            "CONSULTAR_DOCUMENTOS",
            "EXECUTAR_TRIAGEM",
            "ALOCAR_COLABORADOR",
            "REGISTRAR_OCORRENCIA",
            "CONSULTAR_PAINEL",
            "GERAR_RELATORIOS"
    ));

    private final String descricao;
    private final Set<String> permissoes;

    PerfilOperador(String descricao, Set<String> permissoes) {
        this.descricao = descricao;
        this.permissoes = permissoes;
    }

    public boolean possuiPermissao(String funcionalidade) {
        return funcionalidade != null && permissoes.contains(funcionalidade);
    }

    public String getDescricao() {
        return descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}