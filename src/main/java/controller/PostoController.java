package controller;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import model.EmpresaContratante;
import model.EscalaTrabalho;
import model.Funcao;
import model.PostoTrabalho;
import model.Regiao;
import model.StatusPosto;
import model.TipoDocumento;
import repository.RepositorioDadosJSON;

public class PostoController {
    private final RepositorioDadosJSON repositorio;
    private final SessaoController sessaoController;

    public PostoController(RepositorioDadosJSON repositorio, SessaoController sessaoController) {
        this.repositorio = repositorio;
        this.sessaoController = sessaoController;
    }

    public int gerarProximoIdSequencialPosto() {
        int maiorId = 0;
        for (PostoTrabalho p : repositorio.listarTodosPostos()) {
            if (p.getId() > maiorId) {
                maiorId = p.getId();
            }
        }
        return maiorId + 1;
    }

    public PostoTrabalho cadastrarPosto(String titulo, EmpresaContratante empresa, Funcao funcao,
                                        EscalaTrabalho escala, Regiao regiao, int vagas,
                                        double salarioMinimo, double salarioMaximo,
                                        String beneficios, List<TipoDocumento> certificacoes) {
        sessaoController.exigirPermissao("GERENCIAR_EMPRESAS_POSTOS");

        int novoId = gerarProximoIdSequencialPosto();
        PostoTrabalho novoPosto = new PostoTrabalho(
                novoId, titulo, empresa, funcao, escala, regiao,
                vagas, salarioMinimo, salarioMaximo, beneficios, certificacoes
        );

        List<PostoTrabalho> lista = repositorio.listarTodosPostos();
        lista.add(novoPosto);
        repositorio.salvarListaPostos(lista);
        return novoPosto;
    }

    public void alterarPosto(int idPosto, String titulo, EmpresaContratante empresa, Funcao funcao,
                             EscalaTrabalho escala, Regiao regiao, int vagas,
                             double salarioMinimo, double salarioMaximo,
                             String beneficios, List<TipoDocumento> certificacoes) {
        sessaoController.exigirPermissao("GERENCIAR_EMPRESAS_POSTOS");

        List<PostoTrabalho> lista = repositorio.listarTodosPostos();
        PostoTrabalho alvo = null;
        for (PostoTrabalho p : lista) {
            if (p.getId() == idPosto && !p.isExcluido()) {
                alvo = p;
                break;
            }
        }
        if (alvo == null) {
            throw new IllegalArgumentException("Posto de trabalho não encontrado.");
        }

        boolean comAlocacaoAtiva = repositorio.possuiAlocacaoAtivaNoPosto(idPosto);
        if (comAlocacaoAtiva) {
            // R3.1.31: Bloqueia edição de escala, função, região e certificações se houver alocação ativa
            if (!alvo.getEscala().equals(escala)
                    || !alvo.getFuncaoExigida().equals(funcao)
                    || !alvo.getRegiao().equals(regiao)
                    || !mesmasCertificacoes(alvo.getCertificacoesObrigatorias(), certificacoes)) {
                throw new IllegalArgumentException(
                        "Posto com alocação ativa: não é permitido alterar escala, função, região ou certificações."
                );
            }
            if (vagas < alvo.calcularVagasOcupadas()) {
                throw new IllegalArgumentException(
                        "A quantidade de vagas não pode ser reduzida abaixo das vagas ocupadas ("
                        + alvo.calcularVagasOcupadas() + ")."
                );
            }
        }

        alvo.setTitulo(titulo);
        alvo.setEmpresa(empresa);
        if (!comAlocacaoAtiva) {
            alvo.setFuncaoExigida(funcao);
            alvo.setEscala(escala);
            alvo.setRegiao(regiao);
            alvo.setCertificacoesObrigatorias(certificacoes);
        }
        alvo.setQuantidadeVagas(vagas);
        alvo.setFaixaSalarial(salarioMinimo, salarioMaximo);
        alvo.setBeneficios(beneficios);
        alvo.atualizarStatus();

        repositorio.salvarListaPostos(lista);
    }

