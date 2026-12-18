package softcode;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

/** Indicadores, gráfico de faturamento e alertas de estoque. */
public class DashboardPanel extends JPanel implements App.Screen {
    private final App app;
    private final JLabel kFat = kpiValue(), kVendas = kpiValue(), kTicket = kpiValue(), kEstoque = kpiValue();
    private final Chart chart = new Chart();
    private final JPanel ranking = new JPanel();
    private final JPanel alerts = new JPanel();
    private final JPanel recent = new JPanel();

    public DashboardPanel(App app) {
        this.app = app;
        setOpaque(false);
        setLayout(new BorderLayout(0, 16));

        JPanel kpis = new JPanel(new GridLayout(1, 4, 14, 0));
        kpis.setOpaque(false);
        kpis.add(kpi("Faturamento", kFat, "total em vendas"));
        kpis.add(kpi("Vendas", kVendas, "pedidos registrados"));
        kpis.add(kpi("Ticket médio", kTicket, "por venda"));
        kpis.add(kpi("Valor em estoque", kEstoque, "preço × quantidade"));
        add(kpis, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 2, 14, 14));
        grid.setOpaque(false);
        grid.add(box("Faturamento — últimos 7 dias", chart));
        grid.add(box("Produtos mais vendidos", vertical(ranking)));
        grid.add(box("Últimas vendas", vertical(recent)));
        grid.add(box("Alertas de estoque", vertical(alerts)));
        add(grid, BorderLayout.CENTER);
    }

    private static JLabel kpiValue() { return Theme.label("—", Theme.KPI, Theme.TEXT); }

    private JPanel kpi(String name, JLabel value, String hint) {
        Theme.Card c = new Theme.Card(new GridLayout(3, 1, 0, 2));
        c.add(Theme.label(name, Theme.SMALL, Theme.MUTED));
        c.add(value);
        c.add(Theme.label(hint, Theme.SMALL, Theme.MUTED));
        return c;
    }

    private JPanel box(String title, JComponent body) {
        Theme.Card c = new Theme.Card(new BorderLayout(0, 12));
        c.add(Theme.label(title, Theme.H2, Theme.TEXT), BorderLayout.NORTH);
        c.add(body, BorderLayout.CENTER);
        return c;
    }

    private JComponent vertical(JPanel p) {
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(p, BorderLayout.NORTH);
        return wrap;
    }

    private JPanel row(String left, String right, Color rightColor) { return row(left, right, rightColor, null); }

    private JPanel row(String left, String right, Color rightColor, Icon icon) {
        JPanel r = new JPanel(new BorderLayout(10, 0));
        r.setOpaque(false);
        r.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.LINE), new EmptyBorder(7, 0, 7, 0)));
        r.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        r.setAlignmentX(LEFT_ALIGNMENT);
        JLabel l = Theme.label(left, Theme.BODY, Theme.TEXT);
        if (icon != null) { l.setIcon(icon); l.setIconTextGap(10); }
        r.add(l, BorderLayout.CENTER);
        r.add(Theme.label(right, new Font("Segoe UI", Font.BOLD, 13), rightColor), BorderLayout.EAST);
        return r;
    }

    @Override public void refresh() {
        Database db = app.db;
        int n = db.vendas.size();
        kFat.setText(Theme.brl(db.faturamento()));
        kVendas.setText(String.valueOf(n));
        kTicket.setText(Theme.brl(n == 0 ? 0 : db.faturamento() / n));
        kEstoque.setText(Theme.brl(db.valorEstoque()));
        chart.values = db.ultimos7Dias();
        chart.repaint();

        // ranking por quantidade vendida
        final Map<String, Integer> qtd = new HashMap<String, Integer>();
        for (Database.Venda v : db.vendas) {
            Integer q = qtd.get(v.produto);
            qtd.put(v.produto, (q == null ? 0 : q) + v.quantidade);
        }
        List<String> nomes = new ArrayList<String>(qtd.keySet());
        Collections.sort(nomes, new Comparator<String>() {
            @Override public int compare(String a, String b) { return qtd.get(b) - qtd.get(a); }
        });
        ranking.removeAll();
        for (int i = 0; i < Math.min(5, nomes.size()); i++) ranking.add(row((i + 1) + ".  " + nomes.get(i), qtd.get(nomes.get(i)) + " un.", Theme.ACCENT_2));
        if (nomes.isEmpty()) ranking.add(row("Nenhuma venda ainda.", "", Theme.MUTED));

        SimpleDateFormat fmt = new SimpleDateFormat("dd/MM");
        recent.removeAll();
        for (int i = 0; i < Math.min(5, db.vendas.size()); i++) {
            Database.Venda v = db.vendas.get(i);
            recent.add(row("#" + v.id + "  " + fmt.format(v.data) + "  ·  " + v.cliente, Theme.brl(v.total), Theme.OK));
        }
        if (db.vendas.isEmpty()) recent.add(row("Nenhuma venda ainda.", "", Theme.MUTED));

        alerts.removeAll();
        for (Database.Produto p : db.produtos) {
            if (p.baixo()) alerts.add(row(p.nome, p.estoque + " un. (mín. " + p.minimo + ")", Theme.ACCENT_2, Theme.icon("warn", Theme.ACCENT_2)));
        }
        if (db.itensBaixos() == 0) alerts.add(row("Tudo certo: nenhum produto abaixo do mínimo.", "", Theme.OK, Theme.icon("ok", Theme.OK)));
        revalidate();
        repaint();
    }

    /** Gráfico de barras desenhado com Java2D. */
    static class Chart extends JComponent {
        double[] values = new double[7];

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight(), bottom = h - 22, n = values.length;
            double max = 1;
            for (double v : values) max = Math.max(max, v);
            int gap = 14, bw = (w - gap * (n - 1)) / n;
            SimpleDateFormat fmt = new SimpleDateFormat("EEE", new Locale("pt", "BR"));
            g2.setFont(Theme.SMALL);
            for (int i = 0; i < n; i++) {
                int x = i * (bw + gap);
                int bh = (int) ((bottom - 18) * (values[i] / max));
                g2.setPaint(new GradientPaint(0, bottom - bh, Theme.ACCENT_2, 0, bottom, Theme.ACCENT));
                g2.fillRoundRect(x, bottom - Math.max(bh, 3), bw, Math.max(bh, 3), 8, 8);
                Calendar c = Calendar.getInstance();
                c.add(Calendar.DAY_OF_MONTH, i - (n - 1));
                String d = fmt.format(c.getTime()).replace(".", "");
                FontMetrics fm = g2.getFontMetrics();
                g2.setColor(Theme.MUTED);
                g2.drawString(d, x + (bw - fm.stringWidth(d)) / 2, h - 4);
                if (values[i] > 0) {
                    String val = "R$ " + Math.round(values[i]);
                    g2.setColor(Theme.TEXT);
                    g2.drawString(val, x + (bw - fm.stringWidth(val)) / 2, bottom - bh - 5);
                }
            }
            g2.dispose();
        }
    }
}
