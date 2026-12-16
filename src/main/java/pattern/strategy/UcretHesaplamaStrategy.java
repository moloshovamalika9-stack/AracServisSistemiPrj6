package pattern.strategy;

public interface UcretHesaplamaStrategy {
    double hesapla(double tabanUcret);

    String getStratejiAdi();

    class StandartUcret implements UcretHesaplamaStrategy {
        public double hesapla(double tabanUcret) {
            return tabanUcret;
        }

        public String getStratejiAdi() {
            return "Standart Tarife";
        }
    }

    class IndirimliUcret implements UcretHesaplamaStrategy {
        public double hesapla(double tabanUcret) {
            return tabanUcret * 0.85;
        }

        public String getStratejiAdi() {
            return "Sadık Müşteri İndirimi (%15)";
        }
    }

    class GarantiUcret implements UcretHesaplamaStrategy {
        public double hesapla(double tabanUcret) {
            return 0.0;
        }

        public String getStratejiAdi() {
            return "Garanti Kapsamı (Ücretsiz)";
        }
    }
}

