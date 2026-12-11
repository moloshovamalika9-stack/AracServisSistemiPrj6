package pattern;

import model.IsEmri;

// Паттерн Builder: пошаговое создание сложного объекта IsEmri
public class IsEmriBuilder {
    private int id = 0;
    private int randevuId;
    private int personelId;
    private String yapilacakIslemler = "Genel Kontrol";
    private double toplamUcret = 0.0;
    private String durum = "Bekliyor";

    public IsEmriBuilder setId(int id) {
        this.id = id;
        return this;
    }

    public IsEmriBuilder setRandevuId(int randevuId) {
        this.randevuId = randevuId;
        return this;
    }

    public IsEmriBuilder setPersonelId(int personelId) {
        this.personelId = personelId;
        return this;
    }

    public IsEmriBuilder setYapilacakIslemler(String yapilacakIslemler) {
        this.yapilacakIslemler = yapilacakIslemler;
        return this;
    }

    public IsEmriBuilder setToplamUcret(double toplamUcret) {
        this.toplamUcret = toplamUcret;
        return this;
    }

    public IsEmriBuilder setDurum(String durum) {
        this.durum = durum;
        return this;
    }

    public IsEmri build() {
        return new IsEmri(id, randevuId, personelId, yapilacakIslemler, toplamUcret, durum);
    }
}

