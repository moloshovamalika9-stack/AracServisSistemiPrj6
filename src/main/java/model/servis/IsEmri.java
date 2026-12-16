package model.servis;

public class IsEmri extends ServisKaydi {
    private int randevuId;
    private int personelId;
    private double toplamUcret;
    private String plaka;
    private String personelAdSoyad;

    public IsEmri(int id, int randevuId, int personelId, String yapilacakIslemler, double toplamUcret, String durum) {
        super(id, yapilacakIslemler, durum);
        this.randevuId = randevuId;
        this.personelId = personelId;
        this.toplamUcret = toplamUcret;
    }

    @Override
    public String getOzetBilgi() {
        return "İş Emri #" + id + " | Ücret: " + toplamUcret + " TL | Durum: " + durum;
    }

    public int getRandevuId() {
        return randevuId;
    }

    public int getPersonelId() {
        return personelId;
    }

    public double getToplamUcret() {
        return toplamUcret;
    }

    public void setToplamUcret(double toplamUcret) {
        this.toplamUcret = toplamUcret;
    }

    public String getPlaka() {
        return plaka;
    }

    public void setPlaka(String plaka) {
        this.plaka = plaka;
    }

    public String getPersonelAdSoyad() {
        return personelAdSoyad;
    }

    public void setPersonelAdSoyad(String personelAdSoyad) {
        this.personelAdSoyad = personelAdSoyad;
    }

}
