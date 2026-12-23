package util;

import exception.BosAlanException;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Konsoldan alınan tüm girdileri kontrol eder.
 * Kullanıcı hatalı değer girdiğinde program çökmez; hata mesajı gösterilip
 * değer yeniden istenir.
 */
public class GirdiKontrol {

    private final Scanner scanner;

    public GirdiKontrol(Scanner scanner) {
        this.scanner = scanner;
    }

    /**
     * Bir değerin boş olup olmadığını kontrol eder. Servisler de bu metodu kullanır.
     *
     * @throws BosAlanException değer null veya yalnızca boşluksa
     */
    public static void bosKontrol(String deger, String alanAdi) throws BosAlanException {
        if (deger == null || deger.trim().isEmpty()) {
            throw new BosAlanException(alanAdi + " boş bırakılamaz.");
        }
    }

    /** Boş olmayan bir metin okuyana kadar tekrar sorar. */
    public String metinOku(String mesaj) {
        while (true) {
            System.out.print(mesaj);
            String girdi = scanner.nextLine();
            try {
                bosKontrol(girdi, "Bu alan");
                return girdi.trim();
            } catch (BosAlanException e) {
                System.out.println("[HATA] " + e.getMessage());
            }
        }
    }

    /** Overloading: boş bırakılırsa varsayılan değeri döndürür. */
    public String metinOku(String mesaj, String varsayilan) {
        System.out.print(mesaj + " [" + varsayilan + "]: ");
        String girdi = scanner.nextLine().trim();
        return girdi.isEmpty() ? varsayilan : girdi;
    }

    /** Geçerli bir tam sayı girilene kadar tekrar sorar. */
    public int sayiOku(String mesaj) {
        while (true) {
            System.out.print(mesaj);
            String girdi = scanner.nextLine().trim();
            try {
                return Integer.parseInt(girdi);
            } catch (NumberFormatException e) {
                System.out.println("[HATA] Lütfen geçerli bir sayı girin.");
            }
        }
    }

    /** Overloading: sayının belirli bir aralıkta olmasını da kontrol eder. */
    public int sayiOku(String mesaj, int min, int max) {
        while (true) {
            int sayi = sayiOku(mesaj);
            if (sayi >= min && sayi <= max) {
                return sayi;
            }
            System.out.println("[HATA] Lütfen " + min + " ile " + max + " arasında bir sayı girin.");
        }
    }

    /** "gg.aa.yyyy" biçiminde geçerli bir tarih girilene kadar tekrar sorar. */
    public LocalDate tarihOku(String mesaj) {
        while (true) {
            String girdi = metinOku(mesaj);
            try {
                return TarihYardimcisi.tarihCozumle(girdi);
            } catch (DateTimeParseException e) {
                System.out.println("[HATA] Tarih gg.aa.yyyy biçiminde olmalı (örn. 25.12.2026).");
            }
        }
    }

    /** E/H sorusu sorar; "E" için true döner. */
    public boolean evetHayirOku(String mesaj) {
        while (true) {
            String girdi = metinOku(mesaj + " (E/H): ").toUpperCase();
            if (girdi.equals("E")) {
                return true;
            }
            if (girdi.equals("H")) {
                return false;
            }
            System.out.println("[HATA] Lütfen E veya H girin.");
        }
    }
}
