package model.kullanici;

public class Yonetici extends Kullanici {
    public Yonetici(int id, String ad, String soyad, String email, String telefon, String sifre) {
        super(id, ad, soyad, email, telefon, sifre, "YONETICI");
    }

    @Override
    public String getYetkiBilgisi() {
        return "Yönetici Paneli: Personel ve servis türleri yönetimi yetkisi.";
    }
}
