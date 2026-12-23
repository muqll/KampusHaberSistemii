package model.content;

public class Kategori {
    private int id;
    private String ad;
    private String aciklama;

    public Kategori(int id, String ad, String aciklama) {
        setId(id);
        setAd(ad);
        setAciklama(aciklama);
    }

    public int getId() { return id; }
    public void setId(int id) {
        if (id <= 0) throw new IllegalArgumentException("Kategori ID pozitif olmalıdır.");
        this.id = id;
    }
    public String getAd() { return ad; }
    public void setAd(String ad) {
        if (ad == null || ad.isBlank()) throw new IllegalArgumentException("Kategori adı boş olamaz.");
        this.ad = ad.trim();
    }
    public String getAciklama() { return aciklama; }
    public void setAciklama(String aciklama) { this.aciklama = aciklama == null ? "" : aciklama.trim(); }

    @Override
    public String toString() {
        return aciklama.isEmpty() ? ad + " (#" + id + ")" : ad + " (#" + id + ") - " + aciklama;
    }
}
