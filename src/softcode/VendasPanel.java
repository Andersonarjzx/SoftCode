package softcode;

import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

/** Registro de vendas com baixa automática no estoque e exportação CSV. */
public class VendasPanel extends TablePanel {

    public VendasPanel(App app) {
        super(app, new String[] {"Venda", "Data", "Cliente", "Produto", "Qtd.", "Total"},
                new Class<?>[] {Integer.class, String.class, String.class, String.class, Integer.class, Double.class});
        table.getColumnModel().getColumn(0).setMaxWidth(90);
        table.getColumnModel().getColumn(4).setMaxWidth(80);
        action("Exportar CSV", false, new Runnable() { public void run() { exportar(); } });
    }

    /** Diálogo de nova venda — também usado pelo botão do cabeçalho. */
    static void novaVenda(App app) {
        if (app.db.clientes.isEmpty() || app.db.produtos.isEmpty()) {
            app.error("Cadastre pelo menos um cliente e um produto antes de vender.");
            return;
        }
        final JComboBox<Database.Cliente> cliente = new JComboBox<Database.Cliente>(app.db.clientes.toArray(new Database.Cliente[0]));
        final JComboBox<Database.Produto> produto = new JComboBox<Database.Produto>(app.db.produtos.toArray(new Database.Produto[0]));
        final JSpinner qtd = new JSpinner(new SpinnerNumberModel(1, 1, 100000, 1));
        final JLabel total = Theme.label("", Theme.KPI, Theme.ACCENT_2);
        final Runnable calc = new Runnable() {
            public void run() {
                Database.Produto p = (Database.Produto) produto.getSelectedItem();
                total.setText(Theme.brl(p.preco * (Integer) qtd.getValue()));
            }
        };
        produto.addActionListener(new ActionListener() { public void actionPerformed(ActionEvent e) { calc.run(); } });
        qtd.addChangeListener(new ChangeListener() { public void stateChanged(ChangeEvent e) { calc.run(); } });
        calc.run();

        JPanel f = form(new String[] {"Cliente", "Produto", "Quantidade", "Total"}, new JComponent[] {cliente, produto, qtd, total});
        if (JOptionPane.showConfirmDialog(app, f, "Nova venda", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        try {
            Database.Venda v = app.db.vender((Database.Cliente) cliente.getSelectedItem(), (Database.Produto) produto.getSelectedItem(), (Integer) qtd.getValue(), new Date());
            app.changed();
            JOptionPane.showMessageDialog(app, "Venda #" + v.id + " registrada: " + Theme.brl(v.total), "SoftCode", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException e) {
            app.error(e.getMessage());
        }
    }

    private void exportar() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("vendas-softcode-" + new SimpleDateFormat("yyyy-MM-dd").format(new Date()) + ".csv"));
        if (fc.showSaveDialog(app) != JFileChooser.APPROVE_OPTION) return;
        File f = fc.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith(".csv")) f = new File(f.getParentFile(), f.getName() + ".csv");
        try {
            app.db.exportarCsv(f);
            JOptionPane.showMessageDialog(app, "Relatório salvo em:\n" + f.getAbsolutePath(), "Exportar CSV", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            app.error("Não foi possível salvar o arquivo: " + e.getMessage());
        }
    }

    @Override public void refresh() {
        model.setRowCount(0);
        SimpleDateFormat fmt = new SimpleDateFormat("dd/MM/yyyy");
        for (Database.Venda v : app.db.vendas) {
            model.addRow(new Object[] {v.id, fmt.format(v.data), v.cliente, v.produto, v.quantidade, v.total});
        }
        footer.setText(app.db.vendas.size() + " venda(s) · faturamento total: " + Theme.brl(app.db.faturamento()));
    }
}
