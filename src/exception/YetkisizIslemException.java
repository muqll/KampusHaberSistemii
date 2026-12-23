package exception;

/**
 * Kullanıcının rolü bir işlemi yapmaya yetmediğinde fırlatılır.
 * Örnek: Öğrenci bir haberi onaylamaya çalışırsa.
 */
public class YetkisizIslemException extends KampusException {

    private final String kullaniciRolu;
    private final String islem;

    public YetkisizIslemException(String kullaniciRolu, String islem) {
        super("'" + kullaniciRolu + "' rolündeki kullanıcı '" + islem + "' işlemini yapamaz.");
        this.kullaniciRolu = kullaniciRolu;
        this.islem = islem;
    }

    public String getKullaniciRolu() {
        return kullaniciRolu;
    }

    public String getIslem() {
        return islem;
    }

    @Override
    public String getHataKodu() {
        return "YETKI-403";
    }
}
