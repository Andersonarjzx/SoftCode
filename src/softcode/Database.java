package softcode;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;

/** Dados do sistema, salvos em ~/.softcode/dados.bin. */
public class Database implements Serializable {
    private static final long serialVersionUID = 1L;

    public static class Cliente implements Serializable {
        private static final long serialVersionUID = 1L;
        public int id; public String nome, telefone, email, cidade;
        Cliente(int id, String nome, String telefone, String email, String cidade) {
            this.id = id; this.nome = nome; this.telefone = telefone; this.email = email; this.cidade = cidade;
        }
        @Override public String toString() { return nome; }
    }

    public static class Produto implements Serializable {
        private static final long serialVersionUID = 1L;
        public int id; public String nome, categoria; public double preco; public int estoque, minimo;
        Produto(int id, String nome, String categoria, double preco, int estoque, int minimo) {
            this.id = id; this.nome = nome; this.categoria = categoria; this.preco = preco; this.estoque = estoque; this.minimo = minimo;
        }
        public boolean baixo() { return estoque <= minimo; }
        @Override public String toString() { return nome + "  (" + Theme.brl(preco) + " · " + estoque + " un.)"; }
    }

    public static class Venda implements Serializable {
        private static final long serialVersionUID = 1L;
        public int id; public Date data; public String cliente, produto; public int quantidade; public double total;
        Venda(int id, Date data, String cliente, String produto, int quantidade, double total) {
            this.id = id; this.data = data; this.cliente = cliente; this.produto = produto; this.quantidade = quantidade; this.total = total;
        }
    }

    public final List<Cliente> clientes = new ArrayList<Cliente>();
    public final List<Produto> produtos = new ArrayList<Produto>();
    public final List<Venda> vendas = new ArrayList<Venda>();
    private int seqCliente = 1, seqProduto = 1, seqVenda = 1001;

    private static final File FILE = new File(System.getProperty("softcode.data",
            System.getProperty("user.home") + File.separator + ".softcode"), "dados.bin");

    public static Database load() {
        if (FILE.exists()) {
            ObjectInputStream in = null;
            try {
                in = new ObjectInputStream(new FileInputStream(FILE));
                return (Database) in.readObject();
            } catch (Exception e) {
                System.err.println("Não foi possível ler os dados, recriando demo: " + e.getMessage());
            } finally {
                if (in != null) try { in.close(); } catch (IOException ignored) {}
            }
        }
        Database db = demo();
        db.save();
        return db;
    }

    public void save() {
        FILE.getParentFile().mkdirs();
        ObjectOutputStream out = null;
        try {
            out = new ObjectOutputStream(new FileOutputStream(FILE));
            out.writeObject(this);
        } catch (IOException e) {
            System.err.println("Erro ao salvar: " + e.getMessage());
        } finally {
            if (out != null) try { out.close(); } catch (IOException ignored) {}
        }
    }

    public static String dataPath() { return FILE.getAbsolutePath(); }

    // ---------- operações ----------
    public Cliente addCliente(String nome, String tel, String email, String cidade) {
        Cliente c = new Cliente(seqCliente++, nome, tel, email, cidade);
        clientes.add(c);
        return c;
    }

    public Produto addProduto(String nome, String cat, double preco, int estoque, int minimo) {
        Produto p = new Produto(seqProduto++, nome, cat, preco, estoque, minimo);
        produtos.add(p);
        return p;
    }

    /** Registra a venda e dá baixa no estoque. */
    public Venda vender(Cliente c, Produto p, int qtd, Date data) {
        if (qtd <= 0) throw new IllegalArgumentException("Quantidade deve ser maior que zero.");
        if (qtd > p.estoque) throw new IllegalArgumentException("Estoque insuficiente: há apenas " + p.estoque + " unidade(s) de " + p.nome + ".");
        p.estoque -= qtd;
        Venda v = new Venda(seqVenda++, data, c.nome, p.nome, qtd, p.preco * qtd);
        vendas.add(0, v);
        return v;
    }

    public double faturamento() {
        double t = 0;
        for (Venda v : vendas) t += v.total;
        return t;
    }

