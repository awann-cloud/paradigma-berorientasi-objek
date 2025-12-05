import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class GameGUI extends JFrame {

    // --- PALET WARNA  ---
    private static final Color COL_BG_DARK = new Color(0x2e2723);      // Dark Brown
    private static final Color COL_CARD = new Color(0x7c3a43);    // Deep Red
    private static final Color COL_ACCENT = new Color(0x58c29e);  // Mint Green
    // private static final Color COL_TEXT = new Color(0xF5F5F5);    // White Smoke

    // --- Core Data ---
    private Account user;
    private MachineManager manajerMesin;
    private AccountManager accountManager;

    // --- UI Components ---
    private JPanel mainPanel;
    private CardLayout cardLayout;

    // Panel Names
    private static final String LOGIN_PANEL = "LOGIN";
    private static final String REGISTER_PANEL = "REGISTER";
    private static final String HOME_PANEL = "HOME";
    private static final String GACHA_PANEL = "GACHA";
    private static final String GACHA_ANIM_PANEL = "GACHA_ANIMATION";
    private static final String INVENTORY_PANEL = "INVENTORY";

    // Global Labels
    private JLabel lblUsernameInfo;
    private JLabel lblCoinInfo;

    // Animation Components
    private JLabel lblAnimText;
    private JLabel lblAnimResult;
    private JButton btnClaim;
    private JPanel pnlResultContainer;
    private Timer animTimer;

    public GameGUI() {
        // 1. Setup Data Backend (Menggunakan Class Asli)
        manajerMesin = new MachineManager(); // [cite: 27]
        accountManager = new AccountManager(); // [cite: 9]

        // 2. Setup Frame Dasar
        setTitle("Gacha Doll Simulator - UAS Project");
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);
        getContentPane().setBackground(COL_BG_DARK);

        // 3. Setup Layout
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(COL_BG_DARK);

        // 4. Tambahkan Halaman
        mainPanel.add(createLoginPanel(), LOGIN_PANEL);
        mainPanel.add(createRegisterPanel(), REGISTER_PANEL);
        mainPanel.add(createHomePanel(), HOME_PANEL);
        mainPanel.add(createGachaPanel(), GACHA_PANEL);
        mainPanel.add(createGachaAnimationPanel(), GACHA_ANIM_PANEL);
        mainPanel.add(createInventoryPanel(), INVENTORY_PANEL);

        add(mainPanel);
        
        // Mulai di halaman Login
        cardLayout.show(mainPanel, LOGIN_PANEL);
    }

    // ==========================================
    // 1. HALAMAN LOGIN
    // ==========================================
    private JPanel createLoginPanel() {
        JPanel outerPanel = new JPanel(new GridBagLayout());
        outerPanel.setBackground(COL_BG_DARK);

        RoundedPanel cardBox = new RoundedPanel(30, COL_CARD);
        cardBox.setLayout(new BoxLayout(cardBox, BoxLayout.Y_AXIS));
        cardBox.setBorder(new EmptyBorder(40, 50, 40, 50));

        JLabel title = new JLabel("Welcome Back");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(COL_ACCENT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField txtUser = createStyledTextField();
        JPasswordField txtPass = createStyledPasswordField();
        JButton btnLogin = createStyledButton("LOGIN", COL_ACCENT, COL_BG_DARK);
        JButton btnGoToReg = createLinkButton("Create New Account");

        
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnGoToReg.setAlignmentX(Component.LEFT_ALIGNMENT);

        cardBox.add(title);
        cardBox.add(Box.createVerticalStrut(30));
        addFormGroup(cardBox, "Username", txtUser);
        cardBox.add(Box.createVerticalStrut(15));
        addFormGroup(cardBox, "Password", txtPass);
        cardBox.add(Box.createVerticalStrut(30));
        cardBox.add(btnLogin);
        cardBox.add(Box.createVerticalStrut(15));
        cardBox.add(btnGoToReg);

        outerPanel.add(cardBox);

        btnLogin.addActionListener(e -> {
            String u = txtUser.getText();
            String p = new String(txtPass.getPassword());
            user = accountManager.login(u, p);
            
            if (user != null) {
                updateUserInfo();
                cardLayout.show(mainPanel, HOME_PANEL);
                txtUser.setText(""); txtPass.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Username atau Password Salah!", "Login Gagal", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnGoToReg.addActionListener(e -> cardLayout.show(mainPanel, REGISTER_PANEL));
        return outerPanel;
    }

    // ==========================================
    // 2. HALAMAN REGISTER
    // ==========================================
    private JPanel createRegisterPanel() {
        JPanel outerPanel = new JPanel(new GridBagLayout());
        outerPanel.setBackground(COL_BG_DARK);

        RoundedPanel cardBox = new RoundedPanel(30, COL_CARD);
        cardBox.setLayout(new BoxLayout(cardBox, BoxLayout.Y_AXIS));
        cardBox.setBorder(new EmptyBorder(40, 50, 40, 50));

        JLabel title = new JLabel("Buat Akun");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(COL_ACCENT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField txtUser = createStyledTextField();
        JPasswordField txtPass = createStyledPasswordField();
        JButton btnReg = createStyledButton("REGISTER", COL_ACCENT, COL_BG_DARK);
        JButton btnGoToLogin = createLinkButton("Sudah punya akun? Login");

        btnReg.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnGoToLogin.setAlignmentX(Component.LEFT_ALIGNMENT);

        cardBox.add(title);
        cardBox.add(Box.createVerticalStrut(30));
        addFormGroup(cardBox, "Username", txtUser);
        cardBox.add(Box.createVerticalStrut(15));
        addFormGroup(cardBox, "Password", txtPass);
        cardBox.add(Box.createVerticalStrut(30));
        cardBox.add(btnReg);
        cardBox.add(Box.createVerticalStrut(15));
        cardBox.add(btnGoToLogin);

        outerPanel.add(cardBox);

        btnReg.addActionListener(e -> {
            String u = txtUser.getText();
            String p = new String(txtPass.getPassword());
            
            if(!u.isEmpty() && !p.isEmpty()) {
                boolean exists = false;
                for(Account acc : accountManager.getAllAccounts()) {
                    if(acc.getUsername().equals(u)) {
                        exists = true; 
                        break; 
                    }
                }

                if(exists) {
                    JOptionPane.showMessageDialog(this, "Username sudah digunakan!", "Gagal", JOptionPane.WARNING_MESSAGE);
                } else {
                    accountManager.register(u, p);
                    JOptionPane.showMessageDialog(this, "Registrasi Sukses! Silakan Login.");
                    cardLayout.show(mainPanel, LOGIN_PANEL);
                    txtUser.setText(""); txtPass.setText("");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Harap isi semua data!");
            }
        });

        btnGoToLogin.addActionListener(e -> cardLayout.show(mainPanel, LOGIN_PANEL));
        return outerPanel;
    }

    // ==========================================
    // 3. HALAMAN UTAMA (DASHBOARD)
    // ==========================================
    private JPanel createHomePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(COL_BG_DARK);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(COL_CARD);
        header.setBorder(new EmptyBorder(20, 30, 20, 30));
        
        lblUsernameInfo = new JLabel("User: -");
        lblUsernameInfo.setForeground(Color.WHITE);
        lblUsernameInfo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        
        lblCoinInfo = new JLabel("0 Coins", SwingConstants.RIGHT);
        lblCoinInfo.setForeground(COL_ACCENT);
        lblCoinInfo.setFont(new Font("Segoe UI", Font.BOLD, 20));

        header.add(lblUsernameInfo, BorderLayout.WEST);
        header.add(lblCoinInfo, BorderLayout.EAST);

        JPanel menuGrid = new JPanel(new GridBagLayout());
        menuGrid.setBackground(COL_BG_DARK);
        
        JPanel gridBox = new JPanel(new GridLayout(2, 2, 20, 20));
        gridBox.setOpaque(false);

        JButton btnPlay = createStyledButton("START GACHA", COL_ACCENT, COL_BG_DARK);
        btnPlay.setPreferredSize(new Dimension(200, 60));
        
        JButton btnInv = createStyledButton("INVENTORY", COL_CARD, Color.WHITE);
        JButton btnTopUp = createStyledButton("TOP UP COIN", COL_CARD, Color.WHITE);
        JButton btnLogout = createStyledButton("LOGOUT", Color.GRAY, Color.WHITE);

        gridBox.add(btnPlay);
        gridBox.add(btnInv);
        gridBox.add(btnTopUp);
        gridBox.add(btnLogout);

        menuGrid.add(gridBox);

        panel.add(header, BorderLayout.NORTH);
        panel.add(menuGrid, BorderLayout.CENTER);

        btnPlay.addActionListener(e -> cardLayout.show(mainPanel, GACHA_PANEL));
        btnInv.addActionListener(e -> {
            refreshInventoryUI();
            cardLayout.show(mainPanel, INVENTORY_PANEL);
        });
        btnTopUp.addActionListener(e -> {
            String input = JOptionPane.showInputDialog(this, "Masukkan jumlah coin:");
            if (input != null && input.matches("\\d+")) {
                user.addCoins(Integer.parseInt(input)); // [cite: 8]
                updateUserInfo();
                JOptionPane.showMessageDialog(this, "Topup Berhasil!");
            }
        });
        btnLogout.addActionListener(e -> {
            user = null;
            cardLayout.show(mainPanel, LOGIN_PANEL);
        });

        return panel;
    }

    // ==========================================
    // 4. HALAMAN PILIH MESIN
    // ==========================================
    private JPanel createGachaPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(COL_BG_DARK);
        
        JLabel title = new JLabel("SELECT MACHINE", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(COL_ACCENT);
        title.setBorder(new EmptyBorder(30, 0, 30, 0));
        
        JPanel machineContainer = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 30));
        machineContainer.setBackground(COL_BG_DARK);
        
        // Loop mengambil data asli dari MachineManager [cite: 29]
        for (Mesin m : manajerMesin.getMachines()) {
            RoundedPanel card = new RoundedPanel(30, COL_CARD);
            card.setPreferredSize(new Dimension(220, 300));
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setBorder(new EmptyBorder(20, 20, 20, 20));

            // Mengambil namaMesin dari class Mesin [cite: 34]
            JLabel nameLbl = new JLabel(m.getNamaMesin());
            nameLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
            nameLbl.setFont(new Font("Segoe UI", Font.BOLD, 18));
            nameLbl.setForeground(Color.WHITE);

            // Akses field protected hargaMain karena satu package [cite: 32]
            JLabel priceLbl = new JLabel(m.hargaMain + " Coin");
            priceLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
            priceLbl.setForeground(COL_ACCENT);
            priceLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));

            // Akses field protected successRate [cite: 30]
            JLabel rateLbl = new JLabel("Rate: " + (int)(m.successRate * 100) + "%");
            rateLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
            rateLbl.setForeground(Color.LIGHT_GRAY);
            
            JButton btnSpin = createStyledButton("SPIN!", COL_ACCENT, COL_BG_DARK);
            btnSpin.setAlignmentX(Component.CENTER_ALIGNMENT);
            btnSpin.addActionListener(e -> processGacha(m));

            card.add(Box.createVerticalStrut(30));
            card.add(nameLbl);
            card.add(Box.createVerticalStrut(10));
            card.add(priceLbl);
            card.add(rateLbl);
            card.add(Box.createVerticalStrut(40));
            card.add(btnSpin);

            machineContainer.add(card);
        }

        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(COL_BG_DARK);
        
        JButton btnBack = createLinkButton("<< Back to Home");
        JButton btnPrizes = createStyledButton("Lihat Hadiah", new Color(255, 159, 67), COL_BG_DARK);

        btnBack.addActionListener(e -> cardLayout.show(mainPanel, HOME_PANEL));
        btnPrizes.addActionListener(e -> showPrizeList());

        bottomPanel.add(btnBack);
        bottomPanel.add(Box.createHorizontalStrut(20));
        bottomPanel.add(btnPrizes);

        panel.add(title, BorderLayout.NORTH);
        panel.add(machineContainer, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void showPrizeList() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== DAFTAR HADIAH ===\n\n");
        
        // Loop mesin untuk menampilkan hadiahnya
        for (Mesin m : manajerMesin.getMachines()) { // [cite: 29]
            sb.append("📦 ").append(m.getNamaMesin()).append(":\n"); // [cite: 34]
            
            // Akses field protected listDoll [cite: 30]
            for (Doll d : m.listDoll) { 
                sb.append("   - ").append(d.getNamaBoneka()) // [cite: 19]
                  .append(" (").append(d.getRarity()).append(")\n"); // [cite: 20]
            }
            sb.append("\n");
        }

        JTextArea ta = new JTextArea(sb.toString(), 15, 40);
        ta.setEditable(false);
        ta.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JOptionPane.showMessageDialog(this, new JScrollPane(ta), "Daftar Hadiah", JOptionPane.INFORMATION_MESSAGE);
    }

    // ==========================================
    // 5. ANIMASI FULL SCREEN (PENGGANTI POPUP)
    // ==========================================
    private JPanel createGachaAnimationPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(COL_BG_DARK);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        lblAnimText = new JLabel("ROLLING...", SwingConstants.CENTER);
        lblAnimText.setFont(new Font("Segoe UI", Font.BOLD, 48));
        lblAnimText.setForeground(COL_ACCENT);
        lblAnimText.setAlignmentX(Component.CENTER_ALIGNMENT);

        pnlResultContainer = new JPanel();
        pnlResultContainer.setLayout(new BoxLayout(pnlResultContainer, BoxLayout.Y_AXIS));
        pnlResultContainer.setOpaque(false);
        pnlResultContainer.setVisible(false);

        lblAnimResult = new JLabel("", SwingConstants.CENTER);
        lblAnimResult.setAlignmentX(Component.CENTER_ALIGNMENT);

        btnClaim = createStyledButton("CLAIM REWARD", COL_ACCENT, COL_BG_DARK);
        btnClaim.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnClaim.addActionListener(e -> cardLayout.show(mainPanel, GACHA_PANEL));

        pnlResultContainer.add(Box.createVerticalStrut(30));
        pnlResultContainer.add(lblAnimResult);
        pnlResultContainer.add(Box.createVerticalStrut(50));
        pnlResultContainer.add(btnClaim);

        content.add(lblAnimText);
        content.add(pnlResultContainer);

        panel.add(content);
        return panel;
    }

    private void processGacha(Mesin m) {
        // Cek coin user [cite: 7] vs harga mesin [cite: 32]
        if (user.getCoins() < m.hargaMain) {
            JOptionPane.showMessageDialog(this, "Coin tidak cukup!", "Gagal", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Kurangi koin [cite: 8]
        user.addCoins(-m.hargaMain);
        updateUserInfo();

        // Pindah ke halaman animasi
        cardLayout.show(mainPanel, GACHA_ANIM_PANEL);

        // Reset UI Animasi
        lblAnimText.setVisible(true);
        lblAnimText.setText("INITIALIZING...");
        pnlResultContainer.setVisible(false);

        // Timer untuk efek visual
        final int[] steps = {0};
        String[] effects = {"///", "|||", "\\\\\\", "---"};
        java.util.Random rand = new java.util.Random();

        animTimer = new Timer(100, evt -> {
            steps[0]++;
            lblAnimText.setForeground(steps[0] % 2 == 0 ? COL_ACCENT : Color.WHITE);
            lblAnimText.setText(effects[rand.nextInt(effects.length)] + " ROLLING " + effects[rand.nextInt(effects.length)]);

            if (steps[0] > 20) {
                ((Timer)evt.getSource()).stop();
                
                // Panggil method play() dari mesin [cite: 39]
                Doll result = m.play();
                showFinalResult(result);
            }
        });
        animTimer.start();
    }

    private void showFinalResult(Doll d) {
        lblAnimText.setVisible(false);
        pnlResultContainer.setVisible(true);

        if (d != null) {
            // Tambah boneka ke inventory user [cite: 6, 25]
            user.getInventory().addDoll(d);
            
            String html = String.format("<html><center>" +
                    "<span style='color:#58c29e; font-size:20px;'>CONGRATULATIONS!</span><br><br>" +
                    "<span style='color:white; font-size:35px;'>%s</span><br>" +
                    "<span style='color:#aaaaaa; font-size:16px;'>%s</span>" +
                    "</center></html>", 
                    d.getNamaBoneka(), d.getRarity()); // [cite: 19, 20]
            lblAnimResult.setText(html);
        } else {
            String html = "<html><center>" +
                    "<span style='color:#7c3a43; font-size:40px;'>ZONK!</span><br>" +
                    "<span style='color:white; font-size:16px;'>Better luck next time.</span>" +
                    "</center></html>";
            lblAnimResult.setText(html);
        }
        updateUserInfo();
    }

    // ==========================================
    // 6. HALAMAN INVENTORY (DIPERBAIKI)
    // ==========================================
    private JTextArea txtInventoryArea;

    private JPanel createInventoryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(COL_BG_DARK);
        
        JLabel title = new JLabel("MY COLLECTION", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(COL_ACCENT);
        title.setBorder(new EmptyBorder(20, 0, 20, 0));

        txtInventoryArea = new JTextArea();
        txtInventoryArea.setEditable(false);
        txtInventoryArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        
        // Margin ini agar teks tidak nempel banget ke pinggir layar (Internal Padding)
        txtInventoryArea.setMargin(new Insets(20, 30, 20, 30)); 
        
        txtInventoryArea.setBackground(COL_CARD); // Warna Merah
        txtInventoryArea.setForeground(Color.WHITE);

        JScrollPane scroll = new JScrollPane(txtInventoryArea);
        
        // --- PERBAIKAN DI SINI ---
        // 1. Set Border menjadi null agar tidak ada jarak putih/kosong di kiri kanan
        scroll.setBorder(null); 
        
        // 2. Pastikan viewport background sama dengan text area (opsional, untuk safety)
        scroll.getViewport().setBackground(COL_CARD); 
        // -------------------------

        JButton btnBack = createLinkButton("<< Back to Menu");
        btnBack.addActionListener(e -> cardLayout.show(mainPanel, HOME_PANEL));
        
        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(COL_BG_DARK);
        bottomPanel.add(btnBack);

        panel.add(title, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void refreshInventoryUI() {
        if (user == null) return;
        StringBuilder sb = new StringBuilder();
        
        // Ambil data inventory asli [cite: 6, 25]
        List<Doll> myDolls = user.getInventory().getDolls();

        if (myDolls.isEmpty()) {
            sb.append("Inventory Kosong... Main Gacha dulu yuk!");
        } else {
            // Grouping berdasarkan rarity [cite: 20]
            Map<String, List<Doll>> grouped = myDolls.stream()
                .collect(Collectors.groupingBy(Doll::getRarity));
            
            grouped.forEach((rarity, list) -> {
                sb.append("=== ").append(rarity).append(" ===\n");
                for(Doll d : list) sb.append(" - ").append(d.getNamaBoneka()).append("\n"); // [cite: 19]
                sb.append("\n");
            });
            sb.append("Total Boneka: ").append(myDolls.size());
        }
        txtInventoryArea.setText(sb.toString());
    }

    // ==========================================
    // HELPER UI METHODS
    // ==========================================

    private void addFormGroup(JPanel parent, String labelText, JComponent inputField) {
        JLabel l = new JLabel(labelText);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(Color.WHITE);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        inputField.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        parent.add(l);
        parent.add(Box.createVerticalStrut(5));
        parent.add(inputField);
    }

    private JButton createStyledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                super.paintComponent(g2);
                g2.dispose();
            }
        };
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBorder(new EmptyBorder(10, 20, 10, 20));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JButton createLinkButton(String text) {
        JButton btn = new JButton(text);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setForeground(COL_ACCENT);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JTextField createStyledTextField() {
        JTextField tf = new JTextField(20);
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tf.setBackground(Color.WHITE);
        tf.setBorder(new EmptyBorder(5, 5, 5, 5));
        return tf;
    }

    private JPasswordField createStyledPasswordField() {
        JPasswordField pf = new JPasswordField(20);
        pf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        pf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        pf.setBackground(Color.WHITE);
        pf.setBorder(new EmptyBorder(5, 5, 5, 5));
        return pf;
    }

    private void updateUserInfo() {
        if (user != null) {
            lblUsernameInfo.setText("User: " + user.getUsername()); // [cite: 5]
            lblCoinInfo.setText("Coins: " + user.getCoins()); // [cite: 7]
        }
    }

    // Custom Rounded Panel
    class RoundedPanel extends JPanel {
        private int radius;
        private Color bgColor;

        public RoundedPanel(int radius, Color bgColor) {
            this.radius = radius;
            this.bgColor = bgColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bgColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
        }
    }
}