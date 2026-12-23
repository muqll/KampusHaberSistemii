package exception;

/**
 * Projedeki tüm özel hataların atası (üst sınıfı).
 *
 * abstract: Tek başına "genel bir kampüs hatası" fırlatılmaz;
 * her zaman ne olduğu belli olan bir alt sınıf fırlatılır
 * (BosAlanException, YetkisizIslemException, KayitBulunamadiException).
 *
 * extends Exception: Bu bir "checked" (kontrollü) istisnadır.
 * Yani bu hatayı fırlatabilen her metot bunu "throws" ile bildirmek,
 * çağıran kod da try-catch ile yakalamak ZORUNDADIR. Derleyici bunu kontrol eder.
 */
public abstract class KampusException extends Exception {

    protected KampusException(String mesaj) {
        super(mesaj);
    }

    /**
     * Her hata türünün kendine ait kısa bir kodu vardır.
     * Alt sınıflar bu metodu kendi kodlarıyla override eder.
     */
    public abstract String getHataKodu();

    /**
     * Kullanıcıya gösterilecek hazır mesaj.
     * Örnek çıktı: "[KAYIT-404] İçerik bulunamadı (id: 7)."
     */
    public String kullaniciMesaji() {
        return "[" + getHataKodu() + "] " + getMessage();
    }
}