    public double valorEstoque() {
        double t = 0;
        for (Produto p : produtos) t += p.preco * p.estoque;
        return t;
    }

    public int itensBaixos() {
        int n = 0;
        for (Produto p : produtos) if (p.baixo()) n++;
        return n;
    }

    /** Faturamento dos últimos 7 dias (índice 0 = 6 dias atrás). */
    public double[] ultimos7Dias() {
        double[] d = new double[7];
        Calendar hoje = zerar(Calendar.getInstance());
        for (Venda v : vendas) {
            Calendar c = Calendar.getInstance();
            c.setTime(v.data);
            zerar(c);
            long dias = (hoje.getTimeInMillis() - c.getTimeInMillis()) / 86400000L;
            if (dias >= 0 && dias < 7) d[6 - (int) dias] += v.total;
        }
        return d;
    }

    private static Calendar zerar(Calendar c) {
        c.set(Calendar.HOUR_OF_DAY, 12); c.set(Calendar.MINUTE, 0); c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0);
        return c;
    }

    /** Exporta as vendas em CSV (abre direto no Excel). */
    public void exportarCsv(File f) throws IOException {
        SimpleDateFormat fmt = new SimpleDateFormat("dd/MM/yyyy");
        Writer w = new OutputStreamWriter(new FileOutputStream(f), StandardCharsets.UTF_8);
        try {
            w.write('﻿'); // BOM para o Excel reconhecer acentos
            w.write("Venda;Data;Cliente;Produto;Quantidade;Total\n");
            for (Venda v : vendas) {
                w.write(v.id + ";" + fmt.format(v.data) + ";" + csv(v.cliente) + ";" + csv(v.produto) + ";" + v.quantidade + ";"
                        + String.format(Locale.forLanguageTag("pt-BR"), "%.2f", v.total) + "\n");
            }
        } finally {
            w.close();
        }
    }

    private static String csv(String s) { return "\"" + s.replace("\"", "\"\"") + "\""; }

    // ---------- dados de demonstração ----------
    static Database demo() {
        Database db = new Database();
        Cliente[] c = {
            db.addCliente("Marina Souza", "(86) 99812-3344", "marina@email.com", "Teresina"),
            db.addCliente("Mercado Bom Preço", "(86) 3222-1090", "compras@bompreco.com", "Teresina"),
            db.addCliente("João Pedro Lima", "(86) 98877-6655", "jp@email.com", "Timon"),
            db.addCliente("Clínica Vida Plena", "(86) 3301-7788", "adm@vidaplena.com", "Teresina"),
            db.addCliente("Ana Beatriz Rocha", "(86) 99901-2211", "ana@email.com", "Parnaíba"),
        };
        Produto[] p = {
            db.addProduto("Notebook Lenovo i5", "Informática", 3299.00, 6, 3),
            db.addProduto("Mouse sem fio", "Acessórios", 89.90, 42, 10),
            db.addProduto("Teclado mecânico", "Acessórios", 249.90, 4, 5),
            db.addProduto("Monitor 24\" Full HD", "Informática", 899.00, 9, 4),
            db.addProduto("SSD 480GB", "Componentes", 219.00, 2, 6),
            db.addProduto("Headset gamer", "Acessórios", 179.90, 15, 5),
            db.addProduto("Roteador Wi-Fi 6", "Redes", 459.00, 11, 3),
        };
        int[][] vendas = { {0, 1, 2, 0}, {1, 3, 2, 0}, {3, 0, 1, 1}, {2, 5, 1, 2}, {4, 1, 3, 2}, {1, 6, 2, 3}, {0, 3, 1, 4}, {3, 4, 2, 5}, {2, 2, 1, 6}, {1, 0, 1, 6} };
        for (int i = vendas.length - 1; i >= 0; i--) {
            int[] v = vendas[i];
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.DAY_OF_MONTH, -v[3]);
            p[v[1]].estoque += v[2]; // mantém o estoque final como definido acima
            db.vender(c[v[0]], p[v[1]], v[2], cal.getTime());
        }
        return db;
    }
}
