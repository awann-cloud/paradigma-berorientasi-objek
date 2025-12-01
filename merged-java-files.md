# Merged Java Files

**Total Files:** 14  
**Generated:** 2025-12-01T09:17:06.498872800  
**Source Directory:** .

## Table of Contents

1. [JavaFileMerger.java](#file-1)
2. [ProjekUAS/Account.java](#file-2)
3. [ProjekUAS/AccountManager.java](#file-3)
4. [ProjekUAS/AccountService.java](#file-4)
5. [ProjekUAS/CommonDoll.java](#file-5)
6. [ProjekUAS/Doll.java](#file-6)
7. [ProjekUAS/EpicDoll.java](#file-7)
8. [ProjekUAS/GameApp.java](#file-8)
9. [ProjekUAS/Inventory.java](#file-9)
10. [ProjekUAS/MachineManager.java](#file-10)
11. [ProjekUAS/Main.java](#file-11)
12. [ProjekUAS/Mesin.java](#file-12)
13. [ProjekUAS/Mesin1.java](#file-13)
14. [ProjekUAS/Mesin2.java](#file-14)


================================================================================


## File 1
### JavaFileMerger.java

```java
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

public class JavaFileMerger {
    
    private static final String SEPARATOR = "\n" + "=".repeat(80) + "\n";
    private static final String DEFAULT_OUTPUT = "merged-java-files.md";
    private static final String BACKTICK = new String(new char[]{96, 96, 96});
    
    public static void main(String[] args) {
        try {
            String sourceDir = args.length > 0 ? args[0] : ".";
            String outputFile = args.length > 1 ? args[1] : DEFAULT_OUTPUT;
            boolean includeMetadata = args.length > 2 && args[2].equals("--metadata");
            
            JavaFileMerger merger = new JavaFileMerger();
            List<Path> javaFiles = merger.collectJavaFiles(sourceDir);
            
            if (javaFiles.isEmpty()) {
                System.out.println("No Java files found in: " + sourceDir);
                return;
            }
            
            javaFiles.sort(Comparator.comparing(Path::toString));
            
            System.out.println("Merging " + javaFiles.size() + " Java files...");
            merger.mergeToMarkdown(javaFiles, outputFile, sourceDir, includeMetadata);
            
            File output = new File(outputFile);
            System.out.println("Successfully merged to: " + outputFile);
            System.out.printf("Output size: %.2f KB%n", output.length() / 1024.0);
            
        } catch (IOException e) {
            System.err.println("Merge failed: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
    
    public List<Path> collectJavaFiles(String directory) throws IOException {
        Path startPath = Paths.get(directory).toAbsolutePath();
        
        if (!Files.exists(startPath)) {
            throw new IOException("Directory not found: " + directory);
        }
        
        return Files.walk(startPath)
                .filter(Files::isRegularFile)
                .filter(p -> p.toString().endsWith(".java"))
                .filter(p -> !p.toString().contains("target/"))
                .filter(p -> !p.toString().contains("build/"))
                .collect(Collectors.toList());
    }
    
    public void mergeToMarkdown(List<Path> files, String outputPath, 
                                String baseDir, boolean includeMetadata) throws IOException {
        
        Path basePath = Paths.get(baseDir).toAbsolutePath();
        
        try (BufferedWriter writer = Files.newBufferedWriter(
                Paths.get(outputPath), 
                StandardOpenOption.CREATE, 
                StandardOpenOption.TRUNCATE_EXISTING)) {
            
            writer.write("# Merged Java Files\n\n");
            writer.write(String.format("**Total Files:** %d  \n", files.size()));
            writer.write(String.format("**Generated:** %s  \n", 
                java.time.LocalDateTime.now().toString()));
            writer.write(String.format("**Source Directory:** %s\n\n", baseDir));
            
            writer.write("## Table of Contents\n\n");
            for (int i = 0; i < files.size(); i++) {
                String relativePath = basePath.relativize(files.get(i)).toString()
                    .replace("\\", "/");
                writer.write(String.format("%d. [%s](#file-%d)\n", i + 1, relativePath, i + 1));
            }
            writer.write("\n" + SEPARATOR + "\n");
            
            for (int i = 0; i < files.size(); i++) {
                Path file = files.get(i);
                String relativePath = basePath.relativize(file).toString()
                    .replace("\\", "/");
                
                writer.write(String.format("\n## File %d\n", i + 1));
                writer.write(String.format("### %s\n\n", relativePath));
                
                if (includeMetadata) {
                    long fileSize = Files.size(file);
                    long lineCount = Files.lines(file).count();
                    writer.write(String.format("**Size:** %.2f KB | **Lines:** %d\n\n", 
                        fileSize / 1024.0, lineCount));
                }
                
                writer.write(BACKTICK + "java\n");
                
                List<String> lines = Files.readAllLines(file);
                for (String line : lines) {
                    writer.write(line);
                    writer.write("\n");
                }
                
                writer.write(BACKTICK + "\n");
                writer.write(SEPARATOR);
                
                System.out.println("Merged: " + relativePath);
            }
            
            writer.write("\n---\n");
            writer.write("*End of merged files*\n");
        }
    }
}
```

================================================================================

## File 2
### ProjekUAS/Account.java

```java
package ProjekUAS;

    public class Account {
    protected String username;
    protected String password;
    private int coins;
    private Inventory inventory;

    public Account(String username, String password) {
        this.username = username;
        this.password = password;
        this.coins = 0;
        this.inventory = new Inventory();
    }

    public boolean login(String username, String password) {
        return this.username.equals(username) && this.password.equals(password);
    }

    public String getUsername() {
        return this.username;
    }

    public Inventory getInventory() {
        return inventory;
    }

    public int getCoins() {
        return coins;
    }

    public void addCoins(int jumlah) {
        this.coins += jumlah;
    }
}


```

================================================================================

## File 3
### ProjekUAS/AccountManager.java

```java
package ProjekUAS;

import java.util.ArrayList;
import java.util.List;

public class AccountManager implements AccountService {
    private List<Account> accounts;

    public AccountManager() {
        accounts = new ArrayList<>();
    }

    @Override
    public void register(String username, String password) {
        for (Account acc : accounts) {
            if (acc.getUsername().equals(username)) {
                System.out.println("Username sudah digunakan!");
                return;
            }
        }

        Account newAcc = new Account(username, password);
        accounts.add(newAcc);

        System.out.println("Registrasi berhasil! Silakan login.");
    }

    public Account login(String username, String password) {
        for (Account acc : accounts) {
            if (acc.login(username, password)) {
                return acc;
            }
        }
        return null;
    }

    public List<Account> getAllAccounts() {
        return accounts;
    }

    
}
```

================================================================================

## File 4
### ProjekUAS/AccountService.java

```java
package ProjekUAS;

public interface AccountService {
    void register(String username, String password);
    Account login(String username, String password);
}
```

================================================================================

## File 5
### ProjekUAS/CommonDoll.java

```java
package ProjekUAS;

public class CommonDoll extends Doll {
    public CommonDoll(String namaBoneka, String rarity) {
        super(namaBoneka, rarity);
    }

    
}
```

================================================================================

## File 6
### ProjekUAS/Doll.java

```java
package ProjekUAS;

public abstract class Doll {
    private String namaBoneka;
    private String rarity;

    public Doll(String namaBoneka, String rarity) {
        this.namaBoneka = namaBoneka;
        this.rarity = rarity;
    }

    public String getNamaBoneka() {
        return namaBoneka;
    }

    public String getRarity() {
        return rarity;
    }
}
```

================================================================================

## File 7
### ProjekUAS/EpicDoll.java

```java
package ProjekUAS;

public class EpicDoll extends Doll {
    public EpicDoll(String namaBoneka, String rarity) {
        super(namaBoneka, rarity);
    }
}
```

================================================================================

## File 8
### ProjekUAS/GameApp.java

```java
package ProjekUAS;

import java.util.Scanner;

public class GameApp {
    private Scanner scanner;
    private Account user;
    private MachineManager manajerMesin;
    private AccountManager accountManager = new AccountManager();

    public GameApp() {
        scanner = new Scanner(System.in);
        manajerMesin = new MachineManager();
    }

    public void start() {
        autentikasiMenu();
    }
    
    public void register() {
        if (scanner.hasNextLine()) scanner.nextLine();

        System.out.println("\n=== REGISTRASI ===");
        System.out.print("Username: ");
        String username = scanner.nextLine();
        System.out.print("Password: ");
        String pw = scanner.nextLine();

        accountManager.register(username, pw);
    }

    public void login() {
        if (scanner.hasNextLine()) scanner.nextLine();

        System.out.println("\n=== LOGIN ===");
        System.out.print("Username: ");
        String username = scanner.nextLine();
        System.out.print("Password: ");
        String pw = scanner.nextLine();

        user = accountManager.login(username, pw);

        if (user != null) {
            System.out.println("Login berhasil!");
            mainMenu();
        } else {
            System.out.println("Username atau password salah.");
        }
    }

    private void autentikasiMenu() {

        while (true) {
            System.out.print(
                "\n=== MENU AUTENTIKASI ===\n" +
                "1. Login\n" +
                "2. Registrasi\n" +
                "0. Keluar\n" +
                "Pilih: "
            );

            int pilihan = scanner.nextInt();

            switch (pilihan) {
                case 1 -> login();
                case 2 -> register();
                case 0 -> {
                    System.out.println("Terima Kasih!");
                    return;
                }
                default -> System.out.println("Menu tidak valid!.");
            }
        }
    }

    public void prizeMenu() {
        System.out.println("\n=== DAFTAR HADIAH SETIAP MESIN ===");

        int index = 1;
        for (Mesin m : manajerMesin.getMachines()) {
            System.out.println("\n" + index + ". " + m.getNamaMesin());
            m.lihatDaftarHadiah();
            index++;
        }

        System.out.println("\nTekan ENTER untuk kembali...");   
        scanner.nextLine();
    }

    private void mainMenu() {
        while (true) {
            
            System.out.print (
                "\n=== MENU UTAMA ===\n" +
                "1. Lihat Inventory\n" +
                "2. Tambah Coin\n" +
                "3. Cek Saldo Koin\n" +
                "4. Mulai Permainan\n" +
                "5. Logout\n" +
                "0. Keluar\n" +
                "Pilih: "
            );

            int pilih = scanner.nextInt();
            scanner.nextLine();

            switch (pilih) {
                case 1 -> showInventory();
                case 2 -> tambahCoin();
                case 3 -> cekSaldo();
                case 4 -> permainan();
                case 5 -> {
                    autentikasiMenu();
                    return;
                }
                case 0 -> {
                    System.out.println("\nByee, Terima kasih sudah bermain !");
                    return;
                }
                default -> System.out.println("Pilihan tidak valid!");
            }
        }
    }

    private void showInventory() {
        System.out.println("\n=== INVENTORY ===");
        if (user.getInventory().getDolls().isEmpty()) {
            System.out.println("Inventory kosong!");
        } else {
            for (Doll d : user.getInventory().getDolls()) {
                System.out.println("- " + d.getNamaBoneka() + " (" + d.getRarity() + ")");
            }
        }
    }

    private void tambahCoin() {
        System.out.print (
        "\n=== TOP-UP ISI SALDO KOIN ===\n" +
        "Masukkan nominal koin: "
        );

        int nominal = scanner.nextInt();

        user.addCoins(nominal);
        System.out.println("Coin ditambah! Total coin: " + user.getCoins());
    }

    private void permainan() {
        System.out.println("\nAnda telah masuk di sesi permainan !" + "\nSilahkan pilih mesin:" );
        int i = 1;
        for (Mesin m : manajerMesin.getMachines()) {
            System.out.println(i + ". " + m.namaMesin + " (Chance: " + (m.successRate*100) + "%)");
            i++;
        }
        
        int lihatHadiah = i;
        System.out.println(lihatHadiah + ". Lihat Daftar Hadiah");

        System.out.print("Pilihan: ");
        int pilihan = scanner.nextInt();
        scanner.nextLine();

        if (pilihan == lihatHadiah) {
            prizeMenu();
            return;
        }

        Mesin selected = manajerMesin.getMachines().get(pilihan - 1);

        System.out.println("\nMasukkan koin untuk bermain (harga: " + selected.hargaMain + "): ");
        if (user.getCoins() < selected.hargaMain) {
            System.out.println("Koin tidak cukup!");
            return;
        } 
        
        user.addCoins(-selected.hargaMain);

        Doll hasil = selected.play();
        if (hasil != null) {
            System.out.println("Selamat! Kamu mendapat: " + hasil.getNamaBoneka());
            user.getInventory().addDoll(hasil);
        } else {
            System.out.println("Gagal! Coba lagi ya");
        }

    }

    private void cekSaldo() {
        System.out.print("\n=== SALDO KOIN ===\n" +
            "Koin: " + user.getCoins() +
            "\nApakah anda ingin isi saldo koin? (Ya / Tidak)\n" +
            "Pilih: "
        );

        String pilihan = scanner.nextLine();

        if (pilihan.equalsIgnoreCase("Ya")) {
            tambahCoin();
        } else if (pilihan.equalsIgnoreCase("Tidak")) {
            mainMenu();
        }
        
    }

}
```

================================================================================

## File 9
### ProjekUAS/Inventory.java

```java
package ProjekUAS;

import java.util.ArrayList;
import java.util.List;

public class Inventory {
    private List<Doll> dolls;

    public Inventory() {
        dolls = new ArrayList<>();
    }

    public void addDoll(Doll doll) {
        dolls.add(doll);
    }

    public List<Doll> getDolls() {
        return dolls;
    }
}
```

================================================================================

## File 10
### ProjekUAS/MachineManager.java

```java
package ProjekUAS;

import java.util.ArrayList;
import java.util.List;

public class MachineManager {
    private List<Mesin> machines;

    public MachineManager() {
        machines = new ArrayList<>();
        machines.add(new Mesin1("Mesin Mudah", 20, 0.8));
        machines.add(new Mesin2("Mesin Susah", 40, 0.2));
    }

    public List<Mesin> getMachines() {
        return machines;
    }
}

```

================================================================================

## File 11
### ProjekUAS/Main.java

```java
package ProjekUAS;

public class Main {
    public static void main(String[] args) {
        GameApp app = new GameApp();
        app.start();
    }
}
```

================================================================================

## File 12
### ProjekUAS/Mesin.java

```java
package ProjekUAS;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public abstract class Mesin {
    protected String namaMesin;
    protected int hargaMain;
    protected double successRate;
    protected List<Doll> listDoll;
    protected Random rand = new Random();

    public Mesin(String namaMesin, int hargaMain, double successRate) {
        this.namaMesin = namaMesin;
        this.hargaMain = hargaMain;
        this.successRate = successRate;
        listDoll = new ArrayList<>();
    }

    public String getNamaMesin() {
        return this.namaMesin;
    }
    
    public void addDoll(Doll d) {
        listDoll.add(d);
    }

    public void lihatDaftarHadiah() {
        System.out.println("=== DAFTAR HADIAH DI " + this.namaMesin + " ===");
        for (int i = 0; i < listDoll.size(); i++) {
            Doll d = listDoll.get(i);
            System.out.println((i + 1) + ". " + d.getNamaBoneka() + " (" + d.getRarity() + ")");
        }
    }

    public abstract Doll play();
}
```

================================================================================

## File 13
### ProjekUAS/Mesin1.java

```java
package ProjekUAS;

public class Mesin1 extends Mesin {
    public Mesin1(String namaMesin, int hargaMain, double successRate) {
        super("Mesin Common", 20, 0.8);

        addDoll(new CommonDoll("Sumi Nakahara", "Common"));
        addDoll(new CommonDoll("Kiyo Terauchi", "Common"));
        addDoll(new CommonDoll("Goto (Kakushi Goto)", "Common"));
        addDoll(new CommonDoll("Tongue Demon", "Common"));
        addDoll(new CommonDoll("Spider Demon Mother", "Common"));
    }

    public Doll play() {
        double chance = rand.nextDouble();

        if (chance > successRate) {
            return null;
        }

        return listDoll.get(rand.nextInt(listDoll.size()));
    }
}
```

================================================================================

## File 14
### ProjekUAS/Mesin2.java

```java
package ProjekUAS;

public class Mesin2 extends Mesin {
    public Mesin2(String namaMesin, int hargaMain, double successRate) {
        super("Mesin Epic", 40, 0.4);

        addDoll(new CommonDoll("Shinobu Kocho (Hashira Serangga)", "Epic"));
        addDoll(new CommonDoll("Mitsuri Kanroji (Hashira Cinta)", "Epic"));
        addDoll(new CommonDoll("Obanai Iguro (Hashira Ular)", "Epic"));
        addDoll(new CommonDoll("Gyutaro (Upper Rank Six)", "Epic"));
        addDoll(new CommonDoll("Gyokko (Upper Rank Five)", "Epic"));
    }

    public Doll play() {
        double chance = rand.nextDouble();

        if (chance > successRate) {
            return null;
        }

        return listDoll.get(rand.nextInt(listDoll.size()));
    }
}
```

================================================================================

---
*End of merged files*
