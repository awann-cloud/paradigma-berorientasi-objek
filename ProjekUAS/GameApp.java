package ProjekUAS;

import javax.swing.*;
import java.util.stream.Collectors;

public class GameApp {
    private Account user;
    private MachineManager manajerMesin;
    private AccountManager accountManager = new AccountManager();

    public GameApp() {
        manajerMesin = new MachineManager();
    }

    public void start() {
        autentikasiMenu();
    }
    
    public void register() {
        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        
        Object[] message = {
            "Username:", usernameField,
            "Password:", passwordField
        };
        
        int option = JOptionPane.showConfirmDialog(null, message, "Registrasi", 
            JOptionPane.OK_CANCEL_OPTION);
        
        if (option == JOptionPane.OK_OPTION) {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());
            
            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Username dan password tidak boleh kosong!");
                return;
            }
            
            accountManager.register(username, password);
            JOptionPane.showMessageDialog(null, "Registrasi berhasil! Silakan login.");
        }
    }

    public void login() {
        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        
        Object[] message = {
            "Username:", usernameField,
            "Password:", passwordField
        };
        
        int option = JOptionPane.showConfirmDialog(null, message, "Login", 
            JOptionPane.OK_CANCEL_OPTION);
        
        if (option == JOptionPane.OK_OPTION) {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());
            
            user = accountManager.login(username, password);
            
            if (user != null) {
                JOptionPane.showMessageDialog(null, 
                    "Login berhasil!\nSelamat datang, " + user.getUsername() + "!");
                mainMenu();
            } else {
                JOptionPane.showMessageDialog(null, 
                    "Username atau password salah!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void autentikasiMenu() {
        while (true) {
            String[] options = {"Login", "Registrasi", "Keluar"};
            
            int choice = JOptionPane.showOptionDialog(null, 
                "Selamat Datang di Gacha Doll Simulator!", 
                "Menu Autentikasi",
                JOptionPane.DEFAULT_OPTION, 
                JOptionPane.INFORMATION_MESSAGE, 
                null, 
                options, 
                options[0]);
            
            switch (choice) {
                case 0 -> login();
                case 1 -> register();
                case 2, JOptionPane.CLOSED_OPTION -> {
                    JOptionPane.showMessageDialog(null, "Terima kasih sudah bermain!");
                    System.exit(0);
                }
            }
        }
    }

    public void prizeMenu() {
        StringBuilder prizes = new StringBuilder();
        prizes.append("=== DAFTAR HADIAH SETIAP MESIN ===\n\n");
        
        int index = 1;
        for (Mesin m : manajerMesin.getMachines()) {
            prizes.append(index).append(". ").append(m.getNamaMesin()).append("\n");
            
            for (int i = 0; i < m.listDoll.size(); i++) {
                Doll d = m.listDoll.get(i);
                prizes.append("   - ").append(d.getNamaBoneka())
                      .append(" (").append(d.getRarity()).append(")\n");
            }
            prizes.append("\n");
            index++;
        }
        
        JOptionPane.showMessageDialog(null, prizes.toString(), 
            "Daftar Hadiah", JOptionPane.INFORMATION_MESSAGE);
    }

    private void mainMenu() {
        while (true) {
            String info = String.format("User: %s | Coins: %d", 
                user.getUsername(), user.getCoins());
            
            String[] options = {
                "Lihat Inventory", 
                "Tambah Coin", 
                "Mulai Permainan",
                "Logout"
            };
            
            int choice = JOptionPane.showOptionDialog(null, 
                info, 
                "Menu Utama",
                JOptionPane.DEFAULT_OPTION, 
                JOptionPane.INFORMATION_MESSAGE, 
                null, 
                options, 
                options[0]);
            
            switch (choice) {
                case 0 -> showInventory();
                case 1 -> tambahCoin();
                case 2 -> permainan();
                case 3, JOptionPane.CLOSED_OPTION -> {
                    int confirm = JOptionPane.showConfirmDialog(null, 
                        "Yakin ingin logout?", "Konfirmasi", 
                        JOptionPane.YES_NO_OPTION);
                    if (confirm == JOptionPane.YES_OPTION) {
                        user = null;
                        return;
                    }
                }
            }
        }
    }

    private void showInventory() {
        StringBuilder inv = new StringBuilder();
        inv.append("=== INVENTORY ===\n\n");
        
        if (user.getInventory().getDolls().isEmpty()) {
            inv.append("Inventory kosong!\n");
            inv.append("Ayo gacha untuk mendapatkan boneka!");
        } else {
            var grouped = user.getInventory().getDolls().stream()
                .collect(Collectors.groupingBy(Doll::getRarity));
            
            for (var entry : grouped.entrySet()) {
                inv.append("\n").append(entry.getKey()).append(":\n");
                for (Doll d : entry.getValue()) {
                    inv.append("  - ").append(d.getNamaBoneka()).append("\n");
                }
            }
            
            inv.append("\nTotal: ").append(user.getInventory().getDolls().size())
               .append(" boneka");
        }
        
        JOptionPane.showMessageDialog(null, inv.toString(), 
            "Inventory", JOptionPane.INFORMATION_MESSAGE);
    }

    private void tambahCoin() {
        String input = JOptionPane.showInputDialog(null, 
            "Masukkan nominal coin yang ingin ditambahkan:", 
            "Top-Up Coin", 
            JOptionPane.QUESTION_MESSAGE);
        
        if (input != null && !input.isEmpty()) {
            try {
                int nominal = Integer.parseInt(input);
                if (nominal <= 0) {
                    JOptionPane.showMessageDialog(null, 
                        "Nominal harus lebih dari 0!", "Error", 
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                user.addCoins(nominal);
                JOptionPane.showMessageDialog(null, 
                    String.format("Berhasil menambah %d coin!\nTotal coin: %d", 
                        nominal, user.getCoins()));
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, 
                    "Input tidak valid! Masukkan angka.", "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void permainan() {
        StringBuilder machineInfo = new StringBuilder();
        machineInfo.append("Pilih mesin gacha:\n\n");
        
        String[] machineNames = new String[manajerMesin.getMachines().size() + 1];
        int i = 0;
        for (Mesin m : manajerMesin.getMachines()) {
            machineNames[i] = String.format("%s (Harga: %d | Rate: %.0f%%)", 
                m.namaMesin, m.hargaMain, m.successRate * 100);
            i++;
        }
        machineNames[i] = "Lihat Daftar Hadiah";
        
        int choice = JOptionPane.showOptionDialog(null, 
            String.format("Saldo Coin: %d\n\nPilih mesin:", user.getCoins()), 
            "Permainan Gacha",
            JOptionPane.DEFAULT_OPTION, 
            JOptionPane.QUESTION_MESSAGE, 
            null, 
            machineNames, 
            machineNames[0]);
        
        if (choice == JOptionPane.CLOSED_OPTION || choice == -1) {
            return;
        }
        
        if (choice == manajerMesin.getMachines().size()) {
            prizeMenu();
            permainan();
            return;
        }
        
        Mesin selected = manajerMesin.getMachines().get(choice);
        
        if (user.getCoins() < selected.hargaMain) {
            int topup = JOptionPane.showConfirmDialog(null, 
                String.format("Coin tidak cukup!\nKoin Anda: %d\nHarga: %d\n\nTop-up sekarang?", 
                    user.getCoins(), selected.hargaMain),
                "Coin Tidak Cukup", 
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
            
            if (topup == JOptionPane.YES_OPTION) {
                tambahCoin();
            }
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(null, 
            String.format("Bermain di %s?\nHarga: %d coin\nChance: %.0f%%\n\nSaldo setelah: %d coin", 
                selected.namaMesin, selected.hargaMain, selected.successRate * 100,
                user.getCoins() - selected.hargaMain),
            "Konfirmasi", 
            JOptionPane.YES_NO_OPTION);
        
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        
        user.addCoins(-selected.hargaMain);
        
        showGachaAnimation(selected);
    }
    
    private void showGachaAnimation(Mesin mesin) {
        JDialog loadingDialog = new JDialog();
        loadingDialog.setTitle("Gacha berlangsung...");
        loadingDialog.setModal(false);
        loadingDialog.setSize(300, 100);
        loadingDialog.setLocationRelativeTo(null);
        
        JLabel loadingLabel = new JLabel("Memutar gacha...", SwingConstants.CENTER);
        loadingLabel.setFont(loadingLabel.getFont().deriveFont(16f));
        loadingDialog.add(loadingLabel);
        
        loadingDialog.setVisible(true);
        
        new Thread(() -> {
            try {
                Thread.sleep(1500);
                
                Doll hasil = mesin.play();
                
                SwingUtilities.invokeLater(() -> {
                    loadingDialog.dispose();
                    
                    if (hasil != null) {
                        user.getInventory().addDoll(hasil);
                        
                        String message = String.format(
                            "SELAMAT!\n\n" +
                            "Kamu mendapatkan:\n" +
                            "%s\n" +
                            "Rarity: %s\n\n" +
                            "Saldo coin: %d",
                            hasil.getNamaBoneka(), 
                            hasil.getRarity(),
                            user.getCoins()
                        );
                        
                        JOptionPane.showMessageDialog(null, message, 
                            "Gacha Berhasil!", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        String message = String.format(
                            "Yahh...\n\n" +
                            "Gacha gagal!\n" +
                            "Coba lagi ya~\n\n" +
                            "Saldo coin: %d",
                            user.getCoins()
                        );
                        
                        JOptionPane.showMessageDialog(null, message, 
                            "Gacha Gagal", JOptionPane.WARNING_MESSAGE);
                    }
                });
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }
}
