package model.user;

public class Editor extends Kullanici {
    private final String sorumluAlan;

    public Editor(int id, String adSoyad, String eposta, String sorumluAlan) {
        super(id, adSoyad, eposta);
        this.sorumluAlan = bosOlamaz(sorumluAlan, "Sorumlu alan");
    }

    public String getSorumluAlan() {
        return sorumluAlan;
    }

    @Override
    public String rolGetir() {
        return "Editör";
    }

    @Override
    public boolean onaylayabilirMi() {
        return true;
    }
}