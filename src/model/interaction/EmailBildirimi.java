package model.interaction;

import interfaces.Bildirilebilir;

public class EmailBildirimi extends Bildirim implements Bildirilebilir {
    private String hedefEposta;

    public EmailBildirimi(int id, String mesaj, String hedefEposta) {
        super(id, mesaj);
        this.hedefEposta = hedefEposta;
    }

    public String getHedefEposta() {
        return hedefEposta;
    }

    @Override
    public String kanalAdiGetir() {
        return "E-posta";
    }

    @Override
    public void bildir(String mesaj) {
        setMesaj(mesaj);
        System.out.println("[E-posta -> " + hedefEposta + "] " + getMesaj());
    }
}