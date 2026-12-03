package view;

import controller.SessaoController;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class TelaLogin extends JFrame {
    private static final String CARD_PRIMEIRO_GESTOR = "PRIMEIRO_GESTOR";
    private static final String CARD_LOGIN = "LOGIN";

    private final SessaoController sessaoController;
    private final CardLayout cardLayout;
    private final JPanel painelCards;

    // Campos do Primeiro Gestor (R3.1.6)
    private JTextField txtPrimeiroNome;
    private JTextField txtPrimeiroLogin;
    private JPasswordField txtPrimeiraSenha;
    private JPasswordField txtConfirmarPrimeiraSenha;

    // Campos de Login (R3.1.3)
    private JTextField txtLogin;
    private JPasswordField txtSenha;

    public TelaLogin(SessaoController sessaoController, boolean verificarLockInicial) {
        this.sessaoController = sessaoController;
        this.cardLayout = new CardLayout();
        this.painelCards = new JPanel(cardLayout);

        configurarJanela();
        construirTelas();

        if (verificarLockInicial) {
            verificarLockEInicializar();
        } else {
            atualizarModoTela();
        }
    }

    private void configurarJanela() {
        setTitle("TERCEIRIZA - Acesso ao Sistema");
        setSize(480, 360);
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                sessaoController.liberarLockInstancia();
                dispose();
                System.exit(0);
            }
        });
    }

    private void verificarLockEInicializar() {
        if (!sessaoController.adquirirLockInstancia()) {
            int opcao = JOptionPane.showConfirmDialog(
                    this,
                    "Já existe uma instância do TERCEIRIZA em execução neste diretório de dados,\n"
                    + "ou o sistema foi encerrado de forma anormal anteriormente.\n\n"
                    + "Deseja remover o bloqueio remanescente e continuar?\n"
                    + "(Confirme APENAS se não houver outra janela do sistema aberta.)",
                    "Instância Ativa Detectada",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );
            if (opcao == JOptionPane.YES_OPTION) {
                sessaoController.forcarLiberacaoLock();
                if (!sessaoController.adquirirLockInstancia()) {
                    JOptionPane.showMessageDialog(this,
                            "Não foi possível adquirir o bloqueio de instância. O sistema será encerrado.",
                            "Erro de Inicialização", JOptionPane.ERROR_MESSAGE);
                    System.exit(1);
                }
            } else {
                System.exit(0);
            }
        }

        boolean backupRestaurado = sessaoController.inicializarDados();
        if (backupRestaurado) {
            JOptionPane.showMessageDialog(
                    this,
                    "Foi detectada inconsistência ou ausência em um documento de dados.\n"
                    + "A cópia de segurança (backup) mais recente foi restaurada automaticamente.",
                    "Recuperação de Dados",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }

        atualizarModoTela();
    }

    private void atualizarModoTela() {
        if (sessaoController.isPrimeiraExecucao()) {
            setTitle("TERCEIRIZA - Primeira Execução (Cadastro do Gestor)");
            cardLayout.show(painelCards, CARD_PRIMEIRO_GESTOR);
        } else {
            setTitle("TERCEIRIZA - Autenticação de Operador");
            cardLayout.show(painelCards, CARD_LOGIN);
            txtLogin.requestFocusInWindow();
        }
    }

    private void construirTelas() {
        painelCards.add(criarPainelPrimeiroGestor(), CARD_PRIMEIRO_GESTOR);
        painelCards.add(criarPainelLogin(), CARD_LOGIN);
        add(painelCards, BorderLayout.CENTER);
    }

    private JPanel criarPainelPrimeiroGestor() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTitulo = new JLabel("Primeiro Acesso - Cadastro do Gestor Operacional", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 14));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        painel.add(lblTitulo, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        painel.add(new JLabel("Nome Completo:"), gbc);
        gbc.gridx = 1;
        txtPrimeiroNome = new JTextField(20);
        painel.add(txtPrimeiroNome, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        painel.add(new JLabel("Login:"), gbc);
        gbc.gridx = 1;
        txtPrimeiroLogin = new JTextField(20);
        painel.add(txtPrimeiroLogin, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0;
        painel.add(new JLabel("Perfil:"), gbc);
        gbc.gridx = 1;
        JTextField txtPerfilFixo = new JTextField("Gestor Operacional (Obrigatório)");
        txtPerfilFixo.setEditable(false);
        painel.add(txtPerfilFixo, gbc);

        gbc.gridy = 4;
        gbc.gridx = 0;
        painel.add(new JLabel("Senha (mín. 6 caracteres):"), gbc);
        gbc.gridx = 1;
        txtPrimeiraSenha = new JPasswordField(20);
        painel.add(txtPrimeiraSenha, gbc);

        gbc.gridy = 5;
        gbc.gridx = 0;
        painel.add(new JLabel("Confirmar Senha:"), gbc);
        gbc.gridx = 1;
        txtConfirmarPrimeiraSenha = new JPasswordField(20);
        painel.add(txtConfirmarPrimeiraSenha, gbc);

        JButton btnCadastrarGestor = new JButton("Cadastrar Gestor e Prosseguir");
        gbc.gridy = 6;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 5, 5, 5);
        painel.add(btnCadastrarGestor, gbc);

        btnCadastrarGestor.addActionListener(e -> acaoCadastrarPrimeiroGestor());
        return painel;
    }

    private JPanel criarPainelLogin() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTitulo = new JLabel("TERCEIRIZA - Gestão de Pessoas", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 16));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        painel.add(lblTitulo, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        painel.add(new JLabel("Login:"), gbc);
        gbc.gridx = 1;
        txtLogin = new JTextField(20);
        painel.add(txtLogin, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        painel.add(new JLabel("Senha:"), gbc);
        gbc.gridx = 1;
        txtSenha = new JPasswordField(20);
        painel.add(txtSenha, gbc);

        JButton btnEntrar = new JButton("Entrar");
        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 5, 5, 5);
        painel.add(btnEntrar, gbc);

        getRootPane().setDefaultButton(btnEntrar);
        btnEntrar.addActionListener(e -> acaoAutenticar());
        return painel;
    }

    private void acaoCadastrarPrimeiroGestor() {
        try {
            String nome = txtPrimeiroNome.getText();
            String login = txtPrimeiroLogin.getText();
            String senha = new String(txtPrimeiraSenha.getPassword());
            String confirmacao = new String(txtConfirmarPrimeiraSenha.getPassword());

            sessaoController.cadastrarPrimeiroGestor(nome, login, senha, confirmacao);

            JOptionPane.showMessageDialog(
                    this,
                    "Primeiro Gestor Operacional cadastrado com sucesso!\nRealize a autenticação para acessar o sistema.",
                    "Cadastro Concluído",
                    JOptionPane.INFORMATION_MESSAGE
            );
            txtLogin.setText(login.trim());
            txtSenha.setText("");
            atualizarModoTela();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Dados Inválidos", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void acaoAutenticar() {
        String login = txtLogin.getText();
        String senha = new String(txtSenha.getPassword());

        if (sessaoController.autenticar(login, senha)) {
            TelaPrincipal principal = new TelaPrincipal(sessaoController);
            principal.setVisible(true);
            dispose();
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Credenciais inválidas. Verifique o login e a senha informados.",
                    "Erro de Autenticação",
                    JOptionPane.ERROR_MESSAGE
            );
            txtSenha.setText("");
            txtSenha.requestFocusInWindow();
        }
    }
}