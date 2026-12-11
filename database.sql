-- 1. Таблица пользователей (Müşteri, Personel, Yönetici)
CREATE TABLE kullanicilar
(
    id      SERIAL PRIMARY KEY,
    ad      VARCHAR(50)         NOT NULL,
    soyad   VARCHAR(50)         NOT NULL,
    email   VARCHAR(100) UNIQUE NOT NULL,
    telefon VARCHAR(20),
    sifre   VARCHAR(100)        NOT NULL,
    rol     VARCHAR(20)         NOT NULL
);

-- 2. Таблица автомобилей клиентов
CREATE TABLE araclar
(
    id         SERIAL PRIMARY KEY,
    musteri_id INT REFERENCES kullanicilar (id) ON DELETE CASCADE,
    plaka      VARCHAR(20) UNIQUE NOT NULL,
    marka      VARCHAR(50)        NOT NULL,
    model      VARCHAR(50)        NOT NULL,
    yil        INT                NOT NULL,
    kilometre  INT                NOT NULL
);

-- 3. Таблица видов услуг
CREATE TABLE servis_turleri
(
    id            SERIAL PRIMARY KEY,
    ad            VARCHAR(100)     NOT NULL,
    tahmini_ucret DOUBLE PRECISION NOT NULL
);

-- 4. Таблица записей на сервис (Randevular)
CREATE TABLE randevular
(
    id             SERIAL PRIMARY KEY,
    musteri_id     INT REFERENCES kullanicilar (id) ON DELETE CASCADE,
    arac_id        INT REFERENCES araclar (id) ON DELETE CASCADE,
    servis_turu_id INT REFERENCES servis_turleri (id),
    tarih          VARCHAR(20) NOT NULL,
    aciklama       TEXT,
    durum          VARCHAR(30) DEFAULT 'BEKLIYOR'
);

-- 5. Таблица заказ-нарядов (İş Emirleri)
CREATE TABLE is_emirleri
(
    id                 SERIAL PRIMARY KEY,
    randevu_id         INT REFERENCES randevular (id) ON DELETE CASCADE,
    personel_id        INT REFERENCES kullanicilar (id),
    yapilacak_islemler TEXT,
    toplam_ucret       DOUBLE PRECISION DEFAULT 0,
    durum              VARCHAR(40)      DEFAULT 'Bekliyor'
);

-- Тестовые пользователи (пароль у всех: 1234)
INSERT INTO kullanicilar (ad, soyad, email, telefon, sifre, rol)
VALUES ('Ahmet', 'Yılmaz', 'admin@mail.com', '05551112233', '1234', 'YONETICI'),
       ('Mehmet', 'Demir', 'personel@mail.com', '05552223344', '1234', 'PERSONEL'),
       ('Ayşe', 'Kaya', 'musteri@mail.com', '05553334455', '1234', 'MUSTERI');

-- Тестовые виды услуг
INSERT INTO servis_turleri (ad, tahmini_ucret)
VALUES ('Periyodik Bakım', 2500.0),
       ('Yağ ve Filtre Değişimi', 1200.0),
       ('Fren Sistemi Kontrolü', 900.0),
       ('Arıza Tespiti', 600.0);
