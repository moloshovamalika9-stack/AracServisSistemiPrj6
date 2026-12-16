# PRJ-6: Araç Servis ve Bakım Yönetim Sistemi

**Ders:** Yazılım Mimarisi ve Tasarımı (3. Sınıf Dönem Projesi)  
**Üniversite:** Kırklareli Üniversitesi - Yazılım Mühendisliği

---

## 1. Proje Hakkında
Bu projede araç servislerinin randevu ve bakım süreçlerini takip edebileceği masaüstü bir uygulama geliştirdik. Müşteriler sisteme araçlarını ekleyip servis randevusu alabiliyor, servis personeli gelen randevuları onaylayıp iş emri açabiliyor, yönetici ise personel ve servis türlerini yönetebiliyor.

## 2. Kullandığımız Teknolojiler ve Paket Yapısı
* **Dil:** Java (JDK 17)
* **Arayüz:** Java Swing
* **Veritabanı:** PostgreSQL (JDBC)
* **Proje Yapısı:** Maven


Kodların karışmaması için projeyi 5 temel pakete ayırdık:
* `db`: Veritabanı bağlantı sınıfı (`DatabaseConnection`)
* `model`: Kullanıcı, araç, randevu ve iş emri sınıfları
* `pattern`: Projede kullandığımız tasarım desenleri
* `dao`: SQL sorguları ve veritabanı işlemleri (`ServisDAO`)
* `ui`: Kullanıcı arayüzü ekranları (Swing formları)

## 3. Kullanıcı Rolleri
* **Müşteri (`MUSTERI`):** Kayıt olma, giriş yapma, profil güncelleme, araç ekleme, randevu oluşturma/iptal etme ve kendi iş emirlerinin durumunu görme.
* **Servis Personeli (`PERSONEL`):** Müşteri ve araç arama, randevuları onaylama veya iptal etme, iş emri oluşturma, bakım aşamalarını ilerletme ve ücret hesaplama.
* **Yönetici (`YONETICI`):** Yeni servis personeli ekleme, servis türlerini ve ücretlerini belirleme, sistemdeki toplam sayıları görme.

## 4. Abstract Class Kullanımı
Kod tekrarını azaltmak için 2 adet abstract class oluşturduk:
1. **`Kullanici` (`model.kullanici.Kullanici`):** `Musteri`, `ServisPersoneli` ve `Yonetici` sınıflarının ortak bilgilerini (`ad`, `soyad`, `email`, `rol`) tutar. `getYetkiBilgisi()` metodunu her rol kendi yetkisine göre override eder.
2. **`ServisKaydi` (`model.servis.ServisKaydi`):** `Randevu` ve `IsEmri` sınıflarının ortak alanlarını (`id`, `aciklama`, `durum`) birleştirir ve `getOzetBilgi()` metodunu tanımlar.

## 5. Kullandığımız Tasarım Desenleri (Design Patterns)
Projede toplam 6 tane tasarım deseni kullandık:

1. **Singleton (`DatabaseConnection`):** Veritabanı bağlantısının her seferinde yeniden açılmaması ve tek bir bağlantı üzerinden çalışması için kullandık.
2. **Factory (`KullaniciFactory`):** Kullanıcı giriş yaptığında veritabanından gelen `rol` bilgisine göre `Musteri`, `ServisPersoneli` veya `Yonetici` nesnesini otomatik oluşturmak için kullandık.
3. **State (`IsEmriState`, `IsEmriDurumYonetimi`):** İş emrinin durum geçişlerini (`Bekliyor` -> `İşleme Alındı` -> `Bakım/Onarım Devam Ediyor` -> `Tamamlandı` -> `Teslim Edildi` / `İptal Edildi`) kontrol etmek için kullandık. Örneğin tamamlanmış veya teslim edilmiş bir iş emrinin yanlışlıkla iptal edilmesini engelliyor.
4. **Observer (`DurumObserver`, `IsEmriBildirimYoneticisi`):** Personel iş emrinin durumunu güncellediğinde müşteri ve personel ekranlarının otomatik olarak güncellenip bilgi vermesi için kullandık.
5. **Strategy (`UcretHesaplamaStrategy`):** İş emri ücretini hesaplarken standart tarife, %15 sadık müşteri indirimi veya garanti (ücretsiz) seçeneklerini kolayca uygulayabilmek için kullandık.
6. **Builder (`IsEmriBuilder`):** Birden fazla alanı olan `IsEmri` nesnesini adım adım ve daha okunaklı oluşturmak için kullandık.

## 6. UML Diyagramları

### Use-Case Diyagramı
```mermaid
flowchart LR
    M((Müşteri))
    P((Servis Personeli))
    Y((Yönetici))

    subgraph Sistem [Araç Servis Sistemi]
        UC1([Kayıt Ol / Giriş Yap])
        UC2([Profil Güncelle])
        UC3([Araç Ekle / Listele])
        UC4([Randevu Al / İptal Et])
        UC5([İş Emri Durumu Gör])
        UC6([Müşteri ve Araç Ara])
        UC7([Randevu Onayla / İptal Et])
        UC8([İş Emri Yönet ve Ücret Hesapla])
        UC9([Personel Ekle])
        UC10([Servis Türü Ekle])
    end

    M --> UC1
    M --> UC2
    M --> UC3
    M --> UC4
    M --> UC5

    P --> UC1
    P --> UC6
    P --> UC7
    P --> UC8

    Y --> UC1
    Y --> UC9
    Y --> UC10
```

