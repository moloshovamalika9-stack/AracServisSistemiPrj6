package pattern;

// Паттерн Strategy: разные алгоритмы расчета стоимости обслуживания
public interface UcretHesaplamaStrategy {
    double hesapla(double tabanUcret);

    String getStratejiAdi();

    // 1. Стандартная цена (без скидок)
    class StandartUcret implements UcretHesaplamaStrategy {
        public double hesapla(double tabanUcret) {
            return tabanUcret;
        }

        public String getStratejiAdi() {
            return "Standart Tarife";
        }
    }

    // 2. Скидка 15%
    class IndirimliUcret implements UcretHesaplamaStrategy {
        public double hesapla(double tabanUcret) {
            return tabanUcret * 0.85;
        }

        public String getStratejiAdi() {
            return "Sadık Müşteri İndirimi (%15)";
        }
    }

    // 3. По гарантии (0 TL)
    class GarantiUcret implements UcretHesaplamaStrategy {
        public double hesapla(double tabanUcret) {
            return 0.0;
        }

        public String getStratejiAdi() {
            return "Garanti Kapsamı (Ücretsiz)";
        }
    }
}

