package model;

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

    // Общий метод для всех наследников
    public String getTamAd() {
        return ad + " " + soyad;
    }

    // Абстрактный метод, который каждый наследник реализует по-своему
    public abstract String getYetkiBilgisi();

    // Геттеры и сеттеры
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getAd() { return ad; }
    public void setAd(String ad) { this.ad = ad; }
    public String getSoyad() { return soyad; }
    public void setSoyad(String soyad) { this.soyad = soyad; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getTelefon() { return telefon; }
    public void setTelefon(String telefon) { this.telefon = telefon; }
    public String getSifre() { return sifre; }
    public String getRol() { return rol; }

}
