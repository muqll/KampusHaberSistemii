package service;

import exception.BosAlanException;
import exception.KampusException;
import exception.KayitBulunamadiException;
import exception.YetkisizIslemException;
import model.content.AcilDuyuru;
import model.content.EtkinlikDuyurusu;
import model.content.Fakulte;
import model.content.Icerik;
import model.content.KampusHaberi;
import model.content.Kategori;
import model.interaction.Begeni;
import model.interaction.KaydedilenIcerik;
import model.interaction.Yorum;
import model.user.Kullanici;
import repository.IcerikRepository;
import repository.YorumRepository;
import util.GirdiKontrol;
import util.IdUretici;
import util.TarihYardimcisi;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * İçerik oluşturma, arama, yorum, beğeni ve kaydetme işlemlerinin iş kurallarını yönetir.
 * Yeni oluşturulan her içerik "onay bekliyor" durumundadır; yayına OnayServisi alır.
 */
public class IcerikServisi {

    /** Kullanici.icerikOlusturabilirMi(tur) metoduna gönderilen içerik türleri. */
    public static final String TUR_HABER = "HABER";
    public static final String TUR_ETKINLIK = "ETKINLIK";
    public static final String TUR_ACIL = "ACIL";

    private final IcerikRepository icerikRepository;
    private final YorumRepository yorumRepository;
    private final List<Begeni> begeniler = new ArrayList<>();
    private final List<KaydedilenIcerik> kaydedilenler = new ArrayList<>();
    private final List<Fakulte> fakulteler = new ArrayList<>();
    private final List<Kategori> kategoriler = new ArrayList<>();

    public IcerikServisi(IcerikRepository icerikRepository, YorumRepository yorumRepository) {
        this.icerikRepository = icerikRepository;
        this.yorumRepository = yorumRepository;
    }

    // ---------------------------------------------------------------- Fakülte / Kategori

    public void fakulteEkle(Fakulte fakulte) {
        fakulteler.add(fakulte);
    }

    public void kategoriEkle(Kategori kategori) {
        kategoriler.add(kategori);
    }

    public List<Fakulte> getFakulteler() {
        return Collections.unmodifiableList(fakulteler);
    }

    public List<Kategori> getKategoriler() {
        return Collections.unmodifiableList(kategoriler);
    }

    // ---------------------------------------------------------------- İçerik oluşturma

    public Icerik haberOlustur(Kullanici yazar, String baslik, String metin,
                               Fakulte fakulte, Kategori kategori) throws KampusException {
        ortakKontrol(yazar, TUR_HABER, baslik, metin, fakulte, kategori);
        Icerik icerik = new KampusHaberi(IdUretici.yeniIcerikId(), baslik.trim(), metin.trim(),
                yazar, fakulte, kategori);
        icerikRepository.ekle(icerik);
        return icerik;
    }

    public Icerik etkinlikOlustur(Kullanici yazar, String baslik, String metin, Fakulte fakulte,
                                  Kategori kategori, LocalDate etkinlikTarihi, String yer) throws KampusException {
        ortakKontrol(yazar, TUR_ETKINLIK, baslik, metin, fakulte, kategori);
        GirdiKontrol.bosKontrol(yer, "Etkinlik yeri");
        if (etkinlikTarihi == null) {
            throw new BosAlanException("Etkinlik tarihi boş bırakılamaz.");
        }
        if (TarihYardimcisi.gecmisMi(etkinlikTarihi)) {
            throw new KampusException("Etkinlik tarihi geçmiş bir tarih olamaz.");
        }
        Icerik icerik = new EtkinlikDuyurusu(IdUretici.yeniIcerikId(), baslik.trim(), metin.trim(),
                yazar, fakulte, kategori, etkinlikTarihi, yer.trim());
        icerikRepository.ekle(icerik);
        return icerik;
    }

    public Icerik acilDuyuruOlustur(Kullanici yazar, String baslik, String metin,
                                    Fakulte fakulte, Kategori kategori) throws KampusException {
        ortakKontrol(yazar, TUR_ACIL, baslik, metin, fakulte, kategori);
        Icerik icerik = new AcilDuyuru(IdUretici.yeniIcerikId(), baslik.trim(), metin.trim(),
                yazar, fakulte, kategori);
        icerikRepository.ekle(icerik);
        return icerik;
    }

    /** Her içerik türü için ortak olan yetki ve boş alan kontrolleri. */
    private void ortakKontrol(Kullanici yazar, String tur, String baslik, String metin,
                              Fakulte fakulte, Kategori kategori) throws KampusException {
        girisKontrol(yazar);
        // Polimorfizm: her kullanıcı alt sınıfı bu metodu kendi yetkisine göre ezer (override).
        if (!yazar.icerikOlusturabilirMi(tur)) {
            throw new YetkisizIslemException(yazar.getRol() + " rolündeki kullanıcılar bu türde içerik oluşturamaz.");
        }
        GirdiKontrol.bosKontrol(baslik, "Başlık");
        GirdiKontrol.bosKontrol(metin, "Metin");
        if (fakulte == null) {
            throw new BosAlanException("Fakülte seçilmelidir.");
        }
        if (kategori == null) {
            throw new BosAlanException("Kategori seçilmelidir.");
        }
    }

    // ---------------------------------------------------------------- Listeleme

    public List<Icerik> tumIcerikler() {
        return icerikRepository.tumunuGetir();
    }

