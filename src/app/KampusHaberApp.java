package app;

import exception.KampusException;
import interfaces.Bildirilebilir;
import model.content.Fakulte;
import model.content.Icerik;
import model.content.Kategori;
import model.interaction.EmailBildirimi;
import model.interaction.UygulamaBildirimi;
import model.user.Admin;
import model.user.Akademisyen;
import model.user.Editor;
import model.user.KulupBaskani;
import model.user.Kullanici;
import model.user.Ogrenci;
import repository.IcerikRepository;
import repository.KullaniciRepository;
import repository.YorumRepository;
import service.GirisServisi;
import service.IcerikServisi;
import service.OnayServisi;
import service.RaporServisi;
import util.DosyaYoneticisi;
import util.GirdiKontrol;
import util.IdUretici;
import util.TarihYardimcisi;

import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

/**
 * Programın giriş noktası (main). Tüm katmanları birbirine bağlar,
 * örnek verileri yükler ve konsol menüsünü başlatır.
 */
public class KampusHaberApp {

    public static void main(String[] args) {
        // 1) Veri katmanı
        KullaniciRepository kullaniciRepository = new KullaniciRepository();
        IcerikRepository icerikRepository = new IcerikRepository();
        YorumRepository yorumRepository = new YorumRepository();

        // 2) Yardımcılar ve bildirim kanalları
        DosyaYoneticisi dosyaYoneticisi = new DosyaYoneticisi();
        List<Bildirilebilir> bildirimKanallari = Arrays.asList(new EmailBildirimi(), new UygulamaBildirimi());

        // 3) Servis katmanı
        GirisServisi girisServisi = new GirisServisi(kullaniciRepository, dosyaYoneticisi);
        IcerikServisi icerikServisi = new IcerikServisi(icerikRepository, yorumRepository);
        OnayServisi onayServisi = new OnayServisi(icerikRepository, kullaniciRepository, bildirimKanallari);
        RaporServisi raporServisi = new RaporServisi(icerikServisi, dosyaYoneticisi);

        // 4) Örnek veriler
        ornekVerileriYukle(kullaniciRepository, icerikServisi);

        // 5) Menü
        try (Scanner scanner = new Scanner(System.in)) {
            KonsolMenu menu = new KonsolMenu(new GirdiKontrol(scanner), girisServisi,
                    icerikServisi, onayServisi, raporServisi);
            menu.baslat();
        }
    }

    /**
     * Sunumda hemen deneme yapılabilmesi için hazır kullanıcı, fakülte, kategori ve içerikler.
     * Kullanıcı adları / şifreler:
     * ogrenci/1234, akademisyen/1234, kulup/1234, editor/1234, admin/1234
     */
    private static void ornekVerileriYukle(KullaniciRepository kullaniciRepository, IcerikServisi icerikServisi) {
        Kullanici ogrenci = new Ogrenci(IdUretici.yeniKullaniciId(), "Ali Yılmaz", "ogrenci", "1234");
        Kullanici akademisyen = new Akademisyen(IdUretici.yeniKullaniciId(), "Dr. Ayşe Demir", "akademisyen", "1234");
        Kullanici kulupBaskani = new KulupBaskani(IdUretici.yeniKullaniciId(), "Mehmet Kaya", "kulup", "1234");
        Kullanici editor = new Editor(IdUretici.yeniKullaniciId(), "Zeynep Arslan", "editor", "1234");
        Kullanici admin = new Admin(IdUretici.yeniKullaniciId(), "Sistem Yöneticisi", "admin", "1234");

        kullaniciRepository.ekle(ogrenci);
        kullaniciRepository.ekle(akademisyen);
        kullaniciRepository.ekle(kulupBaskani);
        kullaniciRepository.ekle(editor);
        kullaniciRepository.ekle(admin);

        Fakulte muhendislik = new Fakulte(IdUretici.yeniGenelId(), "Mühendislik Fakültesi");
        Fakulte iibf = new Fakulte(IdUretici.yeniGenelId(), "İktisadi ve İdari Bilimler Fakültesi");
        Fakulte saglik = new Fakulte(IdUretici.yeniGenelId(), "Sağlık Bilimleri Fakültesi");
        icerikServisi.fakulteEkle(muhendislik);
        icerikServisi.fakulteEkle(iibf);
        icerikServisi.fakulteEkle(saglik);

        Kategori akademik = new Kategori(IdUretici.yeniGenelId(), "Akademik");
        Kategori sosyal = new Kategori(IdUretici.yeniGenelId(), "Sosyal");
        Kategori spor = new Kategori(IdUretici.yeniGenelId(), "Spor");
        Kategori sinav = new Kategori(IdUretici.yeniGenelId(), "Sınav");
        icerikServisi.kategoriEkle(akademik);
        icerikServisi.kategoriEkle(sosyal);
        icerikServisi.kategoriEkle(spor);
        icerikServisi.kategoriEkle(sinav);

        try {
            Icerik haber = icerikServisi.haberOlustur(akademisyen, "Yapay Zekâ Laboratuvarı Açıldı",
                    "Mühendislik Fakültesi bünyesinde yeni yapay zekâ laboratuvarı hizmete girdi.",
                    muhendislik, akademik);
            Icerik etkinlik = icerikServisi.etkinlikOlustur(kulupBaskani, "Bahar Şenliği Konseri",
                    "Müzik Kulübü kampüs bahçesinde açık hava konseri düzenliyor.",
                    iibf, sosyal, TarihYardimcisi.bugun().plusDays(14), "Kampüs Bahçesi");
            Icerik acil = icerikServisi.acilDuyuruOlustur(editor, "Final Sınav Salonu Değişikliği",
                    "EFC203 final sınavı B-201 yerine A-105 salonunda yapılacaktır.",
                    muhendislik, sinav);

            // Örnek içerikler doğrudan yayına alınır (editör onayını beklemeden).
            haber.yayinla();
            etkinlik.yayinla();
            acil.yayinla();

            // Onay menüsünü sunumda göstermek için bir içerik onay bekler durumda bırakılır.
            icerikServisi.haberOlustur(akademisyen, "Sağlık Taraması Günleri",
                    "Sağlık Bilimleri Fakültesi öğrencilere ücretsiz sağlık taraması yapacak.",
                    saglik, sosyal);
        } catch (KampusException e) {
            System.out.println("[UYARI] Örnek içerikler yüklenemedi: " + e.getMessage());
        }
    }
}
