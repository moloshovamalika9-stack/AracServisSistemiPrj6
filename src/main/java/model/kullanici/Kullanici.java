package model.kullanici;

public abstract class Kullanici {
    protected int id;
    protected String ad;
    protected String soyad;
    protected String email;
    protected String telefon;
    protected String sifre;
    protected String rol;

    public Kullanici(int id, String ad, String soyad, String email, String telefon, String sifre, String rol) {
        this.id = id;
        this.ad = ad;
        this.soyad = soyad;
        this.email = email;
        this.telefon = telefon;
        this.sifre = sifre;
        this.rol = rol;
    }

    public String getTamAd() {
        return ad + " " + soyad;
    }

    public abstract String getYetkiBilgisi();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getAd() {
        return ad;
    }

    public void setAd(String ad) {
        this.ad = ad;
    }

    public String getSoyad() {
        return soyad;
    }

    public void setSoyad(String soyad) {
        this.soyad = soyad;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefon() {
        return telefon;
    }

    public void setTelefon(String telefon) {
        this.telefon = telefon;
    }

    public String getSifre() {
        return sifre;
    }

    public String getRol() {
        return rol;
    }

}
