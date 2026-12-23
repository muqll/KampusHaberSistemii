package model.user;

public class Ogrenci extends Kullanici {
    private final String ogrenciNo;
    private final String bolum;

    public Ogrenci(int id, String adSoyad, String eposta, String ogrenciNo, String bolum) {
        super(id, adSoyad, eposta);
        this.ogrenciNo = bosOlamaz(ogrenciNo, "Öğrenci no");
        this.bolum = bosOlamaz(bolum, "Bölüm");
    }

    public String getOgrenciNo() {
        return ogrenciNo;
    }

    public String getBolum() {
        return bolum;
    }

    @Override
    public String rolGetir() {
        return "Öğrenci";
    }
}