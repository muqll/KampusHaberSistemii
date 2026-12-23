package repository;

import exception.BosAlanException;
import exception.KayitBulunamadiException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Bütün repository'lerin ortak atası.
 *
 * Repository = "depo". Veritabanı kullanmadığımız için kayıtlar bellekte,
 * bir ArrayList içinde tutulur. Bu liste private'tır; dışarıdan kimse
 * listeye doğrudan dokunamaz, sadece aşağıdaki metotları kullanabilir.
 *
 * <T>: "Generic" tip. T yerine hangi sınıf yazılırsa depo o sınıfı saklar.
 *   KullaniciRepository extends TemelRepository<Kullanici> -> Kullanici saklar
 *   IcerikRepository    extends TemelRepository<Icerik>    -> Icerik saklar
 * Böylece ekle/bul/sil kodunu 3 kere değil, 1 kere yazmış oluruz.
 */
public abstract class TemelRepository<T> {

    private final List<T> kayitlar = new ArrayList<>();

    /** Bir kaydın id'sini döndürür. Her alt sınıf kendi tipine göre doldurur. */
    protected abstract int idGetir(T kayit);

    /** Hata mesajlarında kullanılacak kayıt adı. Örn: "Kullanıcı", "İçerik". */
    protected abstract String kayitTuru();

    /** Yeni kayıt ekler. Aynı id ile ikinci bir kayıt eklenemez. */
    public void ekle(T kayit) throws BosAlanException {
        if (kayit == null) {
            throw new BosAlanException(kayitTuru());
        }
        if (varMi(idGetir(kayit))) {
            throw new IllegalArgumentException(
                    kayitTuru() + " zaten kayıtlı (id: " + idGetir(kayit) + ").");
        }
        kayitlar.add(kayit);
    }

    /** Id ile kayıt bulur. Yoksa KayitBulunamadiException fırlatır. */
    public T bul(int id) throws KayitBulunamadiException {
        for (T kayit : kayitlar) {
            if (idGetir(kayit) == id) {
                return kayit;
            }
        }
        throw new KayitBulunamadiException(kayitTuru(), id);
    }

    public boolean varMi(int id) {
        for (T kayit : kayitlar) {
            if (idGetir(kayit) == id) {
                return true;
            }
        }
        return false;
    }

    /** Id ile kaydı siler. Yoksa KayitBulunamadiException fırlatır. */
    public void sil(int id) throws KayitBulunamadiException {
        T kayit = bul(id);
        kayitlar.remove(kayit);
    }

    /**
     * Tüm kayıtları döndürür.
     * Dışarıya listenin kendisi değil, DEĞİŞTİRİLEMEZ bir görünümü verilir.
     * Böylece kimse repository dışından liste.add(...) ya da liste.clear() yapamaz.
     */
    public List<T> tumunuGetir() {
        return Collections.unmodifiableList(kayitlar);
    }

    public int kayitSayisi() {
        return kayitlar.size();
    }
}
