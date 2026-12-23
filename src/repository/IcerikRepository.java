package repository;

import exception.BosAlanException;
import model.content.AcilDuyuru;
import model.content.Fakulte;
import model.content.Icerik;
import model.content.Kategori;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * İçerikleri (KampusHaberi, EtkinlikDuyurusu, AcilDuyuru) saklar ve arama yapar.
 */
public class IcerikRepository extends TemelRepository<Icerik> {

    // Türkçe büyük/küçük harf dönüşümü için (İ -> i, I -> ı)
    private static final Locale TURKCE = Locale.forLanguageTag("tr");

    @Override
    protected int idGetir(Icerik icerik) {
        return icerik.getId();
    }

    @Override
    protected String kayitTuru() {
        return "İçerik";
    }

    /** Başlıkta veya metinde kelime geçen içerikleri bulur. */
    public List<Icerik> ara(String kelime) throws BosAlanException {
        if (kelime == null || kelime.isBlank()) {
            throw new BosAlanException("Arama kelimesi");
        }
        String aranan = kelime.trim().toLowerCase(TURKCE);
        List<Icerik> sonuc = new ArrayList<>();
        for (Icerik i : tumunuGetir()) {
            String baslik = i.getBaslik().toLowerCase(TURKCE);
            String metin = i.getMetin().toLowerCase(TURKCE);
            if (baslik.contains(aranan) || metin.contains(aranan)) {
                sonuc.add(i);
            }
        }
        return sonuc;
    }

    /** OVERLOADING: Aynı arama, ama sadece verilen kategoride. */
    public List<Icerik> ara(String kelime, Kategori kategori) throws BosAlanException {
        if (kategori == null) {
            throw new BosAlanException("Kategori");
        }
        List<Icerik> sonuc = new ArrayList<>();
        for (Icerik i : ara(kelime)) {
            if (i.getKategori().getId() == kategori.getId()) {
                sonuc.add(i);
            }
        }
        return sonuc;
    }

    /** OVERLOADING: Aynı arama, ama sadece verilen fakültede. */
    public List<Icerik> ara(String kelime, Fakulte fakulte) throws BosAlanException {
        if (fakulte == null) {
            throw new BosAlanException("Fakülte");
        }
        List<Icerik> sonuc = new ArrayList<>();
        for (Icerik i : ara(kelime)) {
            if (i.getFakulte().getId() == fakulte.getId()) {
                sonuc.add(i);
            }
        }
        return sonuc;
    }

    public List<Icerik> fakulteyeGoreListele(Fakulte fakulte) {
        List<Icerik> sonuc = new ArrayList<>();
        for (Icerik i : tumunuGetir()) {
            if (fakulte != null && i.getFakulte().getId() == fakulte.getId()) {
                sonuc.add(i);
            }
        }
        return sonuc;
    }

    /**
     * ÇOK BİÇİMLİLİK: getIcerikTipi() abstract bir metot; her alt sınıf
     * kendi adını döndürür ("Kampüs Haberi", "Acil Duyuru"...).
     */
    public List<Icerik> tipeGoreListele(String icerikTipi) {
        List<Icerik> sonuc = new ArrayList<>();
        for (Icerik i : tumunuGetir()) {
            if (i.getIcerikTipi().equalsIgnoreCase(icerikTipi)) {
                sonuc.add(i);
            }
        }
        return sonuc;
    }

    /**
     * Verilen tarihte hâlâ geçerli olan acil duyurular,
     * en yüksek öncelikliden düşüğe sıralı.
     * instanceof: listedeki içeriğin gerçekte AcilDuyuru olup olmadığını kontrol eder.
     */
    public List<AcilDuyuru> gecerliAcilDuyurular(LocalDate tarih) {
        List<AcilDuyuru> sonuc = new ArrayList<>();
        for (Icerik i : tumunuGetir()) {
            if (i instanceof AcilDuyuru acil && acil.isGecerli(tarih)) {
                sonuc.add(acil);
            }
        }
        sonuc.sort(Comparator.comparingInt(AcilDuyuru::getOncelikSeviyesi).reversed());
        return sonuc;
    }
}
