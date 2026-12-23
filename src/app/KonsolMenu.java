package app;

import exception.KampusException;
import exception.YetkisizIslemException;
import model.content.Fakulte;
import model.content.Icerik;
import model.content.Kategori;
import model.interaction.Yorum;
import model.user.Kullanici;
import service.GirisServisi;
import service.IcerikServisi;
import service.OnayServisi;
import service.RaporServisi;
import util.GirdiKontrol;
import util.TarihYardimcisi;

import java.time.LocalDate;
import java.util.List;

/**
 * Konsol (komut satırı) menüsü. Kullanıcının seçimlerini alır ve ilgili servise iletir.
 * Servislerden gelen tüm KampusException hataları burada yakalanır; program çökmez.
 */
public class KonsolMenu {

    private final GirdiKontrol girdi;
    private final GirisServisi girisServisi;
    private final IcerikServisi icerikServisi;
    private final OnayServisi onayServisi;
    private final RaporServisi raporServisi;

    public KonsolMenu(GirdiKontrol girdi, GirisServisi girisServisi, IcerikServisi icerikServisi,
                      OnayServisi onayServisi, RaporServisi raporServisi) {
        this.girdi = girdi;
        this.girisServisi = girisServisi;
        this.icerikServisi = icerikServisi;
        this.onayServisi = onayServisi;
        this.raporServisi = raporServisi;
    }

    public void baslat() {
        System.out.println("==================================================");
        System.out.println("   TOPKAPI ÜNİVERSİTESİ KAMPÜS HABER VE DUYURU SİSTEMİ");
        System.out.println("==================================================");

        boolean devam = true;
        while (devam) {
            if (girisServisi.girisYapildiMi()) {
                kullaniciMenusu();
            } else {
                devam = misafirMenusu();
            }
        }
        System.out.println("Programdan çıkılıyor. İyi günler!");
    }

    // ================================================================ Menüler

    /** @return programdan çıkılacaksa false */
    private boolean misafirMenusu() {
        System.out.println();
        System.out.println("--- ANA MENÜ ---");
        System.out.println("1. Giriş yap");
        System.out.println("2. Yayındaki içerikleri görüntüle (misafir)");
        System.out.println("0. Programdan çık");
        int secim = girdi.sayiOku("Seçiminiz: ", 0, 2);

        switch (secim) {
            case 1:
                girisYap();
                break;
            case 2:
                icerikleriListele(icerikServisi.yayindakiIcerikler(), "Yayındaki İçerikler");
                break;
            default:
                return false;
        }
        return true;
    }

    private void kullaniciMenusu() {
        Kullanici aktif = girisServisi.getAktifKullanici();
        System.out.println();
        System.out.println("--- KULLANICI MENÜSÜ | " + aktif.getAdSoyad() + " (" + aktif.getRol() + ") ---");
        System.out.println(" 1. Yayındaki içerikleri listele");
        System.out.println(" 2. İçerik ara");
        System.out.println(" 3. İçerik detayı ve yorumlar");
        System.out.println(" 4. Yeni içerik oluştur");
        System.out.println(" 5. Yorum yap");
        System.out.println(" 6. İçerik beğen");
        System.out.println(" 7. İçerik kaydet");
        System.out.println(" 8. Kaydettiğim içerikler");
        System.out.println(" 9. Onay bekleyen içerikler (Editör / Admin)");
        System.out.println("10. Rapor oluştur (rapor.txt)");
        System.out.println(" 0. Çıkış yap");
        int secim = girdi.sayiOku("Seçiminiz: ", 0, 10);

        try {
            switch (secim) {
                case 1:
                    icerikleriListele(icerikServisi.yayindakiIcerikler(), "Yayındaki İçerikler");
                    break;
                case 2:
                    icerikAra();
                    break;
                case 3:
                    icerikDetayi();
                    break;
                case 4:
                    icerikOlustur(aktif);
                    break;
                case 5:
                    yorumYap(aktif);
                    break;
                case 6:
                    begen(aktif);
                    break;
                case 7:
                    kaydet(aktif);
                    break;
                case 8:
                    icerikleriListele(icerikServisi.kaydedilenleriGetir(aktif), "Kaydettiğim İçerikler");
                    break;
                case 9:
                    onayIslemleri(aktif);
                    break;
                case 10:
                    raporOlustur();
                    break;
                default:
                    girisServisi.cikisYap();
                    System.out.println("Çıkış yapıldı.");
            }
        } catch (KampusException e) {
            System.out.println("[HATA] " + e.getMessage());
        }
    }

