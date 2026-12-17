package br.com.ifba.gasto.view;

import br.com.ifba.categoria.entity.Categoria;
import br.com.ifba.gasto.controller.GastoController;
import br.com.ifba.gasto.entity.Gasto;
import br.com.ifba.login.view.TelaLogin;
import br.com.ifba.pagamento.entity.FormaPagamento;
import br.com.ifba.usuario.controller.IUsuarioController;
import br.com.ifba.usuario.entity.Administrador;
import br.com.ifba.usuario.entity.Usuario;
import br.com.ifba.usuario.view.TelaListagemUsuario;
import java.awt.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

/** Tela principal: gastos, categorias e resumo. */
@Slf4j
@Component
public class TelaPrincipal extends JFrame {
    private static final DateTimeFormatter DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final NumberFormat MOEDA =
            NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));
    private static final String TODAS = "Todas as categorias";

    private final GastoController controller;
    private final IUsuarioController usuarioController;
    private final ObjectProvider<TelaLogin> telaLogin;

    private Usuario usuario;
    private List<Gasto> exibidos = new ArrayList<>();
    private List<Categoria> categorias = new ArrayList<>();
    private Gasto emEdicao;

    private final JTextField txtDescricao = new JTextField();
    private final JTextField txtValor = new JTextField();
    private final JTextField txtData = new JTextField();
    private final JTextField txtConta = new JTextField();
    private final JTextField txtEtiquetas = new JTextField();
    private final JComboBox<Categoria> cbCategoria = new JComboBox<>();
    private final JComboBox<FormaPagamento> cbForma = new JComboBox<>();
    private final JComboBox<Object> cbFiltro = new JComboBox<>();
    private final DefaultTableModel modeloGastos = modelo("Data", "Descrição", "Categoria", "Valor", "Conta", "Pagamento", "Etiquetas");
    private final JTable tabelaGastos = new JTable(modeloGastos);
    private final JLabel lblTotal = new JLabel();
    private final DefaultListModel<Categoria> modeloCategorias = new DefaultListModel<>();
    private final JList<Categoria> listaCategorias = new JList<>(modeloCategorias);
    private final DefaultTableModel modeloResumo = modelo("Categoria", "Total", "% do total");
    private final JLabel lblResumo = new JLabel();
    private final JButton btnUsuarios = new JButton("Usuários");
    private final JLabel lblUsuario = new JLabel();

    public TelaPrincipal(GastoController controller, IUsuarioController usuarioController,
            ObjectProvider<TelaLogin> telaLogin) {
        super("Controle de Gastos Pessoais");
        this.controller = controller;
        this.usuarioController = usuarioController;
        this.telaLogin = telaLogin;
        montarTela();
    }

    public void abrir(Usuario logado) {
        this.usuario = logado;
        lblUsuario.setText("Olá, " + logado.getNome());
        btnUsuarios.setVisible(logado instanceof Administrador);
        executar(() -> {
            cbForma.removeAllItems();
            controller.formasPagamento().forEach(cbForma::addItem);
            carregarCategorias();
            limparFormulario();
            atualizarDados();
        });
        setVisible(true);
    }

    private static DefaultTableModel modelo(String... colunas) {
        return new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
    }

    private static JButton botao(String texto, Runnable acao) {
        JButton botao = new JButton(texto);
        botao.addActionListener(e -> acao.run());
        return botao;
    }

    private static JPanel linha(java.awt.Component... itens) {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        for (java.awt.Component item : itens) {
            painel.add(item);
        }
        return painel;
    }

    private void montarTela() {
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        btnUsuarios.addActionListener(e -> {
            TelaListagemUsuario tela = new TelaListagemUsuario(usuarioController);
            tela.setVisible(true);
        });
        add(linha(lblUsuario, btnUsuarios, botao("Sair", this::sair)), BorderLayout.NORTH);

        JPanel formulario = new JPanel(new GridLayout(0, 4, 8, 6));
        formulario.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        campo(formulario, "Descrição", txtDescricao);
        campo(formulario, "Valor (R$)", txtValor);
        campo(formulario, "Data (dd/mm/aaaa)", txtData);
        campo(formulario, "Categoria", cbCategoria);
        campo(formulario, "Conta", txtConta);
        campo(formulario, "Forma de pagamento", cbForma);
        campo(formulario, "Etiquetas (separe por vírgula)", txtEtiquetas);

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(formulario, BorderLayout.CENTER);
        topo.add(linha(botao("Salvar", this::salvarGasto), botao("Editar selecionado", this::editarGasto),
                botao("Excluir selecionado", this::excluirGasto), botao("Limpar", this::limparFormulario),
                new JLabel("Filtrar:"), cbFiltro), BorderLayout.SOUTH);
        cbFiltro.addActionListener(e -> {
            if (cbFiltro.getSelectedItem() != null) {
                executar(this::atualizarDados);
            }
        });

        JPanel abaGastos = new JPanel(new BorderLayout());
        abaGastos.add(topo, BorderLayout.NORTH);
        abaGastos.add(new JScrollPane(tabelaGastos), BorderLayout.CENTER);
        abaGastos.add(lblTotal, BorderLayout.SOUTH);
        tabelaGastos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel abaCategorias = new JPanel(new BorderLayout());
        abaCategorias.add(new JScrollPane(listaCategorias), BorderLayout.CENTER);
        abaCategorias.add(linha(botao("Nova", () -> editarCategoria(new Categoria(null, usuario))),
                botao("Renomear", () -> {
                    if (selecionouCategoria()) {
                        editarCategoria(listaCategorias.getSelectedValue());
                    }
                }),
                botao("Excluir", this::excluirCategoria)), BorderLayout.SOUTH);

        JPanel abaResumo = new JPanel(new BorderLayout());
        abaResumo.add(lblResumo, BorderLayout.NORTH);
        abaResumo.add(new JScrollPane(new JTable(modeloResumo)), BorderLayout.CENTER);

        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Gastos", abaGastos);
        abas.addTab("Categorias", abaCategorias);
        abas.addTab("Resumo", abaResumo);
        add(abas, BorderLayout.CENTER);
    }

    private void campo(JPanel painel, String rotulo, JComponent componente) {
        JLabel label = new JLabel(rotulo);
        label.setLabelFor(componente);
        painel.add(label);
        painel.add(componente);
    }

    private void carregarCategorias() {
        categorias = controller.listarCategorias(usuario);
        cbCategoria.removeAllItems();
        modeloCategorias.clear();
        cbFiltro.removeAllItems();
        cbFiltro.addItem(TODAS);
        for (Categoria categoria : categorias) {
            cbCategoria.addItem(categoria);
            modeloCategorias.addElement(categoria);
            cbFiltro.addItem(categoria);
        }
    }

    private void atualizarDados() {
        List<Gasto> todos = controller.listar(usuario);
        Object filtro = cbFiltro.getSelectedItem();
        exibidos = filtro instanceof Categoria categoria
                ? todos.stream().filter(g -> g.getCategoria().getId().equals(categoria.getId())).toList()
                : todos;

        modeloGastos.setRowCount(0);
        for (Gasto g : exibidos) {
            modeloGastos.addRow(new Object[]{g.getData().format(DATA), g.getDescricao(),
                g.getCategoria().getNome(), MOEDA.format(g.getValor()),
                g.getConta() == null ? "" : g.getConta().getNome(),
                g.getFormaPagamento() == null ? "" : g.getFormaPagamento().getNome(),
                etiquetas(g)});
        }
        lblTotal.setText("  Total exibido: " + MOEDA.format(controller.total(exibidos)));

        BigDecimal total = controller.total(todos);
        modeloResumo.setRowCount(0);
        controller.totalPorCategoria(todos).forEach((nome, valor) -> modeloResumo.addRow(new Object[]{
            nome, MOEDA.format(valor),
            valor.multiply(BigDecimal.valueOf(100)).divide(total, 1, RoundingMode.HALF_UP) + "%"}));
        lblResumo.setText("  " + todos.size() + " gasto(s) cadastrado(s). Total geral: " + MOEDA.format(total));
    }

    private static String etiquetas(Gasto gasto) {
        return gasto.getEtiquetas().stream().map(e -> e.getNome()).sorted().collect(Collectors.joining(", "));
    }

    private void salvarGasto() {
        executar(() -> {
            Gasto gasto = emEdicao != null ? emEdicao : new Gasto();
            BigDecimal valor = lerValor(txtValor.getText());
            LocalDate data = LocalDate.parse(txtData.getText().trim(), DATA);
            if (txtDescricao.getText().isBlank() || valor.signum() <= 0) {
                throw new IllegalArgumentException("Preencha a descrição e um valor maior que zero.");
            }
            gasto.setUsuario(usuario);
            gasto.setDescricao(txtDescricao.getText().trim());
            gasto.setValor(valor);
            gasto.setData(data);
            gasto.setCategoria((Categoria) cbCategoria.getSelectedItem());
            gasto.setFormaPagamento((FormaPagamento) cbForma.getSelectedItem());
            gasto.setConta(controller.obterConta(usuario, txtConta.getText()));
            gasto.setEtiquetas(controller.obterEtiquetas(usuario, txtEtiquetas.getText()));
            controller.salvar(gasto);
            limparFormulario();
            atualizarDados();
        });
    }

    /** Aceita "1.234,50", "12,50" ou "12.50". */
    static BigDecimal lerValor(String texto) {
        String limpo = texto.replace("R$", "").trim();
        if (limpo.contains(",")) {
            limpo = limpo.replace(".", "").replace(",", ".");
        }
        return new BigDecimal(limpo).setScale(2, RoundingMode.HALF_UP);
    }

    private void editarGasto() {
        int linha = tabelaGastos.getSelectedRow();
        if (linha < 0) {
            avisar("Selecione um gasto.");
            return;
        }
        emEdicao = exibidos.get(linha);
        txtDescricao.setText(emEdicao.getDescricao());
        txtValor.setText(emEdicao.getValor().toPlainString().replace(".", ","));
        txtData.setText(emEdicao.getData().format(DATA));
        txtConta.setText(emEdicao.getConta() == null ? "" : emEdicao.getConta().getNome());
        txtEtiquetas.setText(etiquetas(emEdicao));
        selecionar(cbCategoria, emEdicao.getCategoria().getId());
        if (emEdicao.getFormaPagamento() != null) {
            selecionar(cbForma, emEdicao.getFormaPagamento().getId());
        }
    }

    private static <T extends infrastructure.entity.PersistenceEntity> void selecionar(JComboBox<T> combo, Long id) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).getId().equals(id)) {
                combo.setSelectedIndex(i);
            }
        }
    }

    private void excluirGasto() {
        int linha = tabelaGastos.getSelectedRow();
        if (linha < 0) {
            avisar("Selecione um gasto.");
            return;
        }
        if (confirmar("Excluir este gasto?")) {
            executar(() -> {
                controller.excluir(exibidos.get(linha).getId());
                limparFormulario();
                atualizarDados();
            });
        }
    }

    private void limparFormulario() {
        emEdicao = null;
        txtDescricao.setText("");
        txtValor.setText("");
        txtData.setText(LocalDate.now().format(DATA));
        txtConta.setText("Carteira");
        txtEtiquetas.setText("");
        tabelaGastos.clearSelection();
    }

    private boolean selecionouCategoria() {
        if (listaCategorias.getSelectedValue() == null) {
            avisar("Selecione uma categoria.");
            return false;
        }
        return true;
    }

    private void editarCategoria(Categoria categoria) {
        String nome = JOptionPane.showInputDialog(this, "Nome da categoria:", categoria.getNome());
        if (nome == null) {
            return;
        }
        executar(() -> {
            categoria.setNome(nome);
            controller.salvarCategoria(categoria);
        });
        recarregar();
    }

    private void excluirCategoria() {
        if (selecionouCategoria() && confirmar("Excluir esta categoria?")) {
            executar(() -> controller.excluirCategoria(listaCategorias.getSelectedValue()));
            recarregar();
        }
    }

    private void recarregar() {
        executar(() -> {
            carregarCategorias();
            limparFormulario();
            atualizarDados();
        });
    }

    private void sair() {
        limparFormulario();
        setVisible(false);
        telaLogin.getObject().setVisible(true);
    }

    private boolean confirmar(String pergunta) {
        return JOptionPane.showConfirmDialog(this, pergunta, "Confirmar",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    private void avisar(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem);
    }

    private void executar(Runnable acao) {
        try {
            acao.run();
        } catch (NumberFormatException e) {
            avisar("Valor inválido. Exemplo: 25,90");
        } catch (DateTimeParseException e) {
            avisar("Data inválida. Use dd/mm/aaaa.");
        } catch (IllegalArgumentException e) {
            avisar(e.getMessage());
        } catch (RuntimeException e) {
            log.error("Erro na tela principal", e);
            avisar("Não foi possível concluir a operação.");
        }
    }
}
