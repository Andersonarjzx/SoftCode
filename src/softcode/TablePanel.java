package softcode;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Base das telas com tabela: barra de busca, botões e tabela filtrável. */
public abstract class TablePanel extends JPanel implements App.Screen {
    protected final App app;
    protected final DefaultTableModel model;
    protected final JTable table;
    protected final JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
    protected final JLabel footer = Theme.label(" ", Theme.SMALL, Theme.MUTED);
    private final JTextField search = Theme.field("");

    protected TablePanel(App app, String[] columns, final Class<?>[] types) {
        this.app = app;
        setOpaque(false);
        setLayout(new BorderLayout(0, 12));

        model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int c) { return types[c]; }
        };
        table = Theme.table(model);
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) onDoubleClick(); }
        });

        JPanel bar = new JPanel(new BorderLayout(12, 0));
        bar.setOpaque(false);
        search.setColumns(28);
        search.setToolTipText("Buscar");
        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void changedUpdate(DocumentEvent e) { filter(); }
        });
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        left.setOpaque(false);
        JLabel lupa = Theme.label("Buscar:  ", Theme.SMALL, Theme.MUTED);
        left.add(lupa);
        left.add(search);
        bar.add(left, BorderLayout.WEST);
        actions.setOpaque(false);
        bar.add(actions, BorderLayout.EAST);
        add(bar, BorderLayout.NORTH);
        add(Theme.scroll(table), BorderLayout.CENTER);
        footer.setBorder(new EmptyBorder(0, 2, 0, 0));
        add(footer, BorderLayout.SOUTH);
    }

    private void filter() {
        @SuppressWarnings("unchecked")
        TableRowSorter<DefaultTableModel> sorter = (TableRowSorter<DefaultTableModel>) table.getRowSorter();
        String q = search.getText().trim();
        sorter.setRowFilter(q.isEmpty() ? null : RowFilter.<DefaultTableModel, Integer>regexFilter("(?i)" + java.util.regex.Pattern.quote(q)));
    }

    /** Id (coluna 0) da linha selecionada, ou -1. */
    protected int selectedId() {
        int r = table.getSelectedRow();
        if (r < 0) { app.error("Selecione uma linha na tabela primeiro."); return -1; }
        return (Integer) model.getValueAt(table.convertRowIndexToModel(r), 0);
    }

    protected void onDoubleClick() {}

    protected JButton action(String text, boolean primary, Runnable r) {
        final Runnable run = r;
        JButton b = Theme.button(text, primary);
        b.addActionListener(new java.awt.event.ActionListener() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) { run.run(); }
        });
        actions.add(b);
        return b;
    }

    /** Monta um formulário simples (rótulo + campo) para diálogos. */
    protected static JPanel form(String[] labels, JComponent[] fields) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Theme.CARD);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 0, 5, 12);
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;
        for (int i = 0; i < labels.length; i++) {
            g.gridx = 0; g.gridy = i; g.weightx = 0;
            p.add(Theme.label(labels[i], Theme.BODY, Theme.MUTED), g);
            g.gridx = 1; g.weightx = 1;
            p.add(fields[i], g);
        }
        return p;
    }

    protected boolean confirm(String title, JPanel form) {
        return JOptionPane.showConfirmDialog(app, form, title, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION;
    }

    protected static double parseMoney(String s) {
        return Double.parseDouble(s.trim().replace("R$", "").replace(" ", "").replace(".", "").replace(",", "."));
    }
}