    public List<Icerik> yayindakiIcerikler() {
        List<Icerik> sonuc = new ArrayList<>();
        for (Icerik icerik : icerikRepository.tumunuGetir()) {
            if (icerik.yayindaMi()) {
                sonuc.add(icerik);
            }
        }
        return sonuc;
    }

    public Icerik icerikGetir(int icerikId) throws KayitBulunamadiException {
        return icerikRepository.bulIdIle(icerikId);
    }

    /** Kullanıcının gördüğü içerik: yayında değilse yalnızca yazarı görebilir. */
    public Icerik yayindakiIcerikGetir(int icerikId) throws KampusException {
        Icerik icerik = icerikGetir(icerikId);
        if (!icerik.yayindaMi()) {
            throw new KayitBulunamadiException(icerikId + " numaralı yayında bir içerik yok.");
        }
        return icerik;
    }

    // ---------------------------------------------------------------- Arama (Overloading)

    /** Anahtar kelimeye göre arama (başlık/metin içinde). */
    public List<Icerik> ara(String anahtarKelime) throws BosAlanException {
        GirdiKontrol.bosKontrol(anahtarKelime, "Arama kelimesi");
        List<Icerik> sonuc = new ArrayList<>();
        for (Icerik icerik : yayindakiIcerikler()) {
            if (icerik.eslesiyorMu(anahtarKelime.trim())) {
                sonuc.add(icerik);
            }
        }
        return sonuc;
    }

    /** Fakülteye göre arama. */
    public List<Icerik> ara(Fakulte fakulte) {
        List<Icerik> sonuc = new ArrayList<>();
        for (Icerik icerik : yayindakiIcerikler()) {
            if (icerik.getFakulte() != null && icerik.getFakulte().getId() == fakulte.getId()) {
                sonuc.add(icerik);
            }
        }
        return sonuc;
    }

    /** Kategoriye göre arama. */
    public List<Icerik> ara(Kategori kategori) {
        List<Icerik> sonuc = new ArrayList<>();
        for (Icerik icerik : yayindakiIcerikler()) {
            if (icerik.getKategori() != null && icerik.getKategori().getId() == kategori.getId()) {
                sonuc.add(icerik);
            }
        }
        return sonuc;
    }

    /** Anahtar kelime + fakülte birlikte. */
    public List<Icerik> ara(String anahtarKelime, Fakulte fakulte) throws BosAlanException {
        List<Icerik> sonuc = new ArrayList<>();
        for (Icerik icerik : ara(anahtarKelime)) {
            if (icerik.getFakulte() != null && icerik.getFakulte().getId() == fakulte.getId()) {
                sonuc.add(icerik);
            }
        }
        return sonuc;
    }

    // ---------------------------------------------------------------- Yorum

    public Yorum yorumYap(Kullanici kullanici, int icerikId, String metin) throws KampusException {
        girisKontrol(kullanici);
        GirdiKontrol.bosKontrol(metin, "Yorum");
        Icerik icerik = yayindakiIcerikGetir(icerikId);
        Yorum yorum = new Yorum(IdUretici.yeniYorumId(), kullanici, icerik, metin.trim());
        yorumRepository.ekle(yorum);
        return yorum;
    }

    public List<Yorum> yorumlariGetir(int icerikId) {
        return yorumRepository.icerigeGoreGetir(icerikId);
    }

    // ---------------------------------------------------------------- Beğeni

    public void begen(Kullanici kullanici, int icerikId) throws KampusException {
        girisKontrol(kullanici);
        Icerik icerik = yayindakiIcerikGetir(icerikId);
        for (Begeni begeni : begeniler) {
            if (begeni.getKullanici().getId() == kullanici.getId()
                    && begeni.getIcerik().getId() == icerikId) {
                throw new KampusException("Bu içeriği zaten beğendiniz.");
            }
        }
        begeniler.add(new Begeni(kullanici, icerik));
    }

    public int begeniSayisi(int icerikId) {
        int sayac = 0;
        for (Begeni begeni : begeniler) {
            if (begeni.getIcerik().getId() == icerikId) {
                sayac++;
            }
        }
        return sayac;
    }

    // ---------------------------------------------------------------- Kaydetme (Favori)

    public void kaydet(Kullanici kullanici, int icerikId) throws KampusException {
        girisKontrol(kullanici);
        Icerik icerik = yayindakiIcerikGetir(icerikId);
        for (KaydedilenIcerik kayit : kaydedilenler) {
            if (kayit.getKullanici().getId() == kullanici.getId()
                    && kayit.getIcerik().getId() == icerikId) {
                throw new KampusException("Bu içerik zaten kaydedilenler listenizde.");
            }
        }
        kaydedilenler.add(new KaydedilenIcerik(kullanici, icerik));
    }

    public List<Icerik> kaydedilenleriGetir(Kullanici kullanici) throws KampusException {
        girisKontrol(kullanici);
        List<Icerik> sonuc = new ArrayList<>();
        for (KaydedilenIcerik kayit : kaydedilenler) {
            if (kayit.getKullanici().getId() == kullanici.getId()) {
                sonuc.add(kayit.getIcerik());
            }
        }
        return sonuc;
    }

    // ---------------------------------------------------------------- Yardımcı

    private void girisKontrol(Kullanici kullanici) throws YetkisizIslemException {
        if (kullanici == null) {
            throw new YetkisizIslemException("Bu işlem için önce giriş yapmalısınız.");
        }
    }
}
