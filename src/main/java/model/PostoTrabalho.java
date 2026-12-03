package model;

import java.util.ArrayList;
import java.util.List;

public class PostoTrabalho {
    private int id;
    private String titulo;
    private EmpresaContratante empresa;
    private Funcao funcaoExigida;
    private EscalaTrabalho escala;
    private Regiao regiao;
    private int quantidadeVagas;
    private double salarioMinimo;
    private double salarioMaximo;
    private String beneficios;
    private List<TipoDocumento> certificacoesObrigatorias;
    private StatusPosto status;
    private boolean excluido;
    private int vagasOcupadas;

    public PostoTrabalho() {
        this.certificacoesObrigatorias = new ArrayList<>();
        this.status = StatusPosto.ABERTO_VAGO;
    }

    public PostoTrabalho(int id, String titulo, EmpresaContratante empresa, Funcao funcaoExigida,
                         EscalaTrabalho escala, Regiao regiao, int quantidadeVagas,
                         double salarioMinimo, double salarioMaximo, String beneficios,
                         List<TipoDocumento> certificacoesObrigatorias) {
        if (id <= 0) {
            throw new IllegalArgumentException("O ID do posto deve ser numérico positivo.");
        }
        this.id = id;
        setTitulo(titulo);
        setEmpresa(empresa);
        setFuncaoExigida(funcaoExigida);
        setEscala(escala);
        setRegiao(regiao);
        setQuantidadeVagas(quantidadeVagas);
        setFaixaSalarial(salarioMinimo, salarioMaximo);
        setBeneficios(beneficios);
        setCertificacoesObrigatorias(certificacoesObrigatorias);
        this.vagasOcupadas = 0;
        this.excluido = false;
        this.status = StatusPosto.ABERTO_VAGO;
    }

    public int calcularVagasOcupadas() {
        return vagasOcupadas;
    }

    public void setVagasOcupadas(int vagasOcupadas) {
        if (vagasOcupadas < 0 || vagasOcupadas > quantidadeVagas) {
            throw new IllegalArgumentException("Quantidade de vagas ocupadas inválida.");
        }
        this.vagasOcupadas = vagasOcupadas;
        atualizarStatus();
    }

    public boolean temVagaLivre() {
        return !excluido && vagasOcupadas < quantidadeVagas;
    }

    public void atualizarStatus() {
        if (vagasOcupadas <= 0) {
            this.status = StatusPosto.ABERTO_VAGO;
        } else if (vagasOcupadas < quantidadeVagas) {
            this.status = StatusPosto.PARCIALMENTE_PREENCHIDO;
        } else {
            this.status = StatusPosto.PREENCHIDO;
        }
    }

    public List<String> validarRegrasCLT() {
        List<String> erros = new ArrayList<>();
        if (escala != null) {
            if (!escala.isCargaValidaCLT()) {
                erros.add("Carga horária semanal da escala excede o limite de 44 horas da CLT.");
            }
            if (!escala.isInterjornadaValidaCLT()) {
                erros.add("Intervalo interjornada inferior ao mínimo de 11 horas da CLT.");
            }
        }
        return erros;
    }

    public int getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new IllegalArgumentException("O título do posto de trabalho é obrigatório.");
        }
        this.titulo = titulo.trim();
    }

    public EmpresaContratante getEmpresa() {
        return empresa;
    }

    public void setEmpresa(EmpresaContratante empresa) {
        if (empresa == null || empresa.isExcluida()) {
            throw new IllegalArgumentException("Selecione uma empresa contratante ativa válida.");
        }
        this.empresa = empresa;
    }

    public Funcao getFuncaoExigida() {
        return funcaoExigida;
    }

    public void setFuncaoExigida(Funcao funcaoExigida) {
        if (funcaoExigida == null) {
            throw new IllegalArgumentException("A função/cargo exigido é obrigatória.");
        }
        this.funcaoExigida = funcaoExigida;
    }

    public EscalaTrabalho getEscala() {
        return escala;
    }

    public void setEscala(EscalaTrabalho escala) {
        if (escala == null) {
            throw new IllegalArgumentException("A escala de trabalho é obrigatória.");
        }
        this.escala = escala;
    }

    public Regiao getRegiao() {
        return regiao;
    }

    public void setRegiao(Regiao regiao) {
        if (regiao == null) {
            throw new IllegalArgumentException("A região do posto é obrigatória.");
        }
        this.regiao = regiao;
    }

    public int getQuantidadeVagas() {
        return quantidadeVagas;
    }

    public void setQuantidadeVagas(int quantidadeVagas) {
        if (quantidadeVagas < 1 || quantidadeVagas > 99) {
            throw new IllegalArgumentException("A quantidade de vagas deve ser um número inteiro entre 1 e 99.");
        }
        if (quantidadeVagas < this.vagasOcupadas) {
            throw new IllegalArgumentException("A quantidade de vagas não pode ser inferior às vagas ocupadas (" + this.vagasOcupadas + ").");
        }
        this.quantidadeVagas = quantidadeVagas;
    }

    public double getSalarioMinimo() {
        return salarioMinimo;
    }

    public double getSalarioMaximo() {
        return salarioMaximo;
    }

    public void setFaixaSalarial(double salarioMinimo, double salarioMaximo) {
        if (salarioMinimo <= 0 || salarioMaximo <= 0) {
            throw new IllegalArgumentException("Os valores da faixa salarial devem ser positivos (maiores que zero).");
        }
        if (salarioMinimo > salarioMaximo) {
            throw new IllegalArgumentException("O salário mínimo não pode ser maior que o salário máximo.");
        }
        this.salarioMinimo = salarioMinimo;
        this.salarioMaximo = salarioMaximo;
    }

    public String getBeneficios() {
        return beneficios;
    }

    public void setBeneficios(String beneficios) {
        this.beneficios = (beneficios != null) ? beneficios.trim() : "";
    }

    public List<TipoDocumento> getCertificacoesObrigatorias() {
        return (certificacoesObrigatorias == null) ? new ArrayList<>() : new ArrayList<>(certificacoesObrigatorias);
    }

    public void setCertificacoesObrigatorias(List<TipoDocumento> certificacoesObrigatorias) {
        this.certificacoesObrigatorias = new ArrayList<>();
        if (certificacoesObrigatorias != null) {
            for (TipoDocumento doc : certificacoesObrigatorias) {
                if (doc != null && doc.isCertificacaoAdicional() && !this.certificacoesObrigatorias.contains(doc)) {
                    this.certificacoesObrigatorias.add(doc);
                }
            }
        }
    }

    public StatusPosto getStatus() {
        return status;
    }

    public boolean isExcluido() {
        return excluido;
    }

    public void setExcluido(boolean excluido) {
        this.excluido = excluido;
    }
}