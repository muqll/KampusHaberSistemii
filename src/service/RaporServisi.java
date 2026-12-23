package service;

import exception.KampusException;
import model.content.Icerik;
import util.DosyaYoneticisi;
import util.TarihYardimcisi;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Sistemdeki içeriklerin istatistiklerini hazırlar ve rapor.txt dosyasına yazar.
 */
public class RaporServisi {

    public static final String VARSAYILAN_RAPOR_DOSYASI = "rapor.txt";

    private final IcerikServisi icerikServisi;
    private final DosyaYoneticisi dosyaYoneticisi;

    public RaporServisi(IcerikServisi icerikServisi, DosyaYoneticisi dosyaYoneticisi) {
        this.icerikServisi = icerikServisi;
        this.dosyaYoneticisi = dosyaYoneticisi;
    }

    /** Raporun satırlarını hazırlar (ekrana veya dosyaya yazılabilir). */
    public List<String> raporOlustur() {
        List<Icerik> icerikler = icerikServisi.tumIcerikler();
        List<String> satirlar = new ArrayList<>();

        int yayinda = 0;
        int bekleyen = 0;
        int reddedilen = 0;
        Map<String, Integer> tureGore = new LinkedHashMap<>();
        Icerik enCokBegenilen = null;
        int enYuksekBegeni = -1;

        for (Icerik icerik : icerikler) {
            if (icerik.yayindaMi()) {
                yayinda++;
            } else if (icerik.onayBekliyorMu()) {
                bekleyen++;
            } else {
                reddedilen++;
            }
            // Polimorfizm: getTur() her içerik alt sınıfında farklı değer döndürür.
            tureGore.merge(icerik.getTur(), 1, Integer::sum);

            int begeni = icerikServisi.begeniSayisi(icerik.getId());
            if (begeni > enYuksekBegeni) {
                enYuksekBegeni = begeni;
                enCokBegenilen = icerik;
            }
        }

        satirlar.add("==================================================");
        satirlar.add("   KAMPÜS HABER VE DUYURU SİSTEMİ - DURUM RAPORU");
        satirlar.add("==================================================");
        satirlar.add("Rapor tarihi      : " + TarihYardimcisi.simdiMetin());
        satirlar.add("Toplam içerik     : " + icerikler.size());
        satirlar.add("Yayında           : " + yayinda);
        satirlar.add("Onay bekleyen     : " + bekleyen);
        satirlar.add("Reddedilen        : " + reddedilen);
        satirlar.add("");
        satirlar.add("--- İçerik türüne göre dağılım ---");
        for (Map.Entry<String, Integer> kayit : tureGore.entrySet()) {
            satirlar.add(String.format("%-25s : %d", kayit.getKey(), kayit.getValue()));
        }
        satirlar.add("");
        satirlar.add("--- İçerik listesi ---");
        for (Icerik icerik : icerikler) {
            satirlar.add(String.format("#%d [%s] %s | Fakülte: %s | Kategori: %s | Yazar: %s | Durum: %s | Beğeni: %d | Yorum: %d",
                    icerik.getId(),
                    icerik.getTur(),
                    icerik.getBaslik(),
                    icerik.getFakulte() == null ? "-" : icerik.getFakulte().getAd(),
                    icerik.getKategori() == null ? "-" : icerik.getKategori().getAd(),
                    icerik.getYazar() == null ? "-" : icerik.getYazar().getAdSoyad(),
                    durumMetni(icerik),
                    icerikServisi.begeniSayisi(icerik.getId()),
                    icerikServisi.yorumlariGetir(icerik.getId()).size()));
        }
        satirlar.add("");
        if (enCokBegenilen != null && enYuksekBegeni > 0) {
            satirlar.add("En çok beğenilen içerik: #" + enCokBegenilen.getId() + " "
                    + enCokBegenilen.getBaslik() + " (" + enYuksekBegeni + " beğeni)");
        } else {
            satirlar.add("En çok beğenilen içerik: henüz beğeni yok");
        }
        satirlar.add("==================================================");
        return satirlar;
    }

    /** Raporu varsayılan rapor.txt dosyasına yazar ve dosyanın tam yolunu döndürür. */
    public String raporuDosyayaYaz() throws KampusException {
        return raporuDosyayaYaz(VARSAYILAN_RAPOR_DOSYASI);
    }

    /** Overloading: raporu istenen dosya adına yazar. */
    public String raporuDosyayaYaz(String dosyaAdi) throws KampusException {
        dosyaYoneticisi.yaz(dosyaAdi, raporOlustur());
        return dosyaYoneticisi.tamYol(dosyaAdi);
    }

    private String durumMetni(Icerik icerik) {
        if (icerik.yayindaMi()) {
            return "YAYINDA";
        }
        if (icerik.onayBekliyorMu()) {
            return "ONAY BEKLİYOR";
        }
        return "REDDEDİLDİ";
    }
}
