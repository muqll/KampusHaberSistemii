package model.interaction;

public class Yorum {
    private int id;
    private int kullaniciId;
    private int icerikId;
    private String metin;

    public Yorum(int id, int kullaniciId, int icerikId, String metin) {
        this.id = id;
        this.kullaniciId = kullaniciId;
        this.icerikId = icerikId;
        setMetin(metin);
    }

    public int getId() {
        return id;
    }

    public int getKullaniciId() {
        return kullaniciId;
    }

    public int getIcerikId() {
        return icerikId;
    }

    public String getMetin() {
        return metin;
    }

    public void setMetin(String metin) {
        if (metin == null || metin.isBlank()) {
            throw new IllegalArgumentException("Yorum metni boş olamaz.");
        }
        this.metin = metin.trim();
    }
}