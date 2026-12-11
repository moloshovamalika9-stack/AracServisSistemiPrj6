package pattern;
import java.util.ArrayList;
import java.util.List;

// Паттерн Observer (Subject): хранит подписчиков и рассылает им уведомления
public class IsEmriBildirimYoneticisi {
    private static final List<DurumObserver> observers = new ArrayList<>();
    private static final List<String> bildirimGecmisi = new ArrayList<>();

    public static void aboneEkle(DurumObserver observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public static void durumDegistiBildir(int isEmriId, String plaka, String yeniDurum) {
        String mesaj = "Bildirim: [" + plaka + "] plakalı aracın İş Emri #" + isEmriId + " durumu '" + yeniDurum + "' olarak güncellendi.";
        bildirimGecmisi.add(mesaj);
        for (DurumObserver observer : observers) {
            observer.guncelle(isEmriId, plaka, yeniDurum);
        }
    }

    public static List<String> getBildirimGecmisi() {
        return bildirimGecmisi;
    }
}
