package model.servis;

public abstract class ServisKaydi {
    protected int id;
    protected String aciklama;
    protected String durum;

    public ServisKaydi(int id, String aciklama, String durum) {
        this.id = id;
        this.aciklama = aciklama;
        this.durum = durum;
    }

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