### ER Diyagramı
```mermaid
erDiagram
    KULLANICILAR ||--o{ ARACLAR : "sahiptir"
    KULLANICILAR ||--o{ RANDEVULAR : "oluşturur"
    ARACLAR ||--o{ RANDEVULAR : "için"
    SERVIS_TURLERI ||--o{ RANDEVULAR : "seçilir"
    RANDEVULAR ||--o| IS_EMIRLERI : "iş emrine dönüşür"
    KULLANICILAR ||--o{ IS_EMIRLERI : "ilgilenir"

    KULLANICILAR {
        int id PK
        string ad
        string soyad
        string email
        string telefon
        string sifre
        string rol
    }
    ARACLAR {
        int id PK
        int musteri_id FK
        string plaka
        string marka
        string model
        int yil
        int kilometre
    }
    SERVIS_TURLERI {
        int id PK
        string ad
        double tahmini_ucret
    }
    RANDEVULAR {
        int id PK
        int musteri_id FK
        int arac_id FK
        int servis_turu_id FK
        string tarih
        string aciklama
        string durum
    }
    IS_EMIRLERI {
        int id PK
        int randevu_id FK
        int personel_id FK
        string yapilacak_islemler
        double toplam_ucret
        string durum
    }
```

### Class Diyagramı
```mermaid
classDiagram
    class Kullanici {
        <<abstract>>
        #int id
        #String ad
        #String soyad
        #String email
        #String rol
        +getTamAd() String
        +getYetkiBilgisi()* String
    }
    class Musteri {
        +getYetkiBilgisi() String
    }
    class ServisPersoneli {
        +getYetkiBilgisi() String
    }
    class Yonetici {
        +getYetkiBilgisi() String
    }
    Kullanici <|-- Musteri
    Kullanici <|-- ServisPersoneli
    Kullanici <|-- Yonetici

    class ServisKaydi {
        <<abstract>>
        #int id
        #String aciklama
        #String durum
        +getOzetBilgi()* String
    }
    class Randevu {
        -int musteriId
        -int aracId
        -String tarih
        +getOzetBilgisi() String
    }
    class IsEmri {
        -int randevuId
        -int personelId
        -double toplamUcret
        +getOzetBilgisi() String
    }
    ServisKaydi <|-- Randevu
    ServisKaydi <|-- IsEmri

    class KullaniciFactory {
        +createKullanici(...) Kullanici
    }
    KullaniciFactory ..> Kullanici

    class IsEmriDurumYonetimi {
        -IsEmriState mevcutDurum
        +ilerlet() void
        +iptalEt() void
    }
    class IsEmriState {
        <<interface>>
        +getDurumAdi() String
        +sonrakiAsama() IsEmriState
        +iptalEt() IsEmriState
    }
    IsEmriDurumYonetimi o-- IsEmriState
```

### Sequence Diyagramı (Randevu Onaylama ve İş Emri Süreci)
```mermaid
sequenceDiagram
    actor Personel
    participant PersonelFrame
    participant ServisDAO
    participant IsEmriBuilder
    participant DatabaseConnection
    participant IsEmriBildirimYoneticisi

    Personel->>PersonelFrame: Randevuyu Onayla butonuna basar
    PersonelFrame->>ServisDAO: randevuDurumGuncelle(id, "ONAYLANDI")
    ServisDAO->>DatabaseConnection: getInstance().getConnection()
    DatabaseConnection-->>ServisDAO: Connection
    PersonelFrame->>IsEmriBuilder: setRandevuId().setPersonelId().build()
    IsEmriBuilder-->>PersonelFrame: IsEmri nesnesi
    PersonelFrame->>ServisDAO: isEmriOlustur(yeniIsEmri)
    ServisDAO-->>PersonelFrame: true
    Personel->>PersonelFrame: Sonraki Aşamaya Geçir (State) basar
    PersonelFrame->>ServisDAO: isEmriGuncelle(id, plaka, yeniDurum, ucret)
    ServisDAO->>IsEmriBildirimYoneticisi: durumDegistiBildir(id, plaka, yeniDurum)
    IsEmriBildirimYoneticisi-->>PersonelFrame: guncelle() (Observer bildirimi)
```

## 7. Nasıl Çalıştırılır?
1. PostgreSQL'de `arac_servis_db` adında boş bir veritabanı oluşturun ve `database.sql` dosyasını çalıştırın.
2. `db/DatabaseConnection.java` içindeki `PASSWORD` kısmına kendi PostgreSQL şifrenizi yazın.
3. Projeyi IntelliJ IDEA ile açıp Maven bağımlılıklarını yükleyin ve `Main.java` dosyasını çalıştırın.

**Hazır Test Hesapları (Şifre hepsinde `1234`):**
* **Yönetici:** `admin@mail.com`
* **Personel:** `personel@mail.com`
* **Müşteri:** `musteri@mail.com`

## 8. Proje Ekibi
* **Üye 1:** Malika Moloshova - [Github](https://github.com/moloshovamalika9-stack)
* **Üye 2:** Samatov Melis -[Github](https://github.com/mel1ssamatov444-tech)
