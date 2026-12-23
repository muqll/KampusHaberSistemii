package exception;

/**
 * Zorunlu bir alan boş bırakıldığında fırlatılır.
 * Örnek: içerik başlığı boş girildi, arama kelimesi boş girildi.
 */
public class BosAlanException extends KampusException {

    private final String alanAdi;

    // 1. constructor: sadece alan adı verilir
    public BosAlanException(String alanAdi) {
        super(alanAdi + " boş bırakılamaz.");
        this.alanAdi = alanAdi;
    }

    // 2. constructor (OVERLOADING): alan adı + ek açıklama verilir
    public BosAlanException(String alanAdi, String ekAciklama) {
        super(alanAdi + " boş bırakılamaz. " + ekAciklama);
        this.alanAdi = alanAdi;
    }

    public String getAlanAdi() {
        return alanAdi;
    }

    @Override
    public String getHataKodu() {
        return "BOS-ALAN";
    }
}
