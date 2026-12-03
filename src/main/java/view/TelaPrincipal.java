package view;

import controller.PostoController;
import controller.SessaoController;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import model.Operador;

public class TelaPrincipal extends JFrame {
    private final SessaoController sessaoController;

    public TelaPrincipal(SessaoController sessaoController) {
        this.sessaoController = sessaoController;
        configurarJanela();
        configurarMenuComPermissoes();
        construirConteudoInicial();
    }

    private void configurarJanela() {
        Operador op = sessaoController.getOperadorAutenticado();
        setTitle("TERCEIRIZA - Sistema de Gestão de Pessoas | Operador: "
                + op.getNomeCompleto() + " (" + op.getPerfil().getDescricao() + ")");
        setSize(1280, 720);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                sessaoController.encerrarSessao();
                sessaoController.liberarLockInstancia();
                dispose();
                System.exit(0);
            }
        });
    }

    private void configurarMenuComPermissoes() {
        JMenuBar menuBar = new JMenuBar();

        // Menu Cadastros
        JMenu menuCadastros = new JMenu("Cadastros");
        JMenuItem itemEmpresas = new JMenuItem("Empresas Contratantes");
        JMenuItem itemPostos = new JMenuItem("Postos de Trabalho");
        JMenuItem itemColaboradores = new JMenuItem("Colaboradores e Talentos");
        JMenuItem itemDocumentos = new JMenuItem("Documentos e ASO");

        itemEmpresas.setEnabled(sessaoController.verificarPermissao("GERENCIAR_EMPRESAS_POSTOS"));
        itemPostos.setEnabled(sessaoController.verificarPermissao("GERENCIAR_EMPRESAS_POSTOS"));
        itemColaboradores.setEnabled(sessaoController.verificarPermissao("CONSULTAR_COLABORADOR"));
        itemDocumentos.setEnabled(sessaoController.verificarPermissao("CONSULTAR_DOCUMENTOS"));

        itemEmpresas.addActionListener(e -> exibirEmConstrucao("Módulo de Empresas Contratantes (UC07)"));

        // AQUI ESTÁ A CONEXÃO COM A TELA DE POSTOS (MÓDULO 2):
        itemPostos.addActionListener(e -> {
            PostoController postoController = new PostoController(sessaoController.getRepositorio(), sessaoController);
            TelaPostos dialog = new TelaPostos(this, postoController);
            dialog.setVisible(true);
        });

        itemColaboradores.addActionListener(e -> exibirEmConstrucao("Módulo de Colaboradores (UC03)"));
        itemDocumentos.addActionListener(e -> exibirEmConstrucao("Módulo de Conformidade Documental e ASO (UC05)"));

        menuCadastros.add(itemEmpresas);
        menuCadastros.add(itemPostos);
        menuCadastros.addSeparator();
        menuCadastros.add(itemColaboradores);
        menuCadastros.add(itemDocumentos);

        // Menu Operações
        JMenu menuOperacoes = new JMenu("Operações");
        JMenuItem itemTriagem = new JMenuItem("Triagem e Motor de Matching");
        JMenuItem itemAlocacao = new JMenuItem("Alocar / Encerrar Alocação");
        JMenuItem itemSubstituicao = new JMenuItem("Ocorrências e Substituição Emergencial");

        itemTriagem.setEnabled(sessaoController.verificarPermissao("EXECUTAR_TRIAGEM"));
        itemAlocacao.setEnabled(sessaoController.verificarPermissao("ALOCAR_COLABORADOR"));
        itemSubstituicao.setEnabled(sessaoController.verificarPermissao("REGISTRAR_OCORRENCIA"));

        itemTriagem.addActionListener(e -> exibirEmConstrucao("Módulo de Triagem e Matching (UC04)"));
        itemAlocacao.addActionListener(e -> exibirEmConstrucao("Módulo de Alocação e Regras CLT (UC06 / UC08)"));
        itemSubstituicao.addActionListener(e -> exibirEmConstrucao("Módulo de Substituição Emergencial (UC09)"));

        menuOperacoes.add(itemTriagem);
        menuOperacoes.add(itemAlocacao);
        menuOperacoes.add(itemSubstituicao);

        // Menu Relatórios
        JMenu menuRelatorios = new JMenu("Relatórios");
        JMenuItem itemGerarRelatorios = new JMenuItem("Exportar Relatórios (CSV / TXT)");
        itemGerarRelatorios.setEnabled(sessaoController.verificarPermissao("GERAR_RELATORIOS"));
        itemGerarRelatorios.addActionListener(e -> exibirEmConstrucao("Módulo de Relatórios em Disco (UC10)"));
        menuRelatorios.add(itemGerarRelatorios);

        // Menu Administração e Sessão
        JMenu menuSistema = new JMenu("Sistema");
        JMenuItem itemOperadores = new JMenuItem("Gerenciar Operadores");
        JMenuItem itemSair = new JMenuItem("Sair (Encerrar Sessão)");

        boolean podeGerenciarOperadores = sessaoController.verificarPermissao("GERENCIAR_OPERADORES");
        itemOperadores.setEnabled(podeGerenciarOperadores);
        itemOperadores.setVisible(podeGerenciarOperadores);

        itemOperadores.addActionListener(e -> {
            TelaGerenciarOperadores dialog = new TelaGerenciarOperadores(this, sessaoController);
            dialog.setVisible(true);
        });

        itemSair.addActionListener(e -> {
            sessaoController.encerrarSessao();
            dispose();
            TelaLogin telaLogin = new TelaLogin(sessaoController, false);
            telaLogin.setVisible(true);
        });

        menuSistema.add(itemOperadores);
        if (podeGerenciarOperadores) {
            menuSistema.addSeparator();
        }
        menuSistema.add(itemSair);

        menuBar.add(menuCadastros);
        menuBar.add(menuOperacoes);
        menuBar.add(menuRelatorios);
        menuBar.add(menuSistema);
        setJMenuBar(menuBar);
    }

    private void construirConteudoInicial() {
        Operador op = sessaoController.getOperadorAutenticado();
        JPanel painelCentral = new JPanel(new BorderLayout());
        painelCentral.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel lblBoasVindas = new JLabel(
                "<html><center><h1>Bem-vindo ao TERCEIRIZA</h1>"
                + "<p>Operador autenticado: <b>" + op.getNomeCompleto() + "</b> (" + op.getPerfil().getDescricao() + ")</p>"
                + "<p>Utilize a barra de menus superior para navegar pelos módulos disponíveis ao seu perfil.</p></center></html>",
                SwingConstants.CENTER
        );
        lblBoasVindas.setFont(new Font("SansSerif", Font.PLAIN, 14));
        painelCentral.add(lblBoasVindas, BorderLayout.CENTER);
        add(painelCentral, BorderLayout.CENTER);
    }

    private void exibirEmConstrucao(String modulo) {
        JOptionPane.showMessageDialog(this,
                modulo + "\nSerá conectado nas próximas tasks!",
                "Módulo Disponível no Menu",
                JOptionPane.INFORMATION_MESSAGE);
    }
}