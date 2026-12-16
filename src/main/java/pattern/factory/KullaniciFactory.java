package pattern.factory;
import model.kullanici.Kullanici;
import model.kullanici.Musteri;
import model.kullanici.ServisPersoneli;
import model.kullanici.Yonetici;

public class KullaniciFactory {
    public static Kullanici createKullanici(int id, String ad, String soyad, String email, String telefon, String sifre, String rol) {
        if (rol == null) {
            return null;
        }
        switch (rol.toUpperCase()) {
            case "MUSTERI":
                return new Musteri(id, ad, soyad, email, telefon, sifre);
            case "PERSONEL":
                return new ServisPersoneli(id, ad, soyad, email, telefon, sifre);
            case "YONETICI":
                return new Yonetici(id, ad, soyad, email, telefon, sifre);
            default:
                throw new IllegalArgumentException("Bilinmeyen kullanıcı rolü: " + rol);
        }
    }
}
