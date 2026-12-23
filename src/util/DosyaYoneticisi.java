package util;

import exception.KampusException;
import exception.KayitBulunamadiException;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

/**
 * Metin dosyası okuma/yazma işlemlerini yapar (rapor.txt, giris_kayitlari.txt).
 * Tüm dosyalar UTF-8 ile yazılır, böylece Türkçe karakterler bozulmaz.
 * IOException'lar sistemin kendi KampusException türüne çevrilir.
 */
public class DosyaYoneticisi {

    /** Dosyayı sıfırdan yazar (varsa üzerine yazar). */
    public void yaz(String dosyaAdi, List<String> satirlar) throws KampusException {
        Path yol = Paths.get(dosyaAdi);
        try (BufferedWriter yazici = Files.newBufferedWriter(yol, StandardCharsets.UTF_8)) {
            for (String satir : satirlar) {
                yazici.write(satir);
                yazici.newLine();
            }
        } catch (IOException e) {
            throw new KampusException("Dosyaya yazılamadı (" + dosyaAdi + "): " + e.getMessage());
        }
    }

    /** Dosyanın sonuna tek satır ekler; dosya yoksa oluşturur. */
    public void satirEkle(String dosyaAdi, String satir) throws KampusException {
        Path yol = Paths.get(dosyaAdi);
        try (BufferedWriter yazici = Files.newBufferedWriter(yol, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            yazici.write(satir);
            yazici.newLine();
        } catch (IOException e) {
            throw new KampusException("Dosyaya satır eklenemedi (" + dosyaAdi + "): " + e.getMessage());
        }
    }

    /** Dosyadaki tüm satırları okur. */
    public List<String> oku(String dosyaAdi) throws KampusException {
        if (!dosyaVarMi(dosyaAdi)) {
            throw new KayitBulunamadiException("Dosya bulunamadı: " + dosyaAdi);
        }
        List<String> satirlar = new ArrayList<>();
        try (BufferedReader okuyucu = Files.newBufferedReader(Paths.get(dosyaAdi), StandardCharsets.UTF_8)) {
            String satir;
            while ((satir = okuyucu.readLine()) != null) {
                satirlar.add(satir);
            }
        } catch (IOException e) {
            throw new KampusException("Dosya okunamadı (" + dosyaAdi + "): " + e.getMessage());
        }
        return satirlar;
    }

    public boolean dosyaVarMi(String dosyaAdi) {
        return Files.exists(Paths.get(dosyaAdi));
    }

    /** Dosyanın bilgisayardaki tam yolunu döndürür (kullanıcıya göstermek için). */
    public String tamYol(String dosyaAdi) {
        return Paths.get(dosyaAdi).toAbsolutePath().toString();
    }
}
