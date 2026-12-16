package dao;

import db.DatabaseConnection;
import model.kullanici.Kullanici;
import model.servis.Arac;
import model.servis.IsEmri;
import model.servis.Randevu;
import pattern.builder.IsEmriBuilder;
import pattern.factory.KullaniciFactory;
import pattern.observer.IsEmriBildirimYoneticisi;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServisDAO {
    private final Connection conn = DatabaseConnection.getInstance().getConnection();

    public Kullanici girisYap(String email, String sifre) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM kullanicilar WHERE email=? AND sifre=?")) {
            ps.setString(1, email);
            ps.setString(2, sifre);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return KullaniciFactory.createKullanici(rs.getInt("id"), rs.getString("ad"),
                        rs.getString("soyad"), rs.getString("email"), rs.getString("telefon"),
                        rs.getString("sifre"), rs.getString("rol"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean kullaniciKaydet(String ad, String soyad, String email, String tel, String sifre, String rol) {
        String sql = "INSERT INTO kullanicilar (ad, soyad, email, telefon, sifre, rol) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ad);
            ps.setString(2, soyad);
            ps.setString(3, email);
            ps.setString(4, tel);
            ps.setString(5, sifre);
            ps.setString(6, rol);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean profilGuncelle(int id, String ad, String soyad, String email, String tel) {
        String sql = "UPDATE kullanicilar SET ad=?, soyad=?, email=?, telefon=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ad);
            ps.setString(2, soyad);
            ps.setString(3, email);
            ps.setString(4, tel);
            ps.setInt(5, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public List<Kullanici> kullanicilariGetirByRol(String rol, String ara) {
        List<Kullanici> list = new ArrayList<>();
        String sql = "SELECT * FROM kullanicilar WHERE rol=? AND (LOWER(ad) LIKE ? OR LOWER(soyad) LIKE ? OR telefon LIKE ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rol);
            String q = "%" + ara.toLowerCase() + "%";
            ps.setString(2, q);
            ps.setString(3, q);
            ps.setString(4, q);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(KullaniciFactory.createKullanici(rs.getInt("id"), rs.getString("ad"),
                        rs.getString("soyad"), rs.getString("email"), rs.getString("telefon"),
                        rs.getString("sifre"), rs.getString("rol")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean aracEkle(int mId, String plaka, String marka, String model, int yil, int km) {
        String sql = "INSERT INTO araclar (musteri_id, plaka, marka, model, yil, kilometre) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, mId);
            ps.setString(2, plaka.toUpperCase());
            ps.setString(3, marka);
            ps.setString(4, model);
            ps.setInt(5, yil);
            ps.setInt(6, km);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean aracGuncelle(int id, String plaka, String marka, String model, int yil, int km) {
        String sql = "UPDATE araclar SET plaka=?, marka=?, model=?, yil=?, kilometre=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, plaka.toUpperCase());
            ps.setString(2, marka);
            ps.setString(3, model);
            ps.setInt(4, yil);
            ps.setInt(5, km);
            ps.setInt(6, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public List<Arac> musteriAraclariniGetir(int mId) {
        List<Arac> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM araclar WHERE musteri_id=?")) {
            ps.setInt(1, mId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Arac(rs.getInt("id"), rs.getInt("musteri_id"), rs.getString("plaka"),
                        rs.getString("marka"), rs.getString("model"), rs.getInt("yil"), rs.getInt("kilometre")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Arac> tumAraclariAra(String plaka) {
        List<Arac> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM araclar WHERE LOWER(plaka) LIKE ?")) {
            ps.setString(1, "%" + plaka.toLowerCase() + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Arac(rs.getInt("id"), rs.getInt("musteri_id"), rs.getString("plaka"),
                        rs.getString("marka"), rs.getString("model"), rs.getInt("yil"), rs.getInt("kilometre")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<String[]> servisTurleriniGetir() {
        List<String[]> list = new ArrayList<>();
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery("SELECT * FROM servis_turleri ORDER BY id")) {
            while (rs.next()) {
                list.add(new String[]{String.valueOf(rs.getInt("id")), rs.getString("ad"), String.valueOf(rs.getDouble("tahmini_ucret"))});
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean servisTuruEkle(String ad, double ucret) {
        try (PreparedStatement ps = conn.prepareStatement("INSERT INTO servis_turleri (ad, tahmini_ucret) VALUES (?,?)")) {
            ps.setString(1, ad);
            ps.setDouble(2, ucret);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public String randevuOlustur(int mId, int aId, int sId, String tarih, String aciklama) {
        try {
            PreparedStatement p1 = conn.prepareStatement("SELECT COUNT(*) FROM randevular WHERE arac_id=? AND tarih=? AND durum!='IPTAL'");
            p1.setInt(1, aId);
            p1.setString(2, tarih);
            ResultSet r1 = p1.executeQuery();
            if (r1.next() && r1.getInt(1) > 0) return "HATA: Bu araç için bu saatte randevu var!";

            PreparedStatement p2 = conn.prepareStatement("SELECT COUNT(*) FROM randevular WHERE tarih=? AND durum!='IPTAL'");
            p2.setString(1, tarih);
            ResultSet r2 = p2.executeQuery();
            if (r2.next() && r2.getInt(1) >= 3) return "HATA: Servis kapasitesi dolu (Maks 3)!";

            PreparedStatement ps = conn.prepareStatement("INSERT INTO randevular (musteri_id, arac_id, servis_turu_id, tarih, aciklama, durum) VALUES (?,?,?,?,?,'BEKLIYOR')");
            ps.setInt(1, mId);
            ps.setInt(2, aId);
            ps.setInt(3, sId);
            ps.setString(4, tarih);
            ps.setString(5, aciklama);
            ps.executeUpdate();
            return "OK";
        } catch (SQLException e) {
            return "Hata: " + e.getMessage();
        }
    }

    public List<Randevu> randevulariGetir(Integer mId) {
        List<Randevu> list = new ArrayList<>();
        String sql = "SELECT r.*, a.plaka, s.ad AS sad, (k.ad||' '||k.soyad) AS mad FROM randevular r " +
                "JOIN araclar a ON r.arac_id=a.id JOIN servis_turleri s ON r.servis_turu_id=s.id JOIN kullanicilar k ON r.musteri_id=k.id " +
                (mId != null ? "WHERE r.musteri_id=? " : "") + "ORDER BY r.id DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (mId != null) ps.setInt(1, mId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Randevu r = new Randevu(rs.getInt("id"), rs.getInt("musteri_id"), rs.getInt("arac_id"),
                        rs.getInt("servis_turu_id"), rs.getString("tarih"), rs.getString("aciklama"), rs.getString("durum"));
                r.setPlaka(rs.getString("plaka"));
                r.setServisAdi(rs.getString("sad"));
                r.setMusteriAdSoyad(rs.getString("mad"));
                list.add(r);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean randevuDurumGuncelle(int id, String durum) {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE randevular SET durum=? WHERE id=?")) {
            ps.setString(1, durum);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean isEmriOlustur(IsEmri ie) {
        String sql = "INSERT INTO is_emirleri (randevu_id, personel_id, yapilacak_islemler, toplam_ucret, durum) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ie.getRandevuId());
            ps.setInt(2, ie.getPersonelId());
            ps.setString(3, ie.getAciklama());
            ps.setDouble(4, ie.getToplamUcret());
            ps.setString(5, ie.getDurum());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public List<IsEmri> isEmirleriniGetir(Integer mId) {
        List<IsEmri> list = new ArrayList<>();
        String sql = "SELECT ie.*, a.plaka, (k.ad||' '||k.soyad) AS pad FROM is_emirleri ie " +
                "JOIN randevular r ON ie.randevu_id=r.id JOIN araclar a ON r.arac_id=a.id LEFT JOIN kullanicilar k ON ie.personel_id=k.id " +
                (mId != null ? "WHERE r.musteri_id=? " : "") + "ORDER BY ie.id DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (mId != null) ps.setInt(1, mId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                IsEmri ie = new IsEmriBuilder().setId(rs.getInt("id")).setRandevuId(rs.getInt("randevu_id"))
                        .setPersonelId(rs.getInt("personel_id")).setYapilacakIslemler(rs.getString("yapilacak_islemler"))
                        .setToplamUcret(rs.getDouble("toplam_ucret")).setDurum(rs.getString("durum")).build();
                ie.setPlaka(rs.getString("plaka"));
                ie.setPersonelAdSoyad(rs.getString("pad"));
                list.add(ie);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean isEmriGuncelle(int id, String plaka, String durum, double ucret) {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE is_emirleri SET durum=?, toplam_ucret=? WHERE id=?")) {
            ps.setString(1, durum);
            ps.setDouble(2, ucret);
            ps.setInt(3, id);
            if (ps.executeUpdate() > 0) {
                IsEmriBildirimYoneticisi.durumDegistiBildir(id, plaka, durum);
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}

