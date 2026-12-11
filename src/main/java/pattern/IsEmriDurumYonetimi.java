package pattern;

// Паттерн State: управляет жизненным циклом заказ-наряда (İş Emri)
public class IsEmriDurumYonetimi {
    private IsEmriState mevcutDurum;

    public IsEmriDurumYonetimi(String baslangicDurumAdi) {
        this.mevcutDurum = durumNesnesiGetir(baslangicDurumAdi);
    }

    public void ilerlet() {
        this.mevcutDurum = mevcutDurum.sonrakiAsama();
    }

    public void iptalEt() {
        this.mevcutDurum = mevcutDurum.iptalEt();
    }

    public String getMevcutDurumAdi() {
        return mevcutDurum.getDurumAdi();
    }

    // Преобразует строку из БД в конкретный объект состояния
    public static IsEmriState durumNesnesiGetir(String durumAdi) {
        if (durumAdi == null) return new BekliyorState();
        switch (durumAdi) {
            case "Bekliyor":
                return new BekliyorState();
            case "İşleme Alındı":
                return new IslemeAlindiState();
            case "Bakım/Onarım Devam Ediyor":
                return new BakimDevamEdiyorState();
            case "Tamamlandı":
                return new TamamlandiState();
            case "Teslim Edildi":
                return new TeslimEdildiState();
            case "İptal Edildi":
                return new IptalEdildiState();
            default:
                return new BekliyorState();
        }
    }

    // --- Конкретные классы состояний ---

    static class BekliyorState implements IsEmriState {
        public String getDurumAdi() {
            return "Bekliyor";
        }

        public IsEmriState sonrakiAsama() {
            return new IslemeAlindiState();
        }

        public IsEmriState iptalEt() {
            return new IptalEdildiState();
        }
    }

    static class IslemeAlindiState implements IsEmriState {
        public String getDurumAdi() {
            return "İşleme Alındı";
        }

        public IsEmriState sonrakiAsama() {
            return new BakimDevamEdiyorState();
        }

        public IsEmriState iptalEt() {
            return new IptalEdildiState();
        }
    }

    static class BakimDevamEdiyorState implements IsEmriState {
        public String getDurumAdi() {
            return "Bakım/Onarım Devam Ediyor";
        }

        public IsEmriState sonrakiAsama() {
            return new TamamlandiState();
        }

        public IsEmriState iptalEt() {
            throw new IllegalStateException("Bakımı devam eden iş emri doğrudan iptal edilemez!");
        }
    }

    static class TamamlandiState implements IsEmriState {
        public String getDurumAdi() {
            return "Tamamlandı";
        }

        public IsEmriState sonrakiAsama() {
            return new TeslimEdildiState();
        }

        public IsEmriState iptalEt() {
            throw new IllegalStateException("Tamamlanmış iş emri iptal edilemez!");
        }
    }

    static class TeslimEdildiState implements IsEmriState {
        public String getDurumAdi() {
            return "Teslim Edildi";
        }

        public IsEmriState sonrakiAsama() {
            throw new IllegalStateException("Araç zaten teslim edildi, sonraki aşama yok!");
        }

        public IsEmriState iptalEt() {
            throw new IllegalStateException("Teslim edilmiş iş emri iptal edilemez!");
        }
    }

    static class IptalEdildiState implements IsEmriState {
        public String getDurumAdi() {
            return "İptal Edildi";
        }

        public IsEmriState sonrakiAsama() {
            throw new IllegalStateException("İptal edilmiş iş emri ilerletilemez!");
        }

        public IsEmriState iptalEt() {
            throw new IllegalStateException("İş emri zaten iptal edilmiş!");
        }
    }
}

