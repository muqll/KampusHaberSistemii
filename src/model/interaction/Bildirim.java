package model.interaction;

public abstract class Bildirim {
    private int id;
    private String mesaj;
    private boolean okundu;

    public Bildirim(int id, String mesaj) {
        this.id = id;
        setMesaj(mesaj);
        this.okundu = false;
    }

    public int getId() {
        return id;
    }

    public String getMesaj() {
        return mesaj;
    }

    public void setMesaj(String mesaj) {
        if (mesaj == null || mesaj.isBlank()) {
            throw new IllegalArgumentException("Bildirim mesajı boş olamaz.");
        }
        this.mesaj = mesaj.trim();
    }

    public boolean isOkundu() {
        return okundu;
    }

    public void okunduIsaretle() {
        this.okundu = true;
    }

    public abstract String kanalAdiGetir();
}