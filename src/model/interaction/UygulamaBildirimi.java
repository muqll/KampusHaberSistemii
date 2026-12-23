package model.interaction;

import interfaces.Bildirilebilir;

public class UygulamaBildirimi extends Bildirim implements Bildirilebilir {
    private int kullaniciId;

    public UygulamaBildirimi(int id, String mesaj, int kullaniciId) {
        super(id, mesaj);
        this.kullaniciId = kullaniciId;
    }

    public int getKullaniciId() {
        return kullaniciId;
    }

    @Override
    public String kanalAdiGetir() {
        return "Uygulama İçi";
    }

    @Override
    public void bildir(String mesaj) {
        setMesaj(mesaj);
        System.out.println("[Uygulama Bildirimi -> Kullanıcı #" + kullaniciId + "] " + getMesaj());
    }
}