package model.kullanici;

public class ServisPersoneli extends Kullanici {
    public ServisPersoneli(int id, String ad, String soyad, String email, String telefon, String sifre) {
        super(id, ad, soyad, email, telefon, sifre, "PERSONEL");
    }

    @Override
    public String getYetkiBilgisi() {
        return "Servis Personeli Paneli: Randevu onaylama ve iş emri yönetme yetkisi.";
    }
}
