package model.interaction;

public class Begeni {
    private int id;
    private int kullaniciId;
    private int icerikId;

    public Begeni(int id, int kullaniciId, int icerikId) {
        this.id = id;
        this.kullaniciId = kullaniciId;
        this.icerikId = icerikId;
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
}
