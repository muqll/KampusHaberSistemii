package exception;

/**
 * Aranan kayıt (kullanıcı, içerik, yorum...) bulunamadığında fırlatılır.
 */
public class KayitBulunamadiException extends KampusException {

    private final String kayitTuru;

    // 1. constructor: id ile arandığında. Örnek: "Kullanıcı bulunamadı (id: 5)."
    public KayitBulunamadiException(String kayitTuru, int id) {
        super(kayitTuru + " bulunamadı (id: " + id + ").");
        this.kayitTuru = kayitTuru;
    }

    // 2. constructor (OVERLOADING): metin ile arandığında.
    // Örnek: "Kullanıcı bulunamadı (ali@topkapi.edu.tr)."
    public KayitBulunamadiException(String kayitTuru, String arananDeger) {
        super(kayitTuru + " bulunamadı (" + arananDeger + ").");
        this.kayitTuru = kayitTuru;
    }

    public String getKayitTuru() {
        return kayitTuru;
    }

    @Override
    public String getHataKodu() {
        return "KAYIT-404";
    }
}
