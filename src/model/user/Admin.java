package model.user;

public class Admin extends Kullanici {
    public Admin(int id, String adSoyad, String eposta) {
        super(id, adSoyad, eposta);
    }

    @Override
    public String rolGetir() {
        return "Admin";
    }

    @Override
    public boolean onaylayabilirMi() {
        return true;
    }
}
