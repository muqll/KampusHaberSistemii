package repository;

import model.interaction.Yorum;

import java.util.ArrayList;
import java.util.List;

/**
 * Yorumları saklar. Bir içeriğe veya bir kullanıcıya ait yorumları listeler.
 */
public class YorumRepository extends TemelRepository<Yorum> {

    @Override
    protected int idGetir(Yorum yorum) {
        return yorum.getId();
    }

    @Override
    protected String kayitTuru() {
        return "Yorum";
    }

    public List<Yorum> icerigeGoreListele(int icerikId) {
        List<Yorum> sonuc = new ArrayList<>();
        for (Yorum y : tumunuGetir()) {
            if (y.getIcerikId() == icerikId) {
                sonuc.add(y);
            }
        }
        return sonuc;
    }

    public List<Yorum> kullaniciyaGoreListele(int kullaniciId) {
        List<Yorum> sonuc = new ArrayList<>();
        for (Yorum y : tumunuGetir()) {
            if (y.getKullaniciId() == kullaniciId) {
                sonuc.add(y);
            }
        }
        return sonuc;
    }

    /** Raporlar için: bir içeriğe kaç yorum yapılmış. */
    public int yorumSayisi(int icerikId) {
        return icerigeGoreListele(icerikId).size();
    }
}
