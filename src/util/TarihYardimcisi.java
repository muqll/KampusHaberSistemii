package util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Tarih ve saat işlemlerini tek bir yerde toplar.
 * Sistemde tarihler "gg.aa.yyyy" (örn. 25.12.2026) biçiminde gösterilir.
 */
public final class TarihYardimcisi {

    private static final DateTimeFormatter TARIH_BICIMI = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final DateTimeFormatter TARIH_SAAT_BICIMI = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private TarihYardimcisi() {
    }

    public static LocalDateTime simdi() {
        return LocalDateTime.now();
    }

    public static LocalDate bugun() {
        return LocalDate.now();
    }

    /** Overloading: tarih + saat bilgisini metne çevirir. */
    public static String formatla(LocalDateTime tarihSaat) {
        return tarihSaat == null ? "-" : tarihSaat.format(TARIH_SAAT_BICIMI);
    }

    /** Overloading: yalnızca tarih bilgisini metne çevirir. */
    public static String formatla(LocalDate tarih) {
        return tarih == null ? "-" : tarih.format(TARIH_BICIMI);
    }

    public static String simdiMetin() {
        return formatla(simdi());
    }

    /**
     * "gg.aa.yyyy" biçimindeki metni tarihe çevirir.
     *
     * @throws DateTimeParseException metin geçerli bir tarih değilse
     */
    public static LocalDate tarihCozumle(String metin) {
        return LocalDate.parse(metin.trim(), TARIH_BICIMI);
    }

    public static boolean gecmisMi(LocalDate tarih) {
        return tarih != null && tarih.isBefore(bugun());
    }
}