    // ================================================================ İşlemler

    private void girisYap() {
        String kullaniciAdi = girdi.metinOku("Kullanıcı adı: ");
        String sifre = girdi.metinOku("Şifre: ");
        try {
            Kullanici kullanici = girisServisi.girisYap(kullaniciAdi, sifre);
            System.out.println("Hoş geldiniz, " + kullanici.getAdSoyad() + "!");
        } catch (KampusException e) {
            System.out.println("[HATA] Giriş başarısız: " + e.getMessage());
        }
    }

    private void icerikAra() throws KampusException {
        System.out.println("1. Anahtar kelimeye göre");
        System.out.println("2. Fakülteye göre");
        System.out.println("3. Kategoriye göre");
        System.out.println("4. Anahtar kelime + fakülte");
        int secim = girdi.sayiOku("Arama türü: ", 1, 4);

        List<Icerik> sonuc;
        switch (secim) {
            case 1:
                sonuc = icerikServisi.ara(girdi.metinOku("Anahtar kelime: "));
                break;
            case 2:
                sonuc = icerikServisi.ara(fakulteSec());
                break;
            case 3:
                sonuc = icerikServisi.ara(kategoriSec());
                break;
            default:
                String kelime = girdi.metinOku("Anahtar kelime: ");
                sonuc = icerikServisi.ara(kelime, fakulteSec());
        }
        icerikleriListele(sonuc, "Arama Sonuçları");
    }

    private void icerikDetayi() throws KampusException {
        int id = girdi.sayiOku("İçerik numarası: ");
        Icerik icerik = icerikServisi.yayindakiIcerikGetir(id);

        System.out.println();
        System.out.println("#" + icerik.getId() + " [" + icerik.getTur() + "] " + icerik.getBaslik());
        System.out.println("Fakülte : " + fakulteAdi(icerik) + " | Kategori: " + kategoriAdi(icerik));
        System.out.println("Yazar   : " + icerik.getYazar().getAdSoyad());
        System.out.println("Beğeni  : " + icerikServisi.begeniSayisi(id));
        System.out.println("--------------------------------------------------");
        System.out.println(icerik.getMetin());
        System.out.println("--------------------------------------------------");

        List<Yorum> yorumlar = icerikServisi.yorumlariGetir(id);
        System.out.println("Yorumlar (" + yorumlar.size() + "):");
        for (Yorum yorum : yorumlar) {
            System.out.println("  - " + yorum.getYazar().getAdSoyad() + " ("
                    + TarihYardimcisi.formatla(yorum.getTarih()) + "): " + yorum.getMetin());
        }
    }

    private void icerikOlustur(Kullanici aktif) throws KampusException {
        System.out.println("1. Kampüs Haberi");
        System.out.println("2. Etkinlik Duyurusu");
        System.out.println("3. Acil Duyuru");
        int tur = girdi.sayiOku("İçerik türü: ", 1, 3);

        String baslik = girdi.metinOku("Başlık: ");
        String metin = girdi.metinOku("Metin: ");
        Fakulte fakulte = fakulteSec();
        Kategori kategori = kategoriSec();

        Icerik icerik;
        switch (tur) {
            case 1:
                icerik = icerikServisi.haberOlustur(aktif, baslik, metin, fakulte, kategori);
                break;
            case 2:
                LocalDate tarih = girdi.tarihOku("Etkinlik tarihi (gg.aa.yyyy): ");
                String yer = girdi.metinOku("Etkinlik yeri: ");
                icerik = icerikServisi.etkinlikOlustur(aktif, baslik, metin, fakulte, kategori, tarih, yer);
                break;
            default:
                icerik = icerikServisi.acilDuyuruOlustur(aktif, baslik, metin, fakulte, kategori);
        }
        System.out.println("İçerik oluşturuldu (#" + icerik.getId() + "). Editör onayından sonra yayınlanacak.");
    }

