package pattern.state;

public interface IsEmriState {
    String getDurumAdi();
    IsEmriState sonrakiAsama();
    IsEmriState iptalEt();
}
