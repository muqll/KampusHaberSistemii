package model.content;

import java.time.LocalDate;

public class KampusHaberi extends Icerik {
    private String yazar;
    private String kaynak;

    public KampusHaberi(int id, String baslik, String metin, LocalDate yayinTarihi, Fakulte fakulte, Kategori kategori, String yazar, String kaynak) {
        super(id, baslik, metin, yayinTarihi, fakulte, kategori);
        setYazar(yazar); setKaynak(kaynak);
    }

    @Override public String getIcerikTipi() { return "Kampüs Haberi"; }
    public String getYazar() { return yazar; }
    public void setYazar(String yazar) { if (yazar == null || yazar.isBlank()) throw new IllegalArgumentException("Yazar boş olamaz."); this.yazar = yazar.trim(); }
    public String getKaynak() { return kaynak; }
    public void setKaynak(String kaynak) { this.kaynak = kaynak == null ? "" : kaynak.trim(); }

    @Override
    public String toString() { return super.toString() + " | Yazar: " + yazar + (kaynak.isEmpty() ? "" : " | Kaynak: " + kaynak); }
}
