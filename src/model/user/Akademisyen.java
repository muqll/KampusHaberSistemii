package model.user;

public class Akademisyen extends Kullanici {
    private final String unvan;
    private final String anabilimDali;

    public Akademisyen(int id, String adSoyad, String eposta, String unvan, String anabilimDali) {
        super(id, adSoyad, eposta);
        this.unvan = bosOlamaz(unvan, "Unvan");
        this.anabilimDali = bosOlamaz(anabilimDali, "Anabilim dalı");
    }

    public String getUnvan() {
        return unvan;
    }

    public String getAnabilimDali() {
        return anabilimDali;
    }

    @Override
    public String rolGetir() {
        return "Akademisyen";
    }

    @Override
    public boolean haberOlusturabilirMi() {
        return true;
    }
}