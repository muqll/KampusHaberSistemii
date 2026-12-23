package model.content;

import java.time.LocalDate;


public class AcilDuyuru extends Icerik {

    private int oncelikSeviyesi;
    private LocalDate sonGecerlilikTarihi;


    public AcilDuyuru(int id, String baslik, String metin, LocalDate yayinTarihi,
                      Fakulte fakulte, Kategori kategori,
                      int oncelikSeviyesi, LocalDate sonGecerlilikTarihi) {
        super(id, baslik, metin, yayinTarihi, fakulte, kategori);
        setOncelikSeviyesi(oncelikSeviyesi);
        setSonGecerlilikTarihi(sonGecerlilikTarihi);
    }


    @Override
    public String getIcerikTipi() {
        return "Acil Duyuru";
    }


    public boolean isGecerli(LocalDate tarih) {
        if (tarih == null) {
            throw new IllegalArgumentException("Kontrol tarihi boş olamaz.");
        }
        return !tarih.isAfter(sonGecerlilikTarihi);
    }
    public int getOncelikSeviyesi() {
        return oncelikSeviyesi;
    }


    public void setOncelikSeviyesi(int oncelikSeviyesi) {
        if (oncelikSeviyesi < 1 || oncelikSeviyesi > 5) {
            throw new IllegalArgumentException("Öncelik seviyesi 1 ile 5 arasında olmalıdır.");
        }
        this.oncelikSeviyesi = oncelikSeviyesi;
    }
    public LocalDate getSonGecerlilikTarihi() {
        return sonGecerlilikTarihi;
    }


    public void setSonGecerlilikTarihi(LocalDate sonGecerlilikTarihi) {
        if (sonGecerlilikTarihi == null) {
            throw new IllegalArgumentException("Son geçerlilik tarihi boş olamaz.");
        }
        if (getYayinTarihi() != null && sonGecerlilikTarihi.isBefore(getYayinTarihi())) {
            throw new IllegalArgumentException("Son geçerlilik tarihi yayın tarihinden önce olamaz.");
        }
        this.sonGecerlilikTarihi = sonGecerlilikTarihi;
    }


    @Override
    public String toString() {
        return super.toString() + " | Öncelik: " + oncelikSeviyesi + "/5"
                + " | Geçerlilik Sonu: " + sonGecerlilikTarihi;
    }
}
