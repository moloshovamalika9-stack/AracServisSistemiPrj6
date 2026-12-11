package model;

public class Randevu extends ServisKaydi {
    private int musteriId;
    private int aracId;
    private int servisTuruId;
    private String tarih;
    // Дополнительные поля для удобного отображения в таблицах
    private String plaka;
    private String servisAdi;
    private String musteriAdSoyad;

    public Randevu(int id, int musteriId, int aracId, int servisTuruId, String tarih, String aciklama, String durum) {
        super(id, aciklama, durum);
        this.musteriId = musteriId;
        this.aracId = aracId;
        this.servisTuruId = servisTuruId;
        this.tarih = tarih;
    }

    @Override
    public String getOzetBilgi() {
        return "Randevu #" + id + " | Tarih: " + tarih + " | Durum: " + durum;
    }

    public int getMusteriId() {
        return musteriId;
    }

    public int getAracId() {
        return aracId;
    }

    public int getServisTuruId() {
        return servisTuruId;
    }

    public String getTarih() {
        return tarih;
    }

    public String getPlaka() {
        return plaka;
    }

    public void setPlaka(String plaka) {
        this.plaka = plaka;
    }

    public String getServisAdi() {
        return servisAdi;
    }

    public void setServisAdi(String servisAdi) {
        this.servisAdi = servisAdi;
    }

    public String getMusteriAdSoyad() {
        return musteriAdSoyad;
    }

    public void setMusteriAdSoyad(String musteriAdSoyad) {
        this.musteriAdSoyad = musteriAdSoyad;
    }

}
