import softcode.Database;
import java.io.File;
import java.util.Date;

/** Testes simples das regras de negócio (sem dependências). */
public class DatabaseTest {
    static int fails = 0;
    static void check(boolean ok, String msg) { System.out.println((ok ? "OK   " : "FALHA ") + msg); if (!ok) fails++; }

    public static void main(String[] a) throws Exception {
        Database db = Database.load();
        check(db.clientes.size() == 5 && db.produtos.size() == 7 && db.vendas.size() == 10, "dados demo carregados");
        Database.Produto ssd = db.produtos.get(4);
        check(ssd.estoque == 2 && ssd.baixo(), "estoque demo do SSD preservado (2) e marcado como baixo");
        double fat = db.faturamento();
        int antes = db.produtos.get(1).estoque;
        Database.Venda v = db.vender(db.clientes.get(0), db.produtos.get(1), 3, new Date());
        check(db.produtos.get(1).estoque == antes - 3, "venda dá baixa no estoque");
        check(Math.abs(v.total - 89.90 * 3) < 0.001, "total da venda = preço × quantidade");
        check(Math.abs(db.faturamento() - (fat + v.total)) < 0.001, "faturamento soma a nova venda");
        check(db.vendas.get(0) == v && v.id > db.vendas.get(1).id, "venda nova fica no topo com id sequencial");
        try { db.vender(db.clientes.get(0), ssd, 99, new Date()); check(false, "bloqueia venda sem estoque"); }
        catch (IllegalArgumentException e) { check(ssd.estoque == 2, "bloqueia venda sem estoque: " + e.getMessage()); }
        try { db.vender(db.clientes.get(0), ssd, 0, new Date()); check(false, "bloqueia quantidade zero"); }
        catch (IllegalArgumentException e) { check(true, "bloqueia quantidade zero"); }
        double[] d = db.ultimos7Dias(); double s = 0; for (double x : d) s += x;
        check(d[6] > 0 && s <= db.faturamento() + 0.001, "gráfico dos 7 dias inclui hoje");
        db.save();
        Database again = Database.load();
        check(again.vendas.size() == 11 && again.vendas.get(0).id == v.id, "dados persistem após salvar e recarregar");
        File csv = File.createTempFile("softcode", ".csv");
        again.exportarCsv(csv);
        String txt = new String(java.nio.file.Files.readAllBytes(csv.toPath()), "UTF-8");
        check(txt.startsWith("\uFEFFVenda;Data;Cliente") && txt.split("\n").length == 12 && txt.contains("\"Marina Souza\""), "CSV exportado com cabeçalho, BOM e 11 linhas");
        csv.delete();
        System.out.println(fails == 0 ? "\nTodos os testes passaram." : "\n" + fails + " teste(s) falharam.");
        System.exit(fails == 0 ? 0 : 1);
    }
}
