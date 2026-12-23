package model.content;

public class Fakulte{

    private int id;
    private String ad;
    private String kod;

public Fakulte(int id, String ad, String kod){
    this.id = id;
    setAd(ad);
    setKod(kod);
}    

public int getId(){
    return id;
}

public String getAd(){
    return ad;
}

public void setAd(String ad){
    if (ad == null || ad.isBlank()){
        throw new IllegalArgumentException("Fakülte adı boş olamaz.");
    }
    this.ad = ad.trim();
}

public String getKod(){
    return kod;
}

public void setKod(String kod){
    if (kod == null || kod.isBlank()){
        throw new IllegalArgumentException("Fakülte kodu boş olamaz.");
    }
    this.kod = kod.trim().toUpperCase();
}

@Override
public String toString(){
    return ad + " (" + kod + ")";
}
}
