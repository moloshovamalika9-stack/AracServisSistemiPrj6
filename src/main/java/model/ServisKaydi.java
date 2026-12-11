package model;

// 2-й Abstract Class: общий предок для Randevu и IsEmri
public abstract class ServisKaydi {
    protected int id;
    protected String aciklama;
    protected String durum;

    public ServisKaydi(int id, String aciklama, String durum) {
        this.id = id;
        this.aciklama = aciklama;
        this.durum = durum;
    }

    // Абстрактный метод для вывода краткой сводки
    public abstract String getOzetBilgi();

    public int getId() {
        return id;
    }

    public String getAciklama() {
        return aciklama;
    }

    public void setAciklama(String aciklama) {
        this.aciklama = aciklama;
    }

    public String getDurum() {
        return durum;
    }

    public void setDurum(String durum) {
        this.durum = durum;
    }

}
