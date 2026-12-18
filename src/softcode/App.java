package softcode;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** SoftCode — sistema de gestão desktop (clientes, produtos, estoque e vendas). */
public class App extends JFrame {

    /** Toda tela do sistema sabe se redesenhar quando os dados mudam. */
    public interface Screen { void refresh(); }

    final Database db;
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final List<Screen> screens = new ArrayList<Screen>();
    private final List<JButton> navButtons = new ArrayList<JButton>();
    private final JLabel title = Theme.label("Dashboard", Theme.TITLE, Theme.TEXT);

    public App() {
        super("SoftCode — Sistema de Gestão");
        db = Database.load();

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 680));
        setSize(1280, 780);
        setLocationRelativeTo(null);
        setIconImage(icon(64));
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent e) { db.save(); System.exit(0); }
        });

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG);
        root.add(sidebar(), BorderLayout.WEST);

        JPanel main = new JPanel(new BorderLayout(0, 18));
        main.setBackground(Theme.BG);
        main.setBorder(new EmptyBorder(24, 28, 24, 28));
        main.add(header(), BorderLayout.NORTH);
        content.setOpaque(false);
        main.add(content, BorderLayout.CENTER);
        root.add(main, BorderLayout.CENTER);
        setContentPane(root);

        addScreen("Dashboard", new DashboardPanel(this));
        addScreen("Clientes", new ClientesPanel(this));
        addScreen("Produtos", new ProdutosPanel(this));
        addScreen("Vendas", new VendasPanel(this));
        show("Dashboard");
    }

    private JPanel sidebar() {
        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(Theme.SIDE);
        side.setPreferredSize(new Dimension(230, 0));
        side.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.LINE), new EmptyBorder(22, 14, 18, 14)));

        JLabel brand = new JLabel("SoftCode", new ImageIcon(icon(30)), SwingConstants.LEFT);
        brand.setIconTextGap(10);
        brand.setFont(new Font("Segoe UI", Font.BOLD, 20));
        brand.setForeground(Theme.TEXT);
        brand.setAlignmentX(LEFT_ALIGNMENT);
        side.add(brand);
        side.add(Box.createVerticalStrut(6));
        JLabel tag = Theme.label("Sistema de Gestão", Theme.SMALL, Theme.MUTED);
        tag.setBorder(new EmptyBorder(0, 40, 0, 0));
        tag.setAlignmentX(LEFT_ALIGNMENT);
        side.add(tag);
        side.add(Box.createVerticalStrut(28));

        String[] items = {"Dashboard", "Clientes", "Produtos", "Vendas"};
        for (final String it : items) {
            final JButton b = new JButton(it);
            b.setName(it);
            b.setIconTextGap(12);
            b.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            b.setForeground(Theme.MUTED);
            b.setBackground(Theme.SIDE);
            b.setOpaque(true);
            b.setHorizontalAlignment(SwingConstants.LEFT);
            b.setBorder(new EmptyBorder(11, 12, 11, 12));
            b.setFocusPainted(false);
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            b.setAlignmentX(LEFT_ALIGNMENT);
            b.addActionListener(new ActionListener() {
                @Override public void actionPerformed(ActionEvent e) { show(it); }
            });
            navButtons.add(b);
            side.add(b);
            side.add(Box.createVerticalStrut(4));
        }

        side.add(Box.createVerticalGlue());
        JLabel info = Theme.label("<html>Dados salvos em:<br>" + Database.dataPath().replace(new java.io.File(System.getProperty("user.home")).getAbsolutePath(), "~") + "</html>", Theme.SMALL, Theme.MUTED);
        info.setAlignmentX(LEFT_ALIGNMENT);
        side.add(info);
        side.add(Box.createVerticalStrut(8));
        JLabel ver = Theme.label("v1.0 · por Anderson Costa", Theme.SMALL, Theme.MUTED);
        ver.setAlignmentX(LEFT_ALIGNMENT);
        side.add(ver);
        return side;
    }

    private JPanel header() {
        JPanel h = new JPanel(new BorderLayout());
        h.setOpaque(false);
        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);
        left.add(title);
        String hoje = new SimpleDateFormat("EEEE, d 'de' MMMM 'de' yyyy", new Locale("pt", "BR")).format(new Date()).toLowerCase(new Locale("pt", "BR"));
        left.add(Theme.label(Character.toUpperCase(hoje.charAt(0)) + hoje.substring(1), Theme.SMALL, Theme.MUTED));
        h.add(left, BorderLayout.WEST);

        JButton nova = Theme.button("+  Nova venda", true);
        nova.addActionListener(new ActionListener() {
            @Override public void actionPerformed(ActionEvent e) { VendasPanel.novaVenda(App.this); }
        });
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        right.setOpaque(false);
        right.add(nova);
        h.add(right, BorderLayout.EAST);
        return h;
    }

    private void addScreen(String name, JPanel panel) {
        content.add(panel, name);
        screens.add((Screen) panel);
    }

    void show(String name) {
        title.setText(name);
        cards.show(content, name);
        for (JButton b : navButtons) {
            boolean on = b.getName().equals(name);
            b.setBackground(on ? new Color(0xF9, 0x73, 0x16, 40) : Theme.SIDE);
            b.setForeground(on ? Theme.TEXT : Theme.MUTED);
            b.setFont(new Font("Segoe UI", on ? Font.BOLD : Font.PLAIN, 14));
            b.setIcon(Theme.icon(b.getName().toLowerCase(), on ? Theme.ACCENT : Theme.MUTED));
        }
        refreshAll();
    }

    /** Salva e atualiza todas as telas. */
    void changed() {
        db.save();
        refreshAll();
    }

    private void refreshAll() {
        for (Screen s : screens) s.refresh();
    }

    void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "SoftCode", JOptionPane.WARNING_MESSAGE);
    }

    /** Uso interno: salva um PNG de cada tela (para documentação) e fecha. */
    private void screenshots(final java.io.File dir) {
        dir.mkdirs();
        final String[] names = {"Dashboard", "Clientes", "Produtos", "Vendas"};
        final int[] i = {0};
        final Timer t = new Timer(700, null);
        t.addActionListener(new ActionListener() {
            @Override public void actionPerformed(ActionEvent e) {
                if (i[0] > 0) {
                    java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(getContentPane().getWidth(), getContentPane().getHeight(), java.awt.image.BufferedImage.TYPE_INT_RGB);
                    Graphics2D g = img.createGraphics();
                    getContentPane().paint(g);
                    g.dispose();
                    try { javax.imageio.ImageIO.write(img, "png", new java.io.File(dir, names[i[0] - 1].toLowerCase() + ".png")); }
                    catch (java.io.IOException ex) { ex.printStackTrace(); }
                }
                if (i[0] == names.length) { t.stop(); dispose(); return; }
                show(names[i[0]++]);
            }
        });
        t.start();
    }

    /** Ícone desenhado em código: quadrado laranja com "</>". */
    static Image icon(int size) {
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(size, size, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setPaint(new GradientPaint(0, 0, Theme.ACCENT, size, size, Theme.ACCENT_2));
        g.fillRoundRect(0, 0, size, size, size / 3, size / 3);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Consolas", Font.BOLD, (int) (size * 0.42)));
        FontMetrics fm = g.getFontMetrics();
        String s = "</>";
        g.drawString(s, (size - fm.stringWidth(s)) / 2, (size - fm.getHeight()) / 2 + fm.getAscent());
        g.dispose();
        return img;
    }

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); } catch (Exception ignored) {}
        Theme.install();
        final String shots = args.length == 2 && "--screenshot".equals(args[0]) ? args[1] : null;
        SwingUtilities.invokeLater(new Runnable() {
            @Override public void run() {
                App app = new App();
                app.setVisible(true);
                if (shots != null) app.screenshots(new java.io.File(shots));
            }
        });
    }
}
