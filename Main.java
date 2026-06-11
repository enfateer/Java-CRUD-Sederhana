
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

public class Main extends JFrame {

    // ─── Color Palette (Dark Modern Theme) ───────────────────────────────────
    private static final Color BG_DARK      = new Color(15,  17,  26);
    private static final Color BG_CARD      = new Color(22,  26,  37);
    private static final Color BG_INPUT     = new Color(30,  35,  50);
    private static final Color ACCENT_BLUE  = new Color(99, 179, 237);
    private static final Color ACCENT_GREEN = new Color(72, 199, 142);
    private static final Color ACCENT_AMBER = new Color(251, 191, 36);
    private static final Color ACCENT_RED   = new Color(252, 100, 100);
    private static final Color ACCENT_CYAN  = new Color(56,  189, 248);
    private static final Color TEXT_PRIMARY  = new Color(240, 245, 255);
    private static final Color TEXT_MUTED    = new Color(120, 140, 170);
    private static final Color BORDER_COLOR  = new Color(40,  50,  70);
    private static final Color TABLE_STRIPE  = new Color(26,  30,  44);
    private static final Color TABLE_HOVER   = new Color(35,  55,  90);
    private static final Color TABLE_SELECT  = new Color(45,  90, 150);

    private static final Font  FONT_UI   = new Font("Segoe UI", Font.PLAIN,  13);
    private static final Font  FONT_BOLD = new Font("Segoe UI", Font.BOLD,   13);
    private static final Font  FONT_HEADING = new Font("Segoe UI", Font.BOLD, 26);
    private static final Font  FONT_SUB    = new Font("Segoe UI", Font.PLAIN, 12);

    // ─── Fields ───────────────────────────────────────────────────────────────
    private JTextField txtNama;
    private JTextField txtHarga;
    private JTextField txtCari;
    private JTable table;
    private DefaultTableModel model;
    private int selectedRow = -1;
    private int nextId = 1;
    private JLabel statusLabel;

    // ─── Constructor ──────────────────────────────────────────────────────────
    public Main() {
        setTitle("Manajemen Produk");
        setSize(960, 640);
        setMinimumSize(new Dimension(780, 500));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setBackground(BG_DARK);

        // Root panel
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_DARK);
        root.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        root.add(buildHeader(),     BorderLayout.NORTH);
        root.add(buildCenter(),     BorderLayout.CENTER);
        root.add(buildStatusBar(),  BorderLayout.SOUTH);

