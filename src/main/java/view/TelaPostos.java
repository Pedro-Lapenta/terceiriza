package view;

import controller.PostoController;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import model.EmpresaContratante;
import model.EscalaTrabalho;
import model.Funcao;
import model.PostoTrabalho;
import model.Regiao;
import model.StatusPosto;
import model.TipoDocumento;

public class TelaPostos extends JDialog {
    private final PostoController postoController;
    private final NumberFormat formatoMoeda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));

    private JTextField txtId;
    private JComboBox<EmpresaContratante> cbEmpresa;
    private JTextField txtTitulo;
    private JComboBox<Funcao> cbFuncao;
    private JComboBox<EscalaTrabalho> cbEscala;
    private JComboBox<Regiao> cbRegiao;
    private JTextField txtVagas;
    private JTextField txtSalarioMin;
    private JTextField txtSalarioMax;
    private JTextField txtBeneficios;
    private JCheckBox chkNR10;
    private JCheckBox chkNR35;
    private JCheckBox chkCNH;

    private JTextField txtFiltroPesquisa;
    private JComboBox<Object> cbFiltroStatus;
    private JTable tabelaPostos;
    private DefaultTableModel tableModel;

    private Integer idPostoEmEdicao;

    public TelaPostos(Frame owner, PostoController postoController) {
        super(owner, "TERCEIRIZA - Gerenciamento de Postos de Trabalho", true);
        this.postoController = postoController;
        this.idPostoEmEdicao = null;

        setSize(1120, 660);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(10, 10));

        add(criarPainelFormulario(), BorderLayout.NORTH);
        add(criarPainelCentral(), BorderLayout.CENTER);
        add(criarPainelInferior(), BorderLayout.SOUTH);

        recarregarEmpresas(null);
        carregarTabela();
    }

    private JPanel criarPainelFormulario() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(BorderFactory.createTitledBorder("Dados do Posto de Trabalho"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Linha 0: ID | Empresa (+ botão rápido) | Título
        gbc.gridy = 0;
        gbc.gridx = 0;
        painel.add(new JLabel("ID:"), gbc);
        gbc.gridx = 1;
        txtId = new JTextField("(Automático)", 8);
        txtId.setEditable(false);
        painel.add(txtId, gbc);

        gbc.gridx = 2;
        painel.add(new JLabel("Empresa Contratante:"), gbc);
        gbc.gridx = 3;
        gbc.weightx = 1.0;
        JPanel painelEmpresa = new JPanel(new BorderLayout(4, 0));
        cbEmpresa = new JComboBox<>();
        JButton btnNovaEmpresa = new JButton("+");
        btnNovaEmpresa.setToolTipText("Cadastrar nova empresa contratante");
        btnNovaEmpresa.addActionListener(e -> acaoCadastrarEmpresaRapida());
        painelEmpresa.add(cbEmpresa, BorderLayout.CENTER);
        painelEmpresa.add(btnNovaEmpresa, BorderLayout.EAST);
        painel.add(painelEmpresa, gbc);

        gbc.gridx = 4;
        gbc.weightx = 0;
        painel.add(new JLabel("Título do Posto:"), gbc);
        gbc.gridx = 5;
        gbc.weightx = 1.0;
        txtTitulo = new JTextField(18);
        painel.add(txtTitulo, gbc);

        // Linha 1: Função | Escala | Região
        gbc.gridy = 1;
        gbc.gridx = 0;
        gbc.weightx = 0;
        painel.add(new JLabel("Função:"), gbc);
        gbc.gridx = 1;
        cbFuncao = new JComboBox<>(Funcao.listarPadronizadas().toArray(new Funcao[0]));
        painel.add(cbFuncao, gbc);

        gbc.gridx = 2;
        painel.add(new JLabel("Escala:"), gbc);
        gbc.gridx = 3;
        cbEscala = new JComboBox<>(EscalaTrabalho.listarPadronizadas().toArray(new EscalaTrabalho[0]));
        painel.add(cbEscala, gbc);

        gbc.gridx = 4;
        painel.add(new JLabel("Região:"), gbc);
        gbc.gridx = 5;
        cbRegiao = new JComboBox<>(Regiao.listarPadronizadas().toArray(new Regiao[0]));
        painel.add(cbRegiao, gbc);

        // Linha 2: Qtd Vagas | Salário Mín | Salário Máx
        gbc.gridy = 2;
        gbc.gridx = 0;
        painel.add(new JLabel("Vagas (1 a 99):"), gbc);
        gbc.gridx = 1;
        txtVagas = new JTextField("1", 8);
        painel.add(txtVagas, gbc);

        gbc.gridx = 2;
        painel.add(new JLabel("Salário Mínimo (R$):"), gbc);
        gbc.gridx = 3;
        txtSalarioMin = new JTextField(12);
        painel.add(txtSalarioMin, gbc);

        gbc.gridx = 4;
        painel.add(new JLabel("Salário Máximo (R$):"), gbc);
        gbc.gridx = 5;
        txtSalarioMax = new JTextField(12);
        painel.add(txtSalarioMax, gbc);

        // Linha 3: Benefícios | Certificações Obrigatórias
        gbc.gridy = 3;
        gbc.gridx = 0;
        painel.add(new JLabel("Benefícios:"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        txtBeneficios = new JTextField(20);
        painel.add(txtBeneficios, gbc);

        gbc.gridx = 3;
        gbc.gridwidth = 3;
        JPanel painelCerts = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        painelCerts.add(new JLabel("Certificações Adicionais (ASO já obrigatório):"));
        chkNR10 = new JCheckBox("NR-10");
        chkNR35 = new JCheckBox("NR-35");
        chkCNH = new JCheckBox("CNH");
        painelCerts.add(chkNR10);
        painelCerts.add(chkNR35);
        painelCerts.add(chkCNH);
        painel.add(painelCerts, gbc);

        // Linha 4: Botões do Formulário
        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.gridwidth = 6;
        JPanel painelBotoesForm = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnLimpar = new JButton("Limpar / Novo Posto");
        JButton btnSalvar = new JButton("Salvar Posto");
        painelBotoesForm.add(btnLimpar);
        painelBotoesForm.add(btnSalvar);
        painel.add(painelBotoesForm, gbc);

        btnLimpar.addActionListener(e -> limparFormulario());
        btnSalvar.addActionListener(e -> acaoSalvarPosto());

        return painel;
    }

    private JPanel criarPainelCentral() {
        JPanel painel = new JPanel(new BorderLayout(5, 5));
        painel.setBorder(BorderFactory.createTitledBorder("Postos Cadastrados"));

        JPanel painelFiltro = new JPanel(new FlowLayout(FlowLayout.LEFT));
        painelFiltro.add(new JLabel("Pesquisar (Empresa, Título ou Status):"));
        txtFiltroPesquisa = new JTextField(25);
        painelFiltro.add(txtFiltroPesquisa);

        painelFiltro.add(new JLabel("Status:"));
        cbFiltroStatus = new JComboBox<>();
        cbFiltroStatus.addItem("Todos");
        for (StatusPosto st : StatusPosto.values()) {
            cbFiltroStatus.addItem(st);
        }
        painelFiltro.add(cbFiltroStatus);

        JButton btnPesquisar = new JButton("Filtrar");
        painelFiltro.add(btnPesquisar);

        btnPesquisar.addActionListener(e -> carregarTabela());
        txtFiltroPesquisa.addActionListener(e -> carregarTabela());
        cbFiltroStatus.addActionListener(e -> carregarTabela());

        tableModel = new DefaultTableModel(new String[]{
            "ID", "Título", "Empresa", "Função", "Escala", "Região",
            "Vagas (Ocup./Total)", "Faixa Salarial", "Certificações", "Status"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelaPostos = new JTable(tableModel);
        tabelaPostos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelaPostos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                carregarPostoSelecionado();
            }
        });

        painel.add(painelFiltro, BorderLayout.NORTH);
        painel.add(new JScrollPane(tabelaPostos), BorderLayout.CENTER);
        return painel;
    }

    private JPanel criarPainelInferior() {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnExcluir = new JButton("Excluir Posto Selecionado");
        JButton btnFechar = new JButton("Fechar");
        painel.add(btnExcluir);
        painel.add(btnFechar);

        btnExcluir.addActionListener(e -> acaoExcluirPosto());
        btnFechar.addActionListener(e -> dispose());
        return painel;
    }

    private void recarregarEmpresas(EmpresaContratante selecionar) {
        cbEmpresa.removeAllItems();
        for (EmpresaContratante emp : postoController.listarEmpresasAtivas()) {
            cbEmpresa.addItem(emp);
        }
        if (selecionar != null) {
            cbEmpresa.setSelectedItem(selecionar);
        }
    }

    private void carregarTabela() {
        tableModel.setRowCount(0);
        String termo = txtFiltroPesquisa.getText();
        Object selStatus = cbFiltroStatus.getSelectedItem();
        StatusPosto statusFiltro = (selStatus instanceof StatusPosto st) ? st : null;

        List<PostoTrabalho> postos = postoController.pesquisarPostos(termo, statusFiltro);
        for (PostoTrabalho p : postos) {
            String certs = p.getCertificacoesObrigatorias().isEmpty()
                    ? "ASO"
                    : "ASO, " + p.getCertificacoesObrigatorias().stream()
                            .map(TipoDocumento::getCodigo)
                            .collect(Collectors.joining(", "));
            String faixa = formatoMoeda.format(p.getSalarioMinimo()) + " a " + formatoMoeda.format(p.getSalarioMaximo());
            String vagasTexto = p.calcularVagasOcupadas() + " / " + p.getQuantidadeVagas();

            tableModel.addRow(new Object[]{
                p.getId(),
                p.getTitulo(),
                p.getEmpresa().getRazaoSocial(),
                p.getFuncaoExigida().getNome(),
                p.getEscala().getNome(),
                p.getRegiao().getNome(),
                vagasTexto,
                faixa,
                certs,
                p.getStatus().getDescricao()
            });
        }
    }

    private void carregarPostoSelecionado() {
        int row = tabelaPostos.getSelectedRow();
        if (row < 0) return;

        int id = (int) tableModel.getValueAt(row, 0);
        PostoTrabalho p = postoController.buscarPostoPorId(id);
        if (p == null) return;

        this.idPostoEmEdicao = p.getId();
        txtId.setText(String.valueOf(p.getId()));
        cbEmpresa.setSelectedItem(p.getEmpresa());
        txtTitulo.setText(p.getTitulo());
        cbFuncao.setSelectedItem(p.getFuncaoExigida());
        cbEscala.setSelectedItem(p.getEscala());
        cbRegiao.setSelectedItem(p.getRegiao());
        txtVagas.setText(String.valueOf(p.getQuantidadeVagas()));
        txtSalarioMin.setText(String.format(Locale.forLanguageTag("pt-BR"), "%.2f", p.getSalarioMinimo()));
        txtSalarioMax.setText(String.format(Locale.forLanguageTag("pt-BR"), "%.2f", p.getSalarioMaximo()));
        txtBeneficios.setText(p.getBeneficios());

        List<TipoDocumento> certs = p.getCertificacoesObrigatorias();
        chkNR10.setSelected(certs.contains(TipoDocumento.NR10));
        chkNR35.setSelected(certs.contains(TipoDocumento.NR35));
        chkCNH.setSelected(certs.contains(TipoDocumento.CNH));

        // R3.1.31: Trava visualmente campos protegidos quando houver alocação ativa
        boolean bloqueadoAlocacao = postoController.possuiAlocacaoAtiva(p.getId());
        cbFuncao.setEnabled(!bloqueadoAlocacao);
        cbEscala.setEnabled(!bloqueadoAlocacao);
        cbRegiao.setEnabled(!bloqueadoAlocacao);
        chkNR10.setEnabled(!bloqueadoAlocacao);
        chkNR35.setEnabled(!bloqueadoAlocacao);
        chkCNH.setEnabled(!bloqueadoAlocacao);
    }

    private void limparFormulario() {
        idPostoEmEdicao = null;
        txtId.setText("(Automático)");
        if (cbEmpresa.getItemCount() > 0) cbEmpresa.setSelectedIndex(0);
        txtTitulo.setText("");
        cbFuncao.setSelectedIndex(0);
        cbEscala.setSelectedIndex(0);
        cbRegiao.setSelectedIndex(0);
        txtVagas.setText("1");
        txtSalarioMin.setText("");
        txtSalarioMax.setText("");
        txtBeneficios.setText("");
        chkNR10.setSelected(false);
        chkNR35.setSelected(false);
        chkCNH.setSelected(false);

        cbFuncao.setEnabled(true);
        cbEscala.setEnabled(true);
        cbRegiao.setEnabled(true);
        chkNR10.setEnabled(true);
        chkNR35.setEnabled(true);
        chkCNH.setEnabled(true);

        tabelaPostos.clearSelection();
        txtTitulo.requestFocusInWindow();
    }

    private double parseValorMonetario(String texto, String nomeCampo) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException("Informe o valor de " + nomeCampo + ".");
        }
        try {
            String normalizado = texto.trim().replace(".", "").replace(",", ".");
            return Double.parseDouble(normalizado);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Valor numérico inválido em " + nomeCampo + ".");
        }
    }

    private void acaoSalvarPosto() {
        try {
            EmpresaContratante empresa = (EmpresaContratante) cbEmpresa.getSelectedItem();
            String titulo = txtTitulo.getText();
            Funcao funcao = (Funcao) cbFuncao.getSelectedItem();
            EscalaTrabalho escala = (EscalaTrabalho) cbEscala.getSelectedItem();
            Regiao regiao = (Regiao) cbRegiao.getSelectedItem();

            int vagas;
            try {
                vagas = Integer.parseInt(txtVagas.getText().trim());
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("A quantidade de vagas deve ser um número inteiro entre 1 e 99.");
            }

            double salMin = parseValorMonetario(txtSalarioMin.getText(), "Salário Mínimo");
            double salMax = parseValorMonetario(txtSalarioMax.getText(), "Salário Máximo");
            String beneficios = txtBeneficios.getText();

            List<TipoDocumento> certs = new ArrayList<>();
            if (chkNR10.isSelected()) certs.add(TipoDocumento.NR10);
            if (chkNR35.isSelected()) certs.add(TipoDocumento.NR35);
            if (chkCNH.isSelected()) certs.add(TipoDocumento.CNH);

            if (idPostoEmEdicao == null) {
                PostoTrabalho criado = postoController.cadastrarPosto(
                        titulo, empresa, funcao, escala, regiao, vagas, salMin, salMax, beneficios, certs
                );
                JOptionPane.showMessageDialog(this,
                        "Posto de trabalho cadastrado com sucesso! (ID: " + criado.getId() + ")",
                        "Cadastro Realizado", JOptionPane.INFORMATION_MESSAGE);
            } else {
                postoController.alterarPosto(
                        idPostoEmEdicao, titulo, empresa, funcao, escala, regiao, vagas, salMin, salMax, beneficios, certs
                );
                JOptionPane.showMessageDialog(this,
                        "Posto de trabalho atualizado com sucesso!",
                        "Alteração Realizada", JOptionPane.INFORMATION_MESSAGE);
            }

            limparFormulario();
            carregarTabela();
        } catch (IllegalArgumentException | SecurityException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro de Validação", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void acaoExcluirPosto() {
        int row = tabelaPostos.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um posto na tabela para excluir.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = (int) tableModel.getValueAt(row, 0);
        String titulo = (String) tableModel.getValueAt(row, 1);

        int confirmacao = JOptionPane.showConfirmDialog(
                this,
                "Confirma a exclusão do posto #" + id + " (" + titulo + ")?",
                "Confirmar Exclusão",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (confirmacao == JOptionPane.YES_OPTION) {
            try {
                postoController.excluirPosto(id);
                JOptionPane.showMessageDialog(this,
                        "Posto de trabalho excluído com sucesso!",
                        "Exclusão Realizada", JOptionPane.INFORMATION_MESSAGE);
                limparFormulario();
                carregarTabela();
            } catch (IllegalArgumentException | SecurityException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Exclusão Bloqueada", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void acaoCadastrarEmpresaRapida() {
        JTextField campoRazao = new JTextField(20);
        JTextField campoCnpj = new JTextField(18);
        JTextField campoTelefone = new JTextField(15);
        JTextField campoEndereco = new JTextField(25);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridy = 0; gbc.gridx = 0; panel.add(new JLabel("Razão Social:"), gbc);
        gbc.gridx = 1; panel.add(campoRazao, gbc);
        gbc.gridy = 1; gbc.gridx = 0; panel.add(new JLabel("CNPJ (14 dígitos):"), gbc);
        gbc.gridx = 1; panel.add(campoCnpj, gbc);
        gbc.gridy = 2; gbc.gridx = 0; panel.add(new JLabel("Telefone:"), gbc);
        gbc.gridx = 1; panel.add(campoTelefone, gbc);
        gbc.gridy = 3; gbc.gridx = 0; panel.add(new JLabel("Endereço:"), gbc);
        gbc.gridx = 1; panel.add(campoEndereco, gbc);

        int res = JOptionPane.showConfirmDialog(this, panel, "Cadastro Rápido de Empresa",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION) {
            try {
                EmpresaContratante emp = postoController.cadastrarEmpresaRapida(
                        campoRazao.getText(), campoCnpj.getText(), campoTelefone.getText(), campoEndereco.getText()
                );
                recarregarEmpresas(emp);
                JOptionPane.showMessageDialog(this, "Empresa cadastrada com sucesso!",
                        "Confirmação", JOptionPane.INFORMATION_MESSAGE);
            } catch (IllegalArgumentException | SecurityException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro ao Cadastrar Empresa", JOptionPane.WARNING_MESSAGE);
            }
        }
    }
}