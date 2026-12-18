package softcode;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

/** Cadastro de produtos e controle de estoque. */
public class ProdutosPanel extends TablePanel {
    private static final String[] CATEGORIAS = {"Informática", "Acessórios", "Componentes", "Redes", "Serviços", "Outros"};

    public ProdutosPanel(App app) {
        super(app, new String[] {"Código", "Produto", "Categoria", "Preço", "Estoque", "Mínimo", "Situação"},
                new Class<?>[] {Integer.class, String.class, String.class, Double.class, Integer.class, Integer.class, String.class});
        table.getColumnModel().getColumn(0).setMaxWidth(80);
        table.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, false, r, c);
                boolean baixo = "Repor".equals(v);
                l.setText(baixo ? "Repor estoque" : "OK");
                l.setIcon(Theme.icon(baixo ? "warn" : "ok", baixo ? Theme.ACCENT_2 : Theme.OK));
                l.setIconTextGap(8);
                l.setForeground(baixo ? Theme.ACCENT_2 : Theme.OK);
                l.setFont(new Font("Segoe UI", Font.BOLD, 13));
                l.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                if (!s) l.setBackground(r % 2 == 0 ? Theme.CARD : new Color(0x1D, 0x23, 0x33));
                return l;
            }
        });
        action("Excluir", false, new Runnable() { public void run() { excluir(); } });
        action("Entrada de estoque", false, new Runnable() { public void run() { entrada(); } });
        action("Editar", false, new Runnable() { public void run() { editar(); } });
        action("+  Novo produto", true, new Runnable() { public void run() { abrir(null); } });
    }

    @Override protected void onDoubleClick() { editar(); }

    private Database.Produto find(int id) {
        for (Database.Produto p : app.db.produtos) if (p.id == id) return p;
        return null;
    }

    private void editar() {
        int id = selectedId();
        if (id >= 0) abrir(find(id));
    }

    private void entrada() {
        int id = selectedId();
        if (id < 0) return;
        Database.Produto p = find(id);
        JSpinner qtd = new JSpinner(new SpinnerNumberModel(10, 1, 100000, 1));
        if (!confirm("Entrada de estoque — " + p.nome, form(new String[] {"Quantidade recebida"}, new JComponent[] {qtd}))) return;
        p.estoque += (Integer) qtd.getValue();
        app.changed();
    }

    private void excluir() {
        int id = selectedId();
        if (id < 0) return;
        Database.Produto p = find(id);
        if (JOptionPane.showConfirmDialog(app, "Excluir o produto \"" + p.nome + "\"?", "Excluir produto",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION) {
            app.db.produtos.remove(p);
            app.changed();
        }
    }

    private void abrir(Database.Produto p) {
        JTextField nome = Theme.field(p == null ? "" : p.nome);
        JComboBox<String> cat = new JComboBox<String>(CATEGORIAS);
        if (p != null) cat.setSelectedItem(p.categoria);
        JTextField preco = Theme.field(p == null ? "" : String.format(new java.util.Locale("pt", "BR"), "%.2f", p.preco));
        JSpinner estoque = new JSpinner(new SpinnerNumberModel(p == null ? 0 : p.estoque, 0, 100000, 1));
        JSpinner minimo = new JSpinner(new SpinnerNumberModel(p == null ? 5 : p.minimo, 0, 100000, 1));
        JPanel f = form(new String[] {"Produto *", "Categoria", "Preço (R$) *", "Estoque", "Estoque mínimo"},
                new JComponent[] {nome, cat, preco, estoque, minimo});
        if (!confirm(p == null ? "Novo produto" : "Editar produto", f)) return;
        double valor;
        try {
            valor = parseMoney(preco.getText());
            if (valor < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            app.error("Preço inválido. Use o formato 1234,56.");
            return;
        }
        if (nome.getText().trim().isEmpty()) { app.error("Informe o nome do produto."); return; }
        if (p == null) {
            app.db.addProduto(nome.getText().trim(), (String) cat.getSelectedItem(), valor, (Integer) estoque.getValue(), (Integer) minimo.getValue());
        } else {
            p.nome = nome.getText().trim(); p.categoria = (String) cat.getSelectedItem(); p.preco = valor;
            p.estoque = (Integer) estoque.getValue(); p.minimo = (Integer) minimo.getValue();
        }
        app.changed();
    }

    @Override public void refresh() {
        model.setRowCount(0);
        for (Database.Produto p : app.db.produtos) {
            model.addRow(new Object[] {p.id, p.nome, p.categoria, p.preco, p.estoque, p.minimo, p.baixo() ? "Repor" : "OK"});
        }
        footer.setText(app.db.produtos.size() + " produto(s) · " + app.db.itensBaixos() + " abaixo do mínimo · valor em estoque: " + Theme.brl(app.db.valorEstoque()));
    }
}