        add(root);
        wireEvents();
        setStatus("Siap. Tambahkan produk baru untuk memulai.");
    }

    // ─── Header ───────────────────────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel header = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(20, 30, 60),
                        getWidth(), 0, new Color(10, 40, 80)
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                // decorative accent line at bottom
                g2.setColor(ACCENT_BLUE);
                g2.setStroke(new BasicStroke(2f));
                g2.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
                g2.dispose();
            }
        };
        header.setLayout(new BorderLayout());
        header.setPreferredSize(new Dimension(0, 80));
        header.setOpaque(true);

        JPanel inner = new JPanel(new GridBagLayout());
        inner.setOpaque(false);

        // Title
        JLabel titleLabel = new JLabel("MANAJEMEN PRODUK");
        titleLabel.setFont(FONT_HEADING);
        titleLabel.setForeground(TEXT_PRIMARY);

        // Subtitle
        JLabel subLabel = new JLabel("Sistem CRUD Data Produk");
        subLabel.setFont(FONT_SUB);
        subLabel.setForeground(ACCENT_BLUE);

        JPanel textStack = new JPanel();
        textStack.setOpaque(false);
        textStack.setLayout(new BoxLayout(textStack, BoxLayout.Y_AXIS));
        textStack.add(titleLabel);
        textStack.add(subLabel);

        // Badge / icon area
        JLabel badge = new JLabel("  📦 ");
        badge.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 30));
        badge.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 12));

        inner.add(badge);
        inner.add(textStack);

        header.add(inner, BorderLayout.WEST);
        header.setBorder(BorderFactory.createEmptyBorder(8, 24, 8, 24));
        return header;
    }

    // ─── Center (Form + Buttons + Table) ─────────────────────────────────────
    private JPanel buildCenter() {
        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setBackground(BG_DARK);
        center.setBorder(BorderFactory.createEmptyBorder(20, 24, 10, 24));

        center.add(buildFormCard(), BorderLayout.NORTH);
        center.add(buildTableCard(), BorderLayout.CENTER);

        return center;
    }

    // ─── Form Card ────────────────────────────────────────────────────────────
    private JPanel buildFormCard() {
        JPanel card = makeCard();
        card.setLayout(new BorderLayout(0, 14));

        // Card title
        JLabel cardTitle = new JLabel("  Input Produk");
        cardTitle.setFont(FONT_BOLD);
        cardTitle.setForeground(ACCENT_BLUE);
        cardTitle.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR));
        cardTitle.setPreferredSize(new Dimension(0, 30));
        card.add(cardTitle, BorderLayout.NORTH);

        // Field rows (2-column grid)
        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill   = GridBagConstraints.HORIZONTAL;

        // Row 0: Nama Produk + Harga Produk
        gbc.gridy = 0; gbc.gridx = 0; gbc.weightx = 0;
        fields.add(makeLabel("Nama Produk"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        txtNama = makeTextField("Masukkan nama produk...");
        fields.add(txtNama, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        fields.add(makeLabel("Harga Produk"), gbc);
        gbc.gridx = 3; gbc.weightx = 1;
        txtHarga = makeTextField("Masukkan harga produk...");
        fields.add(txtHarga, gbc);

        // Row 1: Search
        gbc.gridy = 1; gbc.gridx = 0; gbc.weightx = 0;
        fields.add(makeLabel("Cari Produk"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        txtCari = makeTextField("Ketik nama produk yang dicari...");
        fields.add(txtCari, gbc);

        // placeholder for alignment
        gbc.gridx = 2; gbc.weightx = 0;
        fields.add(new JLabel(""), gbc);
        gbc.gridx = 3; gbc.weightx = 1;
        fields.add(new JLabel(""), gbc);

        card.add(fields, BorderLayout.CENTER);
        card.add(buildButtonRow(), BorderLayout.SOUTH);

        return card;
    }

    // ─── Button Row ───────────────────────────────────────────────────────────
    private JPanel buildButtonRow() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        row.setOpaque(false);

        row.add(makeButton("＋ Tambah", ACCENT_GREEN,   "btnTambah"));
        row.add(makeButton("✎  Edit",   ACCENT_AMBER,   "btnEdit"));
        row.add(makeButton("✕  Hapus",  ACCENT_RED,     "btnHapus"));
        row.add(makeButton("⌕  Cari",   ACCENT_BLUE,    "btnCari"));
        row.add(makeSeparator());
        row.add(makeButton("↺  Reset",  TEXT_MUTED,     "btnReset"));

        return row;
    }

    // ─── Table Card ───────────────────────────────────────────────────────────
    private JPanel buildTableCard() {
        JPanel card = makeCard();
        card.setLayout(new BorderLayout(0, 10));

        JLabel cardTitle = new JLabel("  Daftar Produk");
        cardTitle.setFont(FONT_BOLD);
        cardTitle.setForeground(ACCENT_CYAN);
        cardTitle.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR));
        cardTitle.setPreferredSize(new Dimension(0, 30));
        card.add(cardTitle, BorderLayout.NORTH);

        String[] columns = {"ID", "Nama Produk", "Harga"};
        model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(model);
        styleTable();

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setBackground(BG_CARD);
        scroll.getViewport().setBackground(BG_CARD);
        scroll.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        scroll.getHorizontalScrollBar().setUI(new ModernScrollBarUI());

        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    // ─── Status Bar ───────────────────────────────────────────────────────────
    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(10, 14, 22));
        bar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COLOR));
        bar.setPreferredSize(new Dimension(0, 28));

        statusLabel = new JLabel("  Siap.");
        statusLabel.setFont(FONT_SUB);
        statusLabel.setForeground(TEXT_MUTED);

        JLabel versionLabel = new JLabel("v1.0  ");
        versionLabel.setFont(FONT_SUB);
        versionLabel.setForeground(new Color(60, 70, 90));

        bar.add(statusLabel,  BorderLayout.WEST);
        bar.add(versionLabel, BorderLayout.EAST);
        return bar;
    }

    // ─── Wire Events ─────────────────────────────────────────────────────────
    private void wireEvents() {
        // Button listeners
        JPanel btnRow = findButtonRow();
        for (Component c : btnRow.getComponents()) {
            if (c instanceof JButton btn) {
                switch (btn.getName()) {
                    case "btnTambah" -> btn.addActionListener(e -> tambahProduk());
                    case "btnEdit"   -> btn.addActionListener(e -> editProduk());
                    case "btnHapus"  -> btn.addActionListener(e -> hapusProduk());
                    case "btnCari"   -> btn.addActionListener(e -> cariProduk());
                    case "btnReset"  -> btn.addActionListener(e -> resetForm());
                }
            }
        }

        // Live search on Enter
        txtCari.addActionListener(e -> cariProduk());

        // Table selection
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                selectedRow = table.getSelectedRow();
                if (selectedRow != -1) {
                    txtNama.setText(model.getValueAt(selectedRow, 1).toString());
                    txtHarga.setText(model.getValueAt(selectedRow, 2).toString());
                    setStatus("Baris " + (selectedRow + 1) + " dipilih — " +
                              model.getValueAt(selectedRow, 1));
                }
            }
        });
    }

    // helper: find the button row panel
    private JPanel findButtonRow() {
        // traverse: root → center → formCard → buttonRow
        JPanel root      = (JPanel) getContentPane().getComponent(0);
        JPanel center    = (JPanel) root.getComponent(1);
        JPanel formCard  = (JPanel) center.getComponent(0);
        return (JPanel)  formCard.getComponent(2); // SOUTH
    }

    // ─── CRUD Methods ────────────────────────────────────────────────────────
    private void tambahProduk() {
        String nama  = txtNama.getText().trim();
        String harga = txtHarga.getText().trim();
        if (nama.isEmpty() || harga.isEmpty()) {
            showError("Nama dan harga produk wajib diisi!");
            return;
        }
        model.addRow(new Object[]{nextId++, nama, harga});
        setStatus("✔  Produk \"" + nama + "\" berhasil ditambahkan.");
        resetForm();
    }

    private void editProduk() {
        if (selectedRow == -1) { showError("Pilih baris data terlebih dahulu!"); return; }
        String nama  = txtNama.getText().trim();
        String harga = txtHarga.getText().trim();
        if (nama.isEmpty() || harga.isEmpty()) { showError("Nama dan harga tidak boleh kosong!"); return; }
        model.setValueAt(nama,  selectedRow, 1);
        model.setValueAt(harga, selectedRow, 2);
        setStatus("✔  Produk berhasil diperbarui.");
        resetForm();
    }

    private void hapusProduk() {
        if (selectedRow == -1) { showError("Pilih baris data terlebih dahulu!"); return; }
        String nama = model.getValueAt(selectedRow, 1).toString();
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Hapus produk \"" + nama + "\"?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        model.removeRow(selectedRow);
        renumberIds();
        setStatus("✔  Produk \"" + nama + "\" berhasil dihapus.");
        resetForm();
    }

    private void cariProduk() {
        String keyword = txtCari.getText().trim().toLowerCase();
        if (keyword.isEmpty()) { setStatus("Ketik nama produk di kolom Cari."); return; }
        for (int i = 0; i < model.getRowCount(); i++) {
            if (model.getValueAt(i, 1).toString().toLowerCase().contains(keyword)) {
                table.setRowSelectionInterval(i, i);
                table.scrollRectToVisible(table.getCellRect(i, 0, true));
                setStatus("✔  Produk ditemukan pada baris " + (i + 1) + ".");
                return;
            }
        }
        setStatus("✘  Produk \"" + keyword + "\" tidak ditemukan.");
        JOptionPane.showMessageDialog(this, "Produk tidak ditemukan!", "Hasil Pencarian",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void resetForm() {
        txtNama.setText("");
        txtHarga.setText("");
        txtCari.setText("");
        table.clearSelection();
        selectedRow = -1;
    }

    private void renumberIds() {
        for (int i = 0; i < model.getRowCount(); i++) model.setValueAt(i + 1, i, 0);
        nextId = model.getRowCount() + 1;
    }

    // ─── UI Helpers ──────────────────────────────────────────────────────────
    private JPanel makeCard() {
        JPanel card = new JPanel();
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));
        return card;
    }

    private JLabel makeLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_BOLD);
        lbl.setForeground(TEXT_MUTED);
        lbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));
        return lbl;
    }

    private JTextField makeTextField(String placeholder) {
        JTextField tf = new JTextField(18) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setColor(TEXT_MUTED);
                    g2.setFont(FONT_UI.deriveFont(Font.ITALIC));
                    FontMetrics fm = g2.getFontMetrics();
                    int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                    g2.drawString(placeholder, 10, y);
                    g2.dispose();
                }
            }
        };
        tf.setFont(FONT_UI);
        tf.setForeground(TEXT_PRIMARY);
        tf.setBackground(BG_INPUT);
        tf.setCaretColor(ACCENT_BLUE);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        tf.setPreferredSize(new Dimension(200, 36));

        // Focus highlight
        tf.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                tf.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(ACCENT_BLUE, 1, true),
                        BorderFactory.createEmptyBorder(6, 10, 6, 10)));
                tf.repaint();
            }
            @Override public void focusLost(FocusEvent e) {
                tf.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                        BorderFactory.createEmptyBorder(6, 10, 6, 10)));
                tf.repaint();
            }
        });
        return tf;
    }

    private JButton makeButton(String text, Color accentColor, String name) {
        JButton btn = new JButton(text) {
            private float alpha = 0f;
            private Timer timer;
            {
                setOpaque(false);
                setContentAreaFilled(false);
                setBorderPainted(false);
                setFocusPainted(false);
                setName(name);
            }
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color base  = new Color(
                        accentColor.getRed()   / 255f * 0.15f,
                        accentColor.getGreen() / 255f * 0.15f,
                        accentColor.getBlue()  / 255f * 0.15f, 1f
                );
                // interpolate base → hover
                Color fill = blend(
                        new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), 30),
                        new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), 80),
                        alpha);

                g2.setColor(fill);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);

                // border
                g2.setColor(blend(
                        new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), 100),
                        accentColor,
                        alpha));
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);

                g2.dispose();
                super.paintComponent(g);
            }
        };

        btn.setName(name);
        btn.setText(text);
        btn.setFont(FONT_BOLD);
        btn.setForeground(accentColor);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(120, 38));
        btn.setBorder(BorderFactory.createEmptyBorder(5, 14, 5, 14));

        // Hover animation
        final float[] hoverAlpha = {0f};
        final Timer[] timer = {null};
        final boolean[] hovered = {false};

        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                hovered[0] = true;
                if (timer[0] != null) timer[0].stop();
                timer[0] = new Timer(12, ev -> {
                    hoverAlpha[0] = Math.min(1f, hoverAlpha[0] + 0.12f);
                    setButtonAlpha(btn, hoverAlpha[0]);
                    btn.repaint();
                    if (hoverAlpha[0] >= 1f) timer[0].stop();
                });
                timer[0].start();
            }
            @Override public void mouseExited(MouseEvent e) {
                hovered[0] = false;
                if (timer[0] != null) timer[0].stop();
                timer[0] = new Timer(12, ev -> {
                    hoverAlpha[0] = Math.max(0f, hoverAlpha[0] - 0.12f);
                    setButtonAlpha(btn, hoverAlpha[0]);
                    btn.repaint();
                    if (hoverAlpha[0] <= 0f) timer[0].stop();
                });
                timer[0].start();
            }
            @Override public void mousePressed(MouseEvent e) {
                btn.setForeground(Color.WHITE);
            }
            @Override public void mouseReleased(MouseEvent e) {
                btn.setForeground(accentColor);
            }
        });

        return btn;
    }

    // Store hover alpha in client property
    private void setButtonAlpha(JButton btn, float alpha) {
        btn.putClientProperty("hoverAlpha", alpha);
    }

    private float getButtonAlpha(JButton btn) {
        Object v = btn.getClientProperty("hoverAlpha");
        return v instanceof Float f ? f : 0f;
    }

    private Color blend(Color c1, Color c2, float t) {
        t = Math.max(0, Math.min(1, t));
        return new Color(
                (int)(c1.getRed()   + (c2.getRed()   - c1.getRed())   * t),
                (int)(c1.getGreen() + (c2.getGreen() - c1.getGreen()) * t),
                (int)(c1.getBlue()  + (c2.getBlue()  - c1.getBlue())  * t),
                (int)(c1.getAlpha() + (c2.getAlpha() - c1.getAlpha()) * t)
        );
    }

    private JSeparator makeSeparator() {
        JSeparator sep = new JSeparator(SwingConstants.VERTICAL);
        sep.setPreferredSize(new Dimension(1, 30));
        sep.setForeground(BORDER_COLOR);
        return sep;
    }

    private void styleTable() {
        table.setBackground(BG_CARD);
        table.setForeground(TEXT_PRIMARY);
        table.setFont(FONT_UI);
        table.setRowHeight(36);
        table.setGridColor(BORDER_COLOR);
        table.setSelectionBackground(TABLE_SELECT);
        table.setSelectionForeground(Color.WHITE);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);

        // Header
        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(20, 28, 48));
        header.setForeground(ACCENT_CYAN);
        header.setFont(FONT_BOLD);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, ACCENT_BLUE));
        header.setPreferredSize(new Dimension(0, 40));
        header.setReorderingAllowed(false);

        // Column widths
        TableColumnModel cm = table.getColumnModel();
        cm.getColumn(0).setPreferredWidth(50);
        cm.getColumn(0).setMaxWidth(70);
        cm.getColumn(1).setPreferredWidth(400);
        cm.getColumn(2).setPreferredWidth(180);

        // Alternating row renderer
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean isSelected, boolean hasFocus, int row, int col) {
                super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col);
                setFont(FONT_UI);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                if (isSelected) {
                    setBackground(TABLE_SELECT);
                    setForeground(Color.WHITE);
                } else {
                    setBackground(row % 2 == 0 ? BG_CARD : TABLE_STRIPE);
                    setForeground(TEXT_PRIMARY);
                }
                if (col == 2) {
                    // Price column: right-align and accent color
                    setHorizontalAlignment(RIGHT);
                    if (!isSelected) setForeground(ACCENT_GREEN);
                } else {
                    setHorizontalAlignment(col == 0 ? CENTER : LEFT);
                }
                return this;
            }
        });
    }

    private void setStatus(String msg) {
        if (statusLabel != null) statusLabel.setText("  " + msg);
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Peringatan",
                JOptionPane.WARNING_MESSAGE);
    }

    // ─── Custom Scroll Bar UI ────────────────────────────────────────────────
    static class ModernScrollBarUI extends javax.swing.plaf.basic.BasicScrollBarUI {
        @Override protected void configureScrollBarColors() {
            thumbColor         = new Color(60, 80, 120);
            trackColor         = new Color(15, 17, 26);
            thumbHighlightColor = new Color(80, 110, 160);
        }
        @Override protected JButton createDecreaseButton(int o) { return noButton(); }
        @Override protected JButton createIncreaseButton(int o) { return noButton(); }
        @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isDragging ? new Color(99, 179, 237) : thumbColor);
            g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 6, 6);
            g2.dispose();
        }
        @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            g.setColor(trackColor);
            g.fillRect(r.x, r.y, r.width, r.height);
        }
        private JButton noButton() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            return b;
        }
    }

    // ─── Main ────────────────────────────────────────────────────────────────
    public static void main(String[] args) {
        // Use system look and feel as base, then override
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        UIManager.put("OptionPane.background",          BG_CARD);
        UIManager.put("Panel.background",               BG_CARD);
        UIManager.put("OptionPane.messageForeground",   TEXT_PRIMARY);
        UIManager.put("Button.background",              BG_INPUT);
        UIManager.put("Button.foreground",              TEXT_PRIMARY);
        UIManager.put("Button.border",                  BorderFactory.createLineBorder(BORDER_COLOR));

        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}
