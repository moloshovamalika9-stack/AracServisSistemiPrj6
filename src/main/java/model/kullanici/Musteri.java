package model.kullanici;

public class Musteri extends Kullanici {
    public Musteri(int id, String ad, String soyad, String email, String telefon, String sifre) {
        super(id, ad, soyad, email, telefon, sifre, "MUSTERI");
    }

    @Override
    public String getYetkiBilgisi() {
        return "Müşteri Paneli: Araç ekleme ve servis randevusu alma yetkisi.";
    }
}
