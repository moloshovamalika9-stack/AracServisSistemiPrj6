# PRJ-6: Araç Servis ve Bakım Yönetim Sistemi

**Kırklareli Üniversitesi - Mühendislik Fakültesi - Yazılım Mühendisliği Bölümü**  
**Ders:** Yazılım Mimarisi ve Tasarımı (Dönem Projesi)

---

## 1. Proje Amacı ve Kapsamı
Bu proje, müşterilerin araçlarını sisteme kaydedip servis randevusu oluşturabildiği; servis personelinin müşteri, araç, randevu ve iş emri süreçlerini yönetebildiği; yöneticilerin ise personel ve servis türlerini yapılandırabildiği masaüstü tabanlı bir **Araç Servis ve Bakım Yönetim Sistemi** uygulamasıdır.

## 2. Kullanılan Teknolojiler ve Mimari
* **Programlama Dili:** Java (JDK 17+)
* **Kullanıcı Arayüzü (GUI):** Java Swing
* **Veritabanı:** PostgreSQL (JDBC)
* **Bağımlılık Yönetimi:** Apache Maven
* **Mimari Yaklaşım:** Katmanlı Mimari (`model`, `db`, `dao`, `pattern`, `ui`)

## 3. Kullanıcı Rolleri ve Yetkiler
1. **Müşteri (`MUSTERI`):** Sisteme kayıt olma, giriş yapma, profil güncelleme, araç ekleme/listeleme, servis randevusu alma, bekleyen randevuları iptal etme, iş emri durumlarını ve bakım geçmişini takip etme.
2. **Servis Personeli (`PERSONEL`):** Müşteri ve araç arama, randevuları onaylama/iptal etme, randevular için iş emri oluşturma, iş emri aşamalarını ilerletme ve tarife stratejisine göre ücret hesaplama.
3. **Yönetici (`YONETICI`):** Servis personeli ekleme/listeleme, servis türleri ve tahmini ücretleri tanımlama, genel sistem özetini görüntüleme.

## 4. Kullanılan Tasarım Desenleri (Design Patterns)
Projede toplam **6 farklı tasarım deseni** amacına uygun olarak uygulanmıştır:

1. **Singleton (`db.DatabaseConnection`):** Veritabanı bağlantısının uygulama boyunca tek bir örnek (instance) üzerinden yönetilmesini sağlar. Gereksiz bağlantı maliyetini önler.
2. **Factory (`pattern.KullaniciFactory`):** Giriş ve listeleme işlemlerinde kullanıcı rolüne (`MUSTERI`, `PERSONEL`, `YONETICI`) göre uygun alt sınıf nesnesinin (`Musteri`, `ServisPersoneli`, `Yonetici`) oluşturulmasını kapsüller.
3. **State (`pattern.IsEmriState`, `pattern.IsEmriDurumYonetimi`):** İş emrinin yaşam döngüsünü (`Bekliyor` -> `İşleme Alındı` -> `Bakım/Onarım Devam Ediyor` -> `Tamamlandı` -> `Teslim Edildi` / `İptal Edildi`) yönetir. Hatalı veya sırasız durum geçişlerini (örneğin teslim edilmiş iş emrinin iptal edilmesini) engeller.
4. **Observer (`pattern.DurumObserver`, `pattern.IsEmriBildirimYoneticisi`):** İş emri durumu güncellendiğinde abone olan arayüz bileşenlerini (`MusteriFrame`, `PersonelFrame`) otomatik olarak bilgilendirir.
5. **Strategy (`pattern.UcretHesaplamaStrategy`):** İş emri ücretinin farklı tarifelere (`StandartUcret`, `IndirimliUcret`, `GarantiUcret`) göre dinamik olarak hesaplanmasını sağlar.
6. **Builder (`pattern.IsEmriBuilder`):** Çok parametreli `IsEmri` nesnelerinin adım adım, okunabilir ve güvenli bir şekilde oluşturulmasını sağlar.

## 5. Abstract Class Yapısı
* **`model.Kullanici`:** Tüm kullanıcı rollerinin ortak özelliklerini (`id`, `ad`, `soyad`, `email`, `telefon`, `sifre`, `rol`) ve `getYetkiBilgisi()` soyut metodunu tanımlar. Alt sınıfları: `Musteri`, `ServisPersoneli`, `Yonetici`.
* **`model.ServisKaydi`:** Randevu ve iş emri kayıtlarının ortak özelliklerini (`id`, `aciklama`, `durum`) ve `getOzetBilgi()` soyut metodunu tanımlar. Alt sınıfları: `Randevu`, `IsEmri`.

