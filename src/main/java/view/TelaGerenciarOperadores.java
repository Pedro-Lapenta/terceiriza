package view;

import controller.SessaoController;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import model.Operador;
import model.PerfilOperador;

public class TelaGerenciarOperadores extends JDialog {
    private final SessaoController sessaoController;

    private JTextField txtNome;
    private JTextField txtLogin;
    private JComboBox<PerfilOperador> cbPerfil;
    private JPasswordField txtSenha;

    private JTable tabelaOperadores;
    private DefaultTableModel tableModel;
    private String loginSelecionadoEdicao;

    public TelaGerenciarOperadores(Frame owner, SessaoController sessaoController) {
        super(owner, "Gerenciamento de Operadores", true);
        this.sessaoController = sessaoController;
        this.loginSelecionadoEdicao = null;

        setSize(720, 480);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(10, 10));

        add(criarPainelFormulario(), BorderLayout.NORTH);
        add(criarPainelTabela(), BorderLayout.CENTER);
        add(criarPainelBotoesInferiores(), BorderLayout.SOUTH);

        carregarTabela();
    }

    private JPanel criarPainelFormulario() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(BorderFactory.createTitledBorder("Dados do Operador"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridy = 0;
        gbc.gridx = 0;
        painel.add(new JLabel("Nome Completo:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        txtNome = new JTextField(20);
        painel.add(txtNome, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        painel.add(new JLabel("Login:"), gbc);
        gbc.gridx = 3;
        gbc.weightx = 0.7;
        txtLogin = new JTextField(15);
        painel.add(txtLogin, gbc);

        gbc.gridy = 1;
        gbc.gridx = 0;
        gbc.weightx = 0;
        painel.add(new JLabel("Perfil:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        cbPerfil = new JComboBox<>(PerfilOperador.values());
        painel.add(cbPerfil, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        painel.add(new JLabel("Senha (mín. 6):"), gbc);
        gbc.gridx = 3;
        gbc.weightx = 0.7;
        txtSenha = new JPasswordField(15);
        txtSenha.setToolTipText("Na alteração, deixe em branco para manter a senha atual.");
        painel.add(txtSenha, gbc);

        JPanel painelAcoesForm = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnNovo = new JButton("Limpar / Novo");
        JButton btnSalvar = new JButton("Salvar Operador");
        painelAcoesForm.add(btnNovo);
        painelAcoesForm.add(btnSalvar);

        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.gridwidth = 4;
        painel.add(painelAcoesForm, gbc);

        btnNovo.addActionListener(e -> limparFormulario());
        btnSalvar.addActionListener(e -> acaoSalvar());

        return painel;
    }

    private JScrollPane criarPainelTabela() {
        tableModel = new DefaultTableModel(new String[]{"Nome Completo", "Login", "Perfil"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelaOperadores = new JTable(tableModel);
        tabelaOperadores.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelaOperadores.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                preencherFormularioComSelecao();
            }
        });
        return new JScrollPane(tabelaOperadores);
    }

    private JPanel criarPainelBotoesInferiores() {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnExcluir = new JButton("Excluir Selecionado");
        JButton btnFechar = new JButton("Fechar");
        painel.add(btnExcluir);
        painel.add(btnFechar);

        btnExcluir.addActionListener(e -> acaoExcluir());
        btnFechar.addActionListener(e -> dispose());
        return painel;
    }

    private void carregarTabela() {
        tableModel.setRowCount(0);
        List<Operador> operadores = sessaoController.listarOperadores();
        for (Operador op : operadores) {
            tableModel.addRow(new Object[]{
                op.getNomeCompleto(),
                op.getLogin(),
                op.getPerfil().getDescricao()
            });
        }
    }

    private void preencherFormularioComSelecao() {
        int row = tabelaOperadores.getSelectedRow();
        if (row < 0) {
            return;
        }
        String login = (String) tableModel.getValueAt(row, 1);
        for (Operador op : sessaoController.listarOperadores()) {
            if (op.getLogin().equalsIgnoreCase(login)) {
                this.loginSelecionadoEdicao = op.getLogin();
                txtNome.setText(op.getNomeCompleto());
                txtLogin.setText(op.getLogin());
                cbPerfil.setSelectedItem(op.getPerfil());
                txtSenha.setText("");
                break;
            }
        }
    }

    private void limparFormulario() {
        loginSelecionadoEdicao = null;
        txtNome.setText("");
        txtLogin.setText("");
        cbPerfil.setSelectedIndex(0);
        txtSenha.setText("");
        tabelaOperadores.clearSelection();
        txtNome.requestFocusInWindow();
    }

    private void acaoSalvar() {
        try {
            String nome = txtNome.getText();
            String login = txtLogin.getText();
            PerfilOperador perfil = (PerfilOperador) cbPerfil.getSelectedItem();
            String senha = new String(txtSenha.getPassword());

            if (loginSelecionadoEdicao == null) {
                sessaoController.cadastrarOperador(nome, login, senha, perfil);
                JOptionPane.showMessageDialog(this, "Operador cadastrado com sucesso!",
                        "Confirmação", JOptionPane.INFORMATION_MESSAGE);
            } else {
                sessaoController.alterarOperador(loginSelecionadoEdicao, nome, login, perfil, senha);
                JOptionPane.showMessageDialog(this, "Operador alterado com sucesso!",
                        "Confirmação", JOptionPane.INFORMATION_MESSAGE);
            }

            limparFormulario();
            carregarTabela();
        } catch (IllegalArgumentException | SecurityException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void acaoExcluir() {
        int row = tabelaOperadores.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um operador na tabela para excluir.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String loginAlvo = (String) tableModel.getValueAt(row, 1);
        int confirmacao = JOptionPane.showConfirmDialog(
                this,
                "Deseja realmente excluir o operador '" + loginAlvo + "'?",
                "Confirmar Exclusão",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (confirmacao == JOptionPane.YES_OPTION) {
            try {
                sessaoController.excluirOperador(loginAlvo);
                JOptionPane.showMessageDialog(this, "Operador excluído com sucesso!",
                        "Confirmação", JOptionPane.INFORMATION_MESSAGE);
                limparFormulario();
                carregarTabela();
            } catch (IllegalArgumentException | SecurityException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Operação Bloqueada", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}