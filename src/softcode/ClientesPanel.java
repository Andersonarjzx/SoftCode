package softcode;

import javax.swing.*;

/** Cadastro de clientes. */
public class ClientesPanel extends TablePanel {

    public ClientesPanel(App app) {
        super(app, new String[] {"Código", "Nome", "Telefone", "E-mail", "Cidade", "Compras", "Total gasto"},
                new Class<?>[] {Integer.class, String.class, String.class, String.class, String.class, Integer.class, Double.class});
        table.getColumnModel().getColumn(0).setMaxWidth(80);
        action("Excluir", false, new Runnable() { public void run() { excluir(); } });
        action("Editar", false, new Runnable() { public void run() { editar(); } });
        action("+  Novo cliente", true, new Runnable() { public void run() { abrir(null); } });
    }

    @Override protected void onDoubleClick() { editar(); }

    private Database.Cliente find(int id) {
        for (Database.Cliente c : app.db.clientes) if (c.id == id) return c;
        return null;
    }

    private void editar() {
        int id = selectedId();
        if (id >= 0) abrir(find(id));
    }

    private void excluir() {
        int id = selectedId();
        if (id < 0) return;
        Database.Cliente c = find(id);
        if (JOptionPane.showConfirmDialog(app, "Excluir o cliente \"" + c.nome + "\"?\nO histórico de vendas é mantido.", "Excluir cliente",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION) {
            app.db.clientes.remove(c);
            app.changed();
        }
    }

    private void abrir(Database.Cliente c) {
        JTextField nome = Theme.field(c == null ? "" : c.nome);
        JTextField tel = Theme.field(c == null ? "" : c.telefone);
        JTextField email = Theme.field(c == null ? "" : c.email);
        JTextField cidade = Theme.field(c == null ? "Teresina" : c.cidade);
        JPanel f = form(new String[] {"Nome *", "Telefone", "E-mail", "Cidade"}, new JComponent[] {nome, tel, email, cidade});
        if (!confirm(c == null ? "Novo cliente" : "Editar cliente", f)) return;
        if (nome.getText().trim().isEmpty()) { app.error("Informe o nome do cliente."); return; }
        if (c == null) {
            app.db.addCliente(nome.getText().trim(), tel.getText().trim(), email.getText().trim(), cidade.getText().trim());
        } else {
            // mantém o histórico de vendas apontando para o novo nome
            for (Database.Venda v : app.db.vendas) if (v.cliente.equals(c.nome)) v.cliente = nome.getText().trim();
            c.nome = nome.getText().trim(); c.telefone = tel.getText().trim(); c.email = email.getText().trim(); c.cidade = cidade.getText().trim();
        }
        app.changed();
    }

    @Override public void refresh() {
        model.setRowCount(0);
        for (Database.Cliente c : app.db.clientes) {
            int compras = 0; double total = 0;
            for (Database.Venda v : app.db.vendas) if (v.cliente.equals(c.nome)) { compras++; total += v.total; }
            model.addRow(new Object[] {c.id, c.nome, c.telefone, c.email, c.cidade, compras, total});
        }
        footer.setText(app.db.clientes.size() + " cliente(s) · clique duas vezes para editar");
    }
}
