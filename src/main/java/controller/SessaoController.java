package controller;

import java.util.List;
import model.Operador;
import model.PerfilOperador;
import repository.RepositorioDadosJSON;

public class SessaoController {
    private final RepositorioDadosJSON repositorio;
    private Operador operadorAutenticado;

    public SessaoController(RepositorioDadosJSON repositorio) {
        this.repositorio = repositorio;
    }

    public boolean adquirirLockInstancia() {
        return repositorio.adquirirLockInstancia();
    }

    public void forcarLiberacaoLock() {
        repositorio.forcarLiberacaoLock();
    }

    public void liberarLockInstancia() {
        repositorio.liberarLockInstancia();
    }

    public boolean inicializarDados() {
        boolean backupRestaurado = repositorio.restaurarBackupSeCorrompido();
        repositorio.carregarTodosDados();
        return backupRestaurado;
    }

    public boolean isPrimeiraExecucao() {
        return repositorio.contarOperadores() == 0;
    }

    public void cadastrarPrimeiroGestor(String nomeCompleto, String login, String senha, String confirmacaoSenha) {
        if (!isPrimeiraExecucao()) {
            throw new IllegalStateException("Já existem operadores cadastrados no sistema.");
        }
        if (senha == null || !senha.equals(confirmacaoSenha)) {
            throw new IllegalArgumentException("A senha e a confirmação de senha não coincidem.");
        }
        Operador primeiroGestor = new Operador(nomeCompleto, login, senha, PerfilOperador.GESTOR_OPERACIONAL);
        List<Operador> lista = repositorio.listarOperadores();
        lista.add(primeiroGestor);
        repositorio.salvarListaOperadores(lista);
    }

    public boolean autenticar(String login, String senha) {
        if (login == null || senha == null) {
            return false;
        }
        Operador op = repositorio.buscarOperadorPorLogin(login);
        if (op != null && op.validarSenha(senha)) {
            this.operadorAutenticado = op;
            return true;
        }
        return false;
    }

    public boolean verificarPermissao(String funcionalidade) {
        if (operadorAutenticado == null || operadorAutenticado.getPerfil() == null) {
            return false;
        }
        return operadorAutenticado.getPerfil().possuiPermissao(funcionalidade);
    }

    public void exigirPermissao(String funcionalidade) {
        if (!verificarPermissao(funcionalidade)) {
            throw new SecurityException("Acesso negado: seu perfil não possui permissão para esta operação.");
        }
    }

    public void encerrarSessao() {
        this.operadorAutenticado = null;
    }

    public Operador getOperadorAutenticado() {
        return operadorAutenticado;
    }
    
    public RepositorioDadosJSON getRepositorio() {
        return repositorio;
    }

    public List<Operador> listarOperadores() {
        exigirPermissao("GERENCIAR_OPERADORES");
        return repositorio.listarOperadores();
    }

    public void cadastrarOperador(String nomeCompleto, String login, String senha, PerfilOperador perfil) {
        exigirPermissao("GERENCIAR_OPERADORES");
        if (repositorio.buscarOperadorPorLogin(login) != null) {
            throw new IllegalArgumentException("Já existe um operador cadastrado com o login '" + login.trim() + "'.");
        }
        Operador novo = new Operador(nomeCompleto, login, senha, perfil);
        List<Operador> lista = repositorio.listarOperadores();
        lista.add(novo);
        repositorio.salvarListaOperadores(lista);
    }

    public void alterarOperador(String loginOriginal, String novoNome, String novoLogin,
                                PerfilOperador novoPerfil, String novaSenhaOpcional) {
        exigirPermissao("GERENCIAR_OPERADORES");
        List<Operador> lista = repositorio.listarOperadores();
        Operador alvo = null;
        for (Operador op : lista) {
            if (op.getLogin().equalsIgnoreCase(loginOriginal)) {
                alvo = op;
                break;
            }
        }
        if (alvo == null) {
            throw new IllegalArgumentException("Operador não encontrado para alteração.");
        }

        String loginLimpo = (novoLogin != null) ? novoLogin.trim() : "";
        if (!alvo.getLogin().equalsIgnoreCase(loginLimpo)
                && repositorio.buscarOperadorPorLogin(loginLimpo) != null) {
            throw new IllegalArgumentException("Já existe outro operador utilizando o login '" + loginLimpo + "'.");
        }

        // Impede rebaixar o perfil do último Gestor Operacional (R3.1.12)
        if (alvo.getPerfil() == PerfilOperador.GESTOR_OPERACIONAL
                && novoPerfil != PerfilOperador.GESTOR_OPERACIONAL
                && contarGestoresOperacionais(lista) <= 1) {
            throw new IllegalArgumentException("Não é possível alterar o perfil do último Gestor Operacional do sistema.");
        }

        alvo.setNomeCompleto(novoNome);
        alvo.setLogin(loginLimpo);
        alvo.setPerfil(novoPerfil);

        if (novaSenhaOpcional != null && !novaSenhaOpcional.isEmpty()) {
            alvo.definirNovaSenha(novaSenhaOpcional);
        }

        repositorio.salvarListaOperadores(lista);
    }

    public void excluirOperador(String loginAlvo) {
        exigirPermissao("GERENCIAR_OPERADORES");
        if (operadorAutenticado != null && operadorAutenticado.getLogin().equalsIgnoreCase(loginAlvo)) {
            throw new IllegalArgumentException("Não é permitido excluir o próprio operador autenticado na sessão.");
        }

        List<Operador> lista = repositorio.listarOperadores();
        Operador alvo = null;
        for (Operador op : lista) {
            if (op.getLogin().equalsIgnoreCase(loginAlvo)) {
                alvo = op;
                break;
            }
        }
        if (alvo == null) {
            throw new IllegalArgumentException("Operador não encontrado.");
        }

        if (alvo.getPerfil() == PerfilOperador.GESTOR_OPERACIONAL && contarGestoresOperacionais(lista) <= 1) {
            throw new IllegalArgumentException("Não é permitido excluir o último Gestor Operacional do sistema.");
        }

        lista.remove(alvo);
        repositorio.salvarListaOperadores(lista);
    }

    private long contarGestoresOperacionais(List<Operador> lista) {
        return lista.stream()
                .filter(op -> op.isAtivo() && op.getPerfil() == PerfilOperador.GESTOR_OPERACIONAL)
                .count();
    }
}