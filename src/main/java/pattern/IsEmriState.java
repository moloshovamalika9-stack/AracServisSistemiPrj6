package pattern;
// Интерфейс состояния для паттерна State
public interface IsEmriState {
    String getDurumAdi();
    IsEmriState sonrakiAsama(); // Переход на следующий логический этап
    IsEmriState iptalEt(); // Попытка отменить заказ-наряд
}