## 6. UML Diyagramları

### 6.1. Use-Case Diagram
```mermaid
flowchart LR
    M((Müşteri))
    P((Servis Personeli))
    Y((Yönetici))

    subgraph Sistem [Araç Servis ve Bakım Yönetim Sistemi]
        UC1([Kayıt Ol / Giriş Yap])
        UC2([Profil Güncelle])
        UC3([Araç Ekle / Listele])
        UC4([Randevu Oluştur / İptal Et])
        UC5([İş Emri ve Geçmiş Görüntüle])
        UC6([Müşteri ve Araç Ara])
        UC7([Randevu Onayla / İptal Et])
        UC8([İş Emri Oluştur ve Durum Güncelle])
        UC9([Ücret Hesapla])
        UC10([Personel Ekle / Listele])
        UC11([Servis Türü Tanımla])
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
    P --> UC9

    Y --> UC1
    Y --> UC10
    Y --> UC11
```

### 6.2. ER Diagram
```mermaid
erDiagram
    KULLANICILAR ||--o{ ARACLAR : "sahip olur"
    KULLANICILAR ||--o{ RANDEVULAR : "oluşturur"
    ARACLAR ||--o{ RANDEVULAR : "için alınır"
    SERVIS_TURULERI ||--o{ RANDEVULAR : "kapsar"
    RANDEVULAR ||--o| IS_EMIRLERI : "dönüşür"
    KULLANICILAR ||--o{ IS_EMIRLERI : "atanır (personel)"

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
    SERVIS_TURULERI {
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

### 6.3. Class Diagram (Abstract Classes & Patterns)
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
    KullaniciFactory ..> Kullanici : creates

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

### 6.4. Sequence Diagram (Randevu Onaylama ve İş Emri Oluşturma Akışı)
```mermaid
sequenceDiagram
    actor Personel
    participant PersonelFrame
    participant ServisDAO
    participant IsEmriBuilder
    participant DatabaseConnection
    participant IsEmriBildirimYoneticisi

    Personel->>PersonelFrame: Randevuyu Onayla butonuna tıklar
    PersonelFrame->>ServisDAO: randevuDurumGuncelle(id, "ONAYLANDI")
    ServisDAO->>DatabaseConnection: getInstance().getConnection()
    DatabaseConnection-->>ServisDAO: Connection
    PersonelFrame->>IsEmriBuilder: setRandevuId().setPersonelId().build()
    IsEmriBuilder-->>PersonelFrame: IsEmri nesnesi
    PersonelFrame->>ServisDAO: isEmriOlustur(yeniIsEmri)
    ServisDAO-->>PersonelFrame: true
    Personel->>PersonelFrame: Sonraki Aşamaya Geçir (State) tıklar
    PersonelFrame->>ServisDAO: isEmriGuncelle(id, plaka, yeniDurum, ucret)
    ServisDAO->>IsEmriBildirimYoneticisi: durumDegistiBildir(id, plaka, yeniDurum)
    IsEmriBildirimYoneticisi-->>PersonelFrame: guncelle() (Observer bildirimi)
```

## 7. Kurulum ve Çalıştırma
1. PostgreSQL üzerinde `arac_servis_db` adında bir veritabanı oluşturun ve `database.sql` dosyasındaki sorguları çalıştırın.
2. `src/main/java/db/DatabaseConnection.java` dosyasındaki `PASSWORD` alanını kendi PostgreSQL şifrenize göre güncelleyin.
3. Projeyi IntelliJ IDEA üzerinden Maven projesi olarak açın ve bağımlılıkların yüklenmesini bekleyin.
4. `src/main/java/Main.java` dosyasını çalıştırın.

### Test Kullanıcıları (Şifre: `1234`)
* **Yönetici:** `admin@mail.com`
* **Personel:** `personel@mail.com`
* **Müşteri:** `musteri@mail.com`

## 8. Ekip Üyeleri
* **Üye 1:** Malika Moloshova - [https://github.com/moloshovamalika9-stack](https://github.com/moloshovamalika9-stack)
* **Üye 2:** Ad Soyad - [GitHub Profil Linki](https://github.com)
