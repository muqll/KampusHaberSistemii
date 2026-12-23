package model.content;

import java.time.LocalDate;


public class EtkinlikDuyurusu extends Icerik {

    private LocalDate etkinlikTarihi;
    private String konum;
    private boolean kayitGerekliMi;


    public EtkinlikDuyurusu(int id, String baslik, String metin, LocalDate yayinTarihi,
                            Fakulte fakulte, Kategori kategori,
                            LocalDate etkinlikTarihi, String konum, boolean kayitGerekliMi) {
        super(id, baslik, metin, yayinTarihi, fakulte, kategori);
        setEtkinlikTarihi(etkinlikTarihi);
        setKonum(konum);
        setKayitGerekliMi(kayitGerekliMi);
    }


    @Override
    public String getIcerikTipi() {
        return "Etkinlik Duyurusu";
    }


    public LocalDate getEtkinlikTarihi() {
        return etkinlikTarihi;
    }
    public void setEtkinlikTarihi(LocalDate etkinlikTarihi) {
        if (etkinlikTarihi == null) {
            throw new IllegalArgumentException("Etkinlik tarihi boş olamaz.");
        }
        this.etkinlikTarihi = etkinlikTarihi;
    }


    public String getKonum() {
        return konum;
    }
    public void setKonum(String konum) {
        if (konum == null || konum.isBlank()) {
            throw new IllegalArgumentException("Etkinlik konumu boş olamaz.");
        }
        this.konum = konum.trim();
    }


    public boolean isKayitGerekliMi() {
        return kayitGerekliMi;
    }
    public void setKayitGerekliMi(boolean kayitGerekliMi) {
        this.kayitGerekliMi = kayitGerekliMi;
    }


    @Override
    public String toString() {
        String kayitDurumu = kayitGerekliMi ? "Kayıt Gerekli" : "Kayıt Gerekmiyor";
        return super.toString() + " | Tarih: " + etkinlikTarihi
                + " | Konum: " + konum + " | " + kayitDurumu;
    }
}
