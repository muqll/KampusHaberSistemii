package service;

import exception.KampusException;
import exception.YetkisizIslemException;
import model.user.Kullanici;
import repository.KullaniciRepository;
import util.DosyaYoneticisi;
import util.GirdiKontrol;
import util.TarihYardimcisi;

/**
 * Kullanıcı girişi ve çıkışını yönetir; o an sisteme giriş yapmış kullanıcıyı tutar.
 * Her başarılı giriş giris_kayitlari.txt dosyasına yazılır.
 */
public class GirisServisi {

    public static final String GIRIS_KAYIT_DOSYASI = "giris_kayitlari.txt";

    private final KullaniciRepository kullaniciRepository;
    private final DosyaYoneticisi dosyaYoneticisi;
    private Kullanici aktifKullanici;

    public GirisServisi(KullaniciRepository kullaniciRepository, DosyaYoneticisi dosyaYoneticisi) {
        this.kullaniciRepository = kullaniciRepository;
        this.dosyaYoneticisi = dosyaYoneticisi;
    }

    /**
     * Kullanıcı adı ve şifre ile giriş yapar.
     *
     * @throws exception.BosAlanException          alanlardan biri boşsa
     * @throws exception.KayitBulunamadiException  kullanıcı adı yoksa
     * @throws YetkisizIslemException              şifre yanlışsa
     */
    public Kullanici girisYap(String kullaniciAdi, String sifre) throws KampusException {
        GirdiKontrol.bosKontrol(kullaniciAdi, "Kullanıcı adı");
        GirdiKontrol.bosKontrol(sifre, "Şifre");

        Kullanici kullanici = kullaniciRepository.bulKullaniciAdiIle(kullaniciAdi.trim());
        if (!kullanici.sifreDogruMu(sifre)) {
            throw new YetkisizIslemException("Şifre hatalı.");
        }

        aktifKullanici = kullanici;
        girisiKaydet(kullanici);
        return kullanici;
    }

    public void cikisYap() {
        aktifKullanici = null;
    }

    public boolean girisYapildiMi() {
        return aktifKullanici != null;
    }

    public Kullanici getAktifKullanici() {
        return aktifKullanici;
    }

    /** Giriş kaydının dosyaya yazılamaması girişi engellememeli; sadece uyarı verilir. */
    private void girisiKaydet(Kullanici kullanici) {
        String satir = TarihYardimcisi.simdiMetin() + " | " + kullanici.getKullaniciAdi()
                + " (" + kullanici.getRol() + ") giriş yaptı.";
        try {
            dosyaYoneticisi.satirEkle(GIRIS_KAYIT_DOSYASI, satir);
        } catch (KampusException e) {
            System.out.println("[UYARI] Giriş kaydı yazılamadı: " + e.getMessage());
        }
    }
}
