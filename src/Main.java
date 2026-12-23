import interfaces.Bildirilebilir;
import model.interaction.*;

public class Main {
    public static void main(String[] args) {
        Yorum yorum = new Yorum(1, 101, 201, "Harika bir kampüs etkinliği!");
        Begeni begeni = new Begeni(1, 101, 201);
        KaydedilenIcerik favori = new KaydedilenIcerik(1, 101, 201);

        Bildirilebilir email = new EmailBildirimi(1, "Yeni duyuru yayınlandı.", "ogrenci@topkapi.edu.tr");
        Bildirilebilir uygulama = new UygulamaBildirimi(2, "Yorumunuza yanıt geldi.", 101);

        System.out.println("Yorum: " + yorum.getMetin());
        System.out.println("Beğeni Kullanıcı ID: " + begeni.getKullaniciId());
        System.out.println("Kayıtlı İçerik ID: " + favori.getIcerikId());

        email.bildir("Yeni kampüs haberi yayında!");
        uygulama.bildir("Etkinlik hatırlatması.");
    }
}