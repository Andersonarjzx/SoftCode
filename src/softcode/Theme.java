package softcode;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.NumberFormat;
import java.util.Locale;

/** Cores, fontes e componentes com o visual do SoftCode. */
public final class Theme {
    private Theme() {}

    public static final Color BG = new Color(0x0F, 0x12, 0x1A);
    public static final Color SIDE = new Color(0x13, 0x17, 0x22);
    public static final Color CARD = new Color(0x1A, 0x1F, 0x2E);
    public static final Color LINE = new Color(0x2A, 0x31, 0x45);
    public static final Color TEXT = new Color(0xEE, 0xF1, 0xF8);
    public static final Color MUTED = new Color(0x8C, 0x95, 0xAD);
    public static final Color ACCENT = new Color(0xF9, 0x73, 0x16);
    public static final Color ACCENT_2 = new Color(0xFB, 0xBF, 0x24);
    public static final Color OK = new Color(0x34, 0xD3, 0x99);
    public static final Color ERR = new Color(0xF8, 0x71, 0x71);

    public static final Font TITLE = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font H2 = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font BODY = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font KPI = new Font("Segoe UI", Font.BOLD, 22);

    private static final NumberFormat BRL = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    public static String brl(double v) { return BRL.format(v); }

    /** Ajusta os diálogos padrão do Swing ao tema escuro. */
    public static void install() {
        UIManager.put("OptionPane.background", CARD);
        UIManager.put("Panel.background", CARD);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("Label.font", BODY);
        UIManager.put("TextField.background", BG);
        UIManager.put("TextField.foreground", TEXT);
        UIManager.put("TextField.caretForeground", TEXT);
        UIManager.put("ComboBox.background", BG);
        UIManager.put("ComboBox.foreground", TEXT);
        UIManager.put("ComboBox.selectionBackground", ACCENT);
        UIManager.put("Spinner.background", BG);
        UIManager.put("FormattedTextField.background", BG);
        UIManager.put("FormattedTextField.foreground", TEXT);
        UIManager.put("Button.background", LINE);
        UIManager.put("Button.foreground", TEXT);
        UIManager.put("ScrollBar.thumb", LINE);
        UIManager.put("ScrollBar.track", BG);
        UIManager.put("ToolTip.background", CARD);
        UIManager.put("ToolTip.foreground", TEXT);
    }

    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    /** Painel com cantos arredondados. */
    public static class Card extends JPanel {
        private final Color fill;
        public Card(LayoutManager lm) { this(lm, CARD); }
        public Card(LayoutManager lm, Color fill) {
            super(lm);
            this.fill = fill;
            setOpaque(false);
            setBorder(new EmptyBorder(16, 18, 16, 18));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.setColor(LINE);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Botão plano: primary (laranja) ou secundário. */
    public static JButton button(String text, boolean primary) {
        final Color base = primary ? ACCENT : CARD;
        final Color hover = primary ? new Color(0xFB, 0x8A, 0x3C) : LINE;
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? hover : base);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                if (!primary) { g2.setColor(LINE); g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10); }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setForeground(primary ? Color.WHITE : TEXT);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setRolloverEnabled(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(9, 16, 9, 16));
        return b;
    }

    /** Tabela escura com linhas zebradas. */
    public static JTable table(javax.swing.table.TableModel model) {
        JTable t = new JTable(model);
        t.setFont(BODY);
        t.setRowHeight(36);
        t.setBackground(CARD);
        t.setForeground(TEXT);
        t.setGridColor(LINE);
        t.setShowVerticalLines(false);
        t.setSelectionBackground(new Color(0xF9, 0x73, 0x16, 70));
        t.setSelectionForeground(TEXT);
        t.setFillsViewportHeight(true);
        t.setAutoCreateRowSorter(true);
        t.setDefaultRenderer(Object.class, new ZebraRenderer());
        t.setDefaultRenderer(Number.class, new ZebraRenderer());
        t.setDefaultRenderer(Double.class, new ZebraRenderer());
        t.setDefaultRenderer(Integer.class, new ZebraRenderer());
        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tb, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tb, v, s, f, r, c);
                l.setText(v == null ? "" : v.toString().toUpperCase());
                l.setFont(new Font("Segoe UI", Font.BOLD, 11));
                l.setForeground(MUTED);
                l.setBackground(SIDE);
                l.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, LINE), new EmptyBorder(8, 12, 8, 12)));
                return l;
            }
        });
        return t;
    }

    public static JScrollPane scroll(Component c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(BorderFactory.createLineBorder(LINE));
        sp.getViewport().setBackground(CARD);
        sp.setBackground(CARD);
        return sp;
    }

    static class ZebraRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, sel, false, row, col);
            l.setBorder(new EmptyBorder(0, 12, 0, 12));
            if (v instanceof Double) { l.setText(brl((Double) v)); l.setHorizontalAlignment(RIGHT); }
            else if (v instanceof Integer) l.setHorizontalAlignment(CENTER);
            else l.setHorizontalAlignment(LEFT);
            if (!sel) l.setBackground(row % 2 == 0 ? CARD : new Color(0x1D, 0x23, 0x33));
            l.setForeground(TEXT);
            return l;
        }
    }

    /** Campo de texto escuro. */
    public static JTextField field(String value) {
        JTextField f = new JTextField(value, 22);
        f.setFont(BODY);
        f.setBackground(BG);
        f.setForeground(TEXT);
        f.setCaretColor(TEXT);
        f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE), new EmptyBorder(7, 9, 7, 9)));
        return f;
    }

    /** Ícones simples desenhados em código (não dependem de fontes). */
    public static Icon icon(final String kind, final Color color) {
        return new Icon() {
            public int getIconWidth() { return 16; }
            public int getIconHeight() { return 16; }
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.translate(x, y);
                if ("dashboard".equals(kind)) {
                    g2.fillRoundRect(1, 1, 6, 8, 2, 2); g2.fillRoundRect(9, 1, 6, 5, 2, 2);
                    g2.fillRoundRect(1, 11, 6, 4, 2, 2); g2.fillRoundRect(9, 8, 6, 7, 2, 2);
                } else if ("clientes".equals(kind)) {
                    g2.drawOval(5, 1, 6, 6); g2.drawArc(2, 9, 12, 12, 0, 180);
                } else if ("produtos".equals(kind)) {
                    g2.drawRoundRect(2, 3, 12, 11, 3, 3); g2.drawLine(2, 7, 14, 7); g2.drawLine(7, 10, 9, 10);
                } else if ("vendas".equals(kind)) {
                    g2.drawPolyline(new int[] {1, 6, 9, 15}, new int[] {13, 7, 10, 3}, 4);
                    g2.drawPolyline(new int[] {11, 15, 15}, new int[] {3, 3, 7}, 3);
                } else if ("warn".equals(kind)) {
                    g2.drawPolygon(new int[] {8, 15, 1}, new int[] {2, 14, 14}, 3);
                    g2.drawLine(8, 6, 8, 10); g2.fillOval(7, 11, 2, 2);
                } else if ("ok".equals(kind)) {
                    g2.drawPolyline(new int[] {2, 6, 14}, new int[] {8, 12, 4}, 3);
                }
                g2.dispose();
            }
        };
    }

    /** Adiciona efeito hover simples a um componente. */
    public static void hover(final JComponent c, final Color normal, final Color over) {
        c.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { c.setBackground(over); }
            @Override public void mouseExited(MouseEvent e) { c.setBackground(normal); }
        });
    }
}
