package repository;

import exception.BosAlanException;
import exception.KayitBulunamadiException;
import model.user.Kullanici;

import java.util.ArrayList;
import java.util.List;

/**
 * Kullanıcıları (Öğrenci, Akademisyen, KulüpBaşkanı, Editör, Admin) saklar.
 * Ortak ekle/bul/sil işlemleri TemelRepository'den miras alınır.
 */
public class KullaniciRepository extends TemelRepository<Kullanici> {

    @Override
    protected int idGetir(Kullanici kullanici) {
        return kullanici.getId();
    }

    @Override
    protected String kayitTuru() {
        return "Kullanıcı";
    }

    /**
     * OVERRIDING: Üst sınıftaki ekle() metoduna bir kural eklenir:
     * aynı e-posta ile iki kullanıcı olamaz. Kontrol geçerse asıl ekleme
     * işi super.ekle(...) ile üst sınıfa bırakılır.
     */
    @Override
    public void ekle(Kullanici kullanici) throws BosAlanException {
        if (kullanici != null && epostaKayitliMi(kullanici.getEposta())) {
            throw new IllegalArgumentException(
                    "Bu e-posta zaten kayıtlı: " + kullanici.getEposta());
        }
        super.ekle(kullanici);
    }

    /**
     * OVERLOADING: Üst sınıfta bul(int id) var. Burada aynı isimle
     * bul(String eposta) yazılır. Java hangisinin çağrılacağını
     * parametrenin tipine bakarak seçer.
     */
    public Kullanici bul(String eposta) throws BosAlanException, KayitBulunamadiException {
        if (eposta == null || eposta.isBlank()) {
            throw new BosAlanException("E-posta");
        }
        for (Kullanici k : tumunuGetir()) {
            if (k.getEposta().equalsIgnoreCase(eposta.trim())) {
                return k;
            }
        }
        throw new KayitBulunamadiException(kayitTuru(), eposta.trim());
    }

    public boolean epostaKayitliMi(String eposta) {
        for (Kullanici k : tumunuGetir()) {
            if (k.getEposta().equalsIgnoreCase(eposta)) {
                return true;
            }
        }
        return false;
    }

    /**
     * ÇOK BİÇİMLİLİK: Liste Kullanici tipinde ama içinde farklı alt türler var.
     * rolGetir() her nesnede kendi sınıfının versiyonuyla çalışır
     * ("Öğrenci", "Editör", ...).
     */
    public List<Kullanici> roleGoreListele(String rol) {
        List<Kullanici> sonuc = new ArrayList<>();
        for (Kullanici k : tumunuGetir()) {
            if (k.rolGetir().equalsIgnoreCase(rol)) {
                sonuc.add(k);
            }
        }
        return sonuc;
    }

    public List<Kullanici> aktifKullanicilar() {
        List<Kullanici> sonuc = new ArrayList<>();
        for (Kullanici k : tumunuGetir()) {
            if (k.isAktif()) {
                sonuc.add(k);
            }
        }
        return sonuc;
    }
}
