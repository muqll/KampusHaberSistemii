package util;

/**
 * Sistemdeki tüm nesneler için benzersiz (tekrar etmeyen) ID numaraları üretir.
 * Her nesne türünün kendi sayacı vardır, böylece kullanıcı, içerik ve yorum
 * numaraları birbirinden bağımsız olarak 1'den başlar.
 */
public final class IdUretici {

    private static int kullaniciSayaci = 1;
    private static int icerikSayaci = 1;
    private static int yorumSayaci = 1;
    private static int genelSayac = 1;

    // Yardımcı sınıf: nesnesi oluşturulmaz, metotlar static olarak çağrılır.
    private IdUretici() {
    }

    public static synchronized int yeniKullaniciId() {
        return kullaniciSayaci++;
    }

    public static synchronized int yeniIcerikId() {
        return icerikSayaci++;
    }

    public static synchronized int yeniYorumId() {
        return yorumSayaci++;
    }

    /** Fakülte, kategori gibi diğer nesneler için kullanılır. */
    public static synchronized int yeniGenelId() {
        return genelSayac++;
    }
}