    private boolean mesmasCertificacoes(List<TipoDocumento> atuais, List<TipoDocumento> novas) {
        List<TipoDocumento> a = (atuais == null) ? List.of() : atuais;
        List<TipoDocumento> b = (novas == null) ? List.of() : novas;
        return a.size() == b.size() && a.containsAll(b);
    }

    public void excluirPosto(int idPosto) {
        sessaoController.exigirPermissao("GERENCIAR_EMPRESAS_POSTOS");

        List<PostoTrabalho> lista = repositorio.listarTodosPostos();
        PostoTrabalho alvo = null;
        for (PostoTrabalho p : lista) {
            if (p.getId() == idPosto && !p.isExcluido()) {
                alvo = p;
                break;
            }
        }
        if (alvo == null) {
            throw new IllegalArgumentException("Posto de trabalho não encontrado.");
        }

        // R3.1.31: Bloqueia exclusão se houver alocação ativa ou ocorrência aberta
        if (repositorio.possuiAlocacaoAtivaNoPosto(idPosto)) {
            throw new IllegalArgumentException("Exclusão bloqueada: o posto possui alocação ativa.");
        }
        if (repositorio.possuiOcorrenciaAbertaNoPosto(idPosto)) {
            throw new IllegalArgumentException("Exclusão bloqueada: o posto possui ocorrência aberta.");
        }

        alvo.setExcluido(true);
        repositorio.salvarListaPostos(lista);
    }

    public boolean possuiAlocacaoAtiva(int idPosto) {
        return repositorio.possuiAlocacaoAtivaNoPosto(idPosto);
    }

    public PostoTrabalho buscarPostoPorId(int idPosto) {
        PostoTrabalho p = repositorio.buscarPostoPorId(idPosto);
        return (p != null && !p.isExcluido()) ? p : null;
    }

    public List<PostoTrabalho> listarPostosAtivos() {
        return repositorio.listarTodosPostos().stream()
                .filter(p -> !p.isExcluido())
                .collect(Collectors.toList());
    }

    public List<PostoTrabalho> pesquisarPostos(String termoTexto, StatusPosto statusFiltro) {
        String termo = (termoTexto == null) ? "" : termoTexto.trim().toLowerCase();
        return repositorio.listarTodosPostos().stream()
                .filter(p -> !p.isExcluido())
                .filter(p -> statusFiltro == null || p.getStatus() == statusFiltro)
                .filter(p -> {
                    if (termo.isEmpty()) return true;
                    boolean bateTitulo = p.getTitulo() != null && p.getTitulo().toLowerCase().contains(termo);
                    boolean bateEmpresa = p.getEmpresa() != null
                            && p.getEmpresa().getRazaoSocial().toLowerCase().contains(termo);
                    boolean bateStatus = p.getStatus() != null
                            && p.getStatus().getDescricao().toLowerCase().contains(termo);
                    return bateTitulo || bateEmpresa || bateStatus;
                })
                .collect(Collectors.toList());
    }

    public List<EmpresaContratante> listarEmpresasAtivas() {
        return repositorio.listarEmpresas().stream()
                .filter(e -> !e.isExcluida())
                .collect(Collectors.toList());
    }

    public EmpresaContratante cadastrarEmpresaRapida(String razaoSocial, String cnpj, String telefone, String endereco) {
        sessaoController.exigirPermissao("GERENCIAR_EMPRESAS_POSTOS");
        String cnpjLimpo = EmpresaContratante.normalizarCnpj(cnpj);
        for (EmpresaContratante e : repositorio.listarEmpresas()) {
            if (!e.isExcluida() && EmpresaContratante.normalizarCnpj(e.getCnpj()).equals(cnpjLimpo)) {
                throw new IllegalArgumentException("Já existe uma empresa cadastrada com este CNPJ.");
            }
        }
        EmpresaContratante nova = new EmpresaContratante(razaoSocial, cnpj, telefone, endereco);
        List<EmpresaContratante> lista = repositorio.listarEmpresas();
        lista.add(nova);
        repositorio.salvarListaEmpresas(lista);
        return nova;
    }
}