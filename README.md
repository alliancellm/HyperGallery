# 📸 HyperGallery

HyperGallery, arkadaş grupları arasında fotoğraf ve video paylaşımını tamamen otomatik hale getiren, gerçek zamanlı ve senkronize bir ortak galeri uygulamasıdır. 

Etkinlikler, geziler, aile organizasyonları veya arkadaş ortamlarında herkesin çektiği fotoğrafları tek tek "WhatsApp'tan belge olarak at" veya "ortak Drive klasörü aç" çilesine son vermeyi amaçlar. Kullanıcı cihazında belirlenen bir klasöre yeni bir fotoğraf geldiğinde, uygulama bunu arka planda otomatik olarak algılar, optimize eder ve grubun ortak galerisine senkronize eder.

---

## 🚀 Temel Özellikler

* **Gelişmiş Kullanıcı Sistemi:** Güvenli kayıt, giriş ve her oturumda yenilenen API Token tabanlı kimlik doğrulama mekanizması.
* **Dinamik Grup Yönetimi:** Benzersiz 6 haneli davet kodları ile anında grup oluşturma, gruplara katılma ve adminler için davet kodu sıfırlama yeteneği.
* **Akıllı Arka Plan Senkronizasyonu (Delta Sync):** Cihazın yerel veritabanındaki en son fotoğraf ID'sini (`last_photo_id`) baz alarak sadece yeni eklenen medyaları çeken optimize edilmiş senkronizasyon ağı.
* **Güvenli Medya Yükleme:** Sadece izin verilen formatların (JPG, JPEG, PNG) yüklenmesini sağlayan uzantı kontrolü ve benzersiz dosya isimlendirme (UUID/Uniqid) sistemi.
* **Akıllı Depolama Mimarisi (Planlanan):** Sunucu ve cihaz depolama alanını korumak için medyaların Thumbnail, HD ve Orijinal versiyonlarının kademeli olarak sunulması.

---

## 🛠️ Teknolojik Mimari

### Backend (API)
* **Dil:** PHP 8+ (Prosedürel / MVP Yapısı)
* **Veritabanı:** MySQL
* **Kimlik Doğrulama:** API Token tabanlı güvenli doğrulama (`checkAuth`)
* **Güvenlik Protokolleri:** SQL Injection koruması (PDO Prepared Statements), CORS Başlık Kontrolleri, Klasör Erişim Sınırlandırmaları.

### Android Client (Mobil)
* **Dil:** Java / Kotlin
* **Minimum SDK:** Android 8.0 (API 26) ve üzeri
* **Arka Plan Motoru:** Foreground Service & WorkManager & MediaStore Observer
* **Kütüphaneler:** Room Database (Yerel DB), Retrofit (Ağ İstekleri), Glide (Görsel Önbelleğe Alma), Firebase Cloud Messaging (Gerçek Zamanlı Bildirimler).

---

## 📁 Klasör Yapısı

```micro
hypergallery/
│
├── api/
│   ├── auth/
│   │   ├── login.php          # Kullanıcı giriş endpoint'i
│   │   └── register.php       # Kullanıcı kayıt endpoint'i
│   │
│   ├── config/
│   │   ├── database.php       # PDO veritabanı bağlantısı ve auth fonksiyonu
│   │   └── config.local.php   # [YERELE ÖZEL] Hassas DB kimlik bilgileri (Git'e eklenmez)
│   │
│   ├── group/
│   │   ├── create.php         # Yeni grup oluşturma (Transaction destekli)
│   │   ├── join.php           # Davet koduyla gruba katılma
│   │   └── reset_code.php     # Grup admini için kod yenileme
│   │
│   ├── photo/
│   │   ├── upload.php         # Gruba fotoğraf yükleme ve uzantı kontrolü
│   │   └── fetch.php          # Delta Sync ile yeni fotoğrafları çekme
│   │
│   ├── uploads/               # Fotoğrafların sunucuda saklandığı güvenli klasör
│   └── db_scheme.sql          # Veritabanı tablo şeması
│
├── bundler.py                 # LLM bağlam yönetimi için projeyi tek dosyada birleştiren betik
└── .gitignore                 # Git üzerinde takip edilmeyecek dosyalar listesi