    private void yorumYap(Kullanici aktif) throws KampusException {
        int id = girdi.sayiOku("Yorum yapılacak içerik numarası: ");
        String metin = girdi.metinOku("Yorumunuz: ");
        icerikServisi.yorumYap(aktif, id, metin);
        System.out.println("Yorumunuz eklendi.");
    }

    private void begen(Kullanici aktif) throws KampusException {
        int id = girdi.sayiOku("Beğenilecek içerik numarası: ");
        icerikServisi.begen(aktif, id);
        System.out.println("İçerik beğenildi. Toplam beğeni: " + icerikServisi.begeniSayisi(id));
    }

    private void kaydet(Kullanici aktif) throws KampusException {
        int id = girdi.sayiOku("Kaydedilecek içerik numarası: ");
        icerikServisi.kaydet(aktif, id);
        System.out.println("İçerik kaydedilenler listenize eklendi.");
    }

    private void onayIslemleri(Kullanici aktif) throws KampusException {
        if (!aktif.onayVerebilirMi()) {
            throw new YetkisizIslemException("Bu menü yalnızca Editör ve Admin kullanıcılar içindir.");
        }
        List<Icerik> bekleyenler = onayServisi.onayBekleyenler();
        icerikleriListele(bekleyenler, "Onay Bekleyen İçerikler");
        if (bekleyenler.isEmpty()) {
            return;
        }

        int id = girdi.sayiOku("İşlem yapılacak içerik numarası: ");
        System.out.println("1. Onayla ve yayınla");
        System.out.println("2. Reddet");
        System.out.println("0. Vazgeç");
        int secim = girdi.sayiOku("Seçiminiz: ", 0, 2);

        if (secim == 1) {
            onayServisi.onayla(aktif, id);
            System.out.println("İçerik yayınlandı.");
        } else if (secim == 2) {
            String gerekce = girdi.metinOku("Red gerekçesi: ");
            onayServisi.reddet(aktif, id, gerekce);
            System.out.println("İçerik reddedildi.");
        }
    }

    private void raporOlustur() throws KampusException {
        for (String satir : raporServisi.raporOlustur()) {
            System.out.println(satir);
        }
        String yol = raporServisi.raporuDosyayaYaz();
        System.out.println("Rapor dosyaya kaydedildi: " + yol);
    }

    // ================================================================ Yardımcılar

    private void icerikleriListele(List<Icerik> icerikler, String baslik) {
        System.out.println();
        System.out.println("--- " + baslik + " (" + icerikler.size() + ") ---");
        if (icerikler.isEmpty()) {
            System.out.println("Gösterilecek içerik yok.");
            return;
        }
        for (Icerik icerik : icerikler) {
            System.out.printf("#%d [%s] %s | %s | %s | Yazar: %s | %d beğeni%n",
                    icerik.getId(), icerik.getTur(), icerik.getBaslik(),
                    fakulteAdi(icerik), kategoriAdi(icerik),
                    icerik.getYazar().getAdSoyad(), icerikServisi.begeniSayisi(icerik.getId()));
        }
    }

    private Fakulte fakulteSec() throws KampusException {
        List<Fakulte> fakulteler = icerikServisi.getFakulteler();
        if (fakulteler.isEmpty()) {
            throw new KampusException("Sistemde kayıtlı fakülte yok.");
        }
        for (int i = 0; i < fakulteler.size(); i++) {
            System.out.println((i + 1) + ". " + fakulteler.get(i).getAd());
        }
        return fakulteler.get(girdi.sayiOku("Fakülte seçin: ", 1, fakulteler.size()) - 1);
    }

    private Kategori kategoriSec() throws KampusException {
        List<Kategori> kategoriler = icerikServisi.getKategoriler();
        if (kategoriler.isEmpty()) {
            throw new KampusException("Sistemde kayıtlı kategori yok.");
        }
        for (int i = 0; i < kategoriler.size(); i++) {
            System.out.println((i + 1) + ". " + kategoriler.get(i).getAd());
        }
        return kategoriler.get(girdi.sayiOku("Kategori seçin: ", 1, kategoriler.size()) - 1);
    }

    private String fakulteAdi(Icerik icerik) {
        return icerik.getFakulte() == null ? "-" : icerik.getFakulte().getAd();
    }

    private String kategoriAdi(Icerik icerik) {
        return icerik.getKategori() == null ? "-" : icerik.getKategori().getAd();
    }
}
