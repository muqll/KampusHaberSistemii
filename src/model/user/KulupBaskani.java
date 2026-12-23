package model.user;

public class KulupBaskani extends Kullanici {
    private final String kulupAdi;

    public KulupBaskani(int id, String adSoyad, String eposta, String kulupAdi) {
        super(id, adSoyad, eposta);
        this.kulupAdi = bosOlamaz(kulupAdi, "Kulüp adı");
    }

    public String getKulupAdi() {
        return kulupAdi;
    }

    @Override
    public String rolGetir() {
        return "Kulüp Başkanı";
    }

    @Override
    public boolean haberOlusturabilirMi() {
        return true;
    }
}