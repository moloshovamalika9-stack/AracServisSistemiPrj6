package model.servis;

public class Arac {
    private int id;
    private int musteriId;
    private String plaka;
    private String marka;
    private String model;
    private int yil;
    private int kilometre;

    public Arac(int id, int musteriId, String plaka, String marka, String model, int yil, int kilometre) {
        this.id = id;
        this.musteriId = musteriId;
        this.plaka = plaka;
        this.marka = marka;
        this.model = model;
        this.yil = yil;
        this.kilometre = kilometre;
    }

    public int getId() {
        return id;
    }

    public int getMusteriId() {
        return musteriId;
    }

    public String getPlaka() {
        return plaka;
    }

    public String getMarka() {
        return marka;
    }

    public String getModel() {
        return model;
    }

    public int getYil() {
        return yil;
    }

    public int getKilometre() {
        return kilometre;
    }
    @Override
    public String toString() {
        return plaka + " - " + marka + " " + model + " (" + yil + ")";
    }

}
