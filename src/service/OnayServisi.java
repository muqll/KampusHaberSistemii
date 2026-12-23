package service;

import exception.KampusException;
import exception.YetkisizIslemException;
import interfaces.Bildirilebilir;
import model.content.AcilDuyuru;
import model.content.Icerik;
import model.user.Kullanici;
import repository.IcerikRepository;
import repository.KullaniciRepository;
import util.GirdiKontrol;

import java.util.ArrayList;
import java.util.List;

/**
 * Editör onayı iş akışı: onay bekleyen içerikler listelenir, onaylanır veya reddedilir.
 * Sonuç, içerik sahibine tüm bildirim kanallarından (e-posta, uygulama) iletilir.
 * Acil duyurular onaylandığında tüm kullanıcılara bildirim gider.
 */
public class OnayServisi {

    private final IcerikRepository icerikRepository;
    private final KullaniciRepository kullaniciRepository;
    private final List<Bildirilebilir> bildirimKanallari;

    public OnayServisi(IcerikRepository icerikRepository, KullaniciRepository kullaniciRepository,
                       List<Bildirilebilir> bildirimKanallari) {
        this.icerikRepository = icerikRepository;
        this.kullaniciRepository = kullaniciRepository;
        this.bildirimKanallari = new ArrayList<>(bildirimKanallari);
    }

    public List<Icerik> onayBekleyenler() {
        List<Icerik> sonuc = new ArrayList<>();
        for (Icerik icerik : icerikRepository.tumunuGetir()) {
            if (icerik.onayBekliyorMu()) {
                sonuc.add(icerik);
            }
        }
        return sonuc;
    }

    public void onayla(Kullanici onaylayan, int icerikId) throws KampusException {
        Icerik icerik = onayOncesiKontrol(onaylayan, icerikId);
        icerik.yayinla();

        bildir(icerik.getYazar(), "\"" + icerik.getBaslik() + "\" başlıklı içeriğiniz onaylandı ve yayınlandı.");

        // Acil duyurular herkese anında iletilir.
        if (icerik instanceof AcilDuyuru) {
            for (Kullanici kullanici : kullaniciRepository.tumunuGetir()) {
                if (kullanici.getId() != icerik.getYazar().getId()) {
                    bildir(kullanici, "ACİL DUYURU: " + icerik.getBaslik());
                }
            }
        }
    }

    public void reddet(Kullanici onaylayan, int icerikId, String gerekce) throws KampusException {
        GirdiKontrol.bosKontrol(gerekce, "Red gerekçesi");
        Icerik icerik = onayOncesiKontrol(onaylayan, icerikId);
        icerik.reddet();
        bildir(icerik.getYazar(), "\"" + icerik.getBaslik() + "\" başlıklı içeriğiniz reddedildi. Gerekçe: "
                + gerekce.trim());
    }

    private Icerik onayOncesiKontrol(Kullanici onaylayan, int icerikId) throws KampusException {
        if (onaylayan == null) {
            throw new YetkisizIslemException("Bu işlem için önce giriş yapmalısınız.");
        }
        // Polimorfizm: yalnızca Editor ve Admin sınıfları true döndürür.
        if (!onaylayan.onayVerebilirMi()) {
            throw new YetkisizIslemException(onaylayan.getRol() + " rolündeki kullanıcılar içerik onaylayamaz.");
        }
        Icerik icerik = icerikRepository.bulIdIle(icerikId);
        if (!icerik.onayBekliyorMu()) {
            throw new KampusException(icerikId + " numaralı içerik onay beklemiyor.");
        }
        return icerik;
    }

    private void bildir(Kullanici alici, String mesaj) {
        for (Bildirilebilir kanal : bildirimKanallari) {
            kanal.bildirimGonder(alici, mesaj);
        }
    }
}
