package model.user;

public abstract class Kullanici {
    private final int id;
    private String adSoyad;
    private String eposta;
    private boolean aktif;

    protected Kullanici(int id, String adSoyad, String eposta) {
        if (id <= 0) {
            throw new IllegalArgumentException("Id pozitif olmalıdır.");
        }
        this.id = id;
        setAdSoyad(adSoyad);
        setEposta(eposta);
        this.aktif = true;
    }

    public int getId() {
        return id;
    }

    public String getAdSoyad() {
        return adSoyad;
    }

    public String getEposta() {
        return eposta;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    // final: constructor içinde çağrıldığı için alt sınıflar override edemez
    public final void setAdSoyad(String adSoyad) {
        this.adSoyad = bosOlamaz(adSoyad, "Ad soyad");
    }

    public final void setEposta(String eposta) {
        String temiz = bosOlamaz(eposta, "E-posta");
        if (!temiz.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new IllegalArgumentException("Geçerli bir e-posta giriniz.");
        }
        this.eposta = temiz;
    }

    // Alt sınıflar da boş alan kontrolü için kullanır
    protected static String bosOlamaz(String deger, String alanAdi) {
        if (deger == null || deger.isBlank()) {
            throw new IllegalArgumentException(alanAdi + " boş olamaz.");
        }
        return deger.trim();
    }

    public abstract String rolGetir();

    public boolean haberOlusturabilirMi() {
        return false;
    }

    public boolean onaylayabilirMi() {
        return false;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        return id == ((Kullanici) o).id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return "[" + rolGetir() + "] #" + id + " - " + adSoyad + " (" + eposta + ")";
    }
}