# 📸 HyperGallery

[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](https://www.gnu.org/licenses/gpl-3.0)
[![PHP Version](https://img.shields.io/badge/PHP-8.0%2B-777BB4.svg)](https://www.php.net/)
[![Android SDK](https://img.shields.io/badge/Android-API%2026%2B%20(8.0%2B)-3DDC84.svg)](https://developer.android.com/)

HyperGallery is a real-time, synchronized shared gallery application designed to completely automate photo and video sharing among groups of friends, families, and event participants.

It eliminates the manual hassle of sharing photos via messaging apps ("send as document") or setting up shared cloud drive folders. When new media is added to a designated folder on the user's mobile device, HyperGallery detects it in the background, optimizes the file, and automatically synchronizes it with the shared group gallery.

---

## 🚀 Key Features

* **Advanced User Authentication:** Secure registration and login flow powered by dynamic API token-based authentication (`checkAuth`).
* **Dynamic Group Management:** Instant group creation using unique 6-digit invitation codes, seamless group joining, and administrative invitation code reset capabilities.
* **Smart Background Sync (Delta Sync):** An optimized synchronization mechanism that queries the local SQLite/Room database (`last_photo_id`) to fetch only new media items, drastically reducing network overhead.
* **Secure Media Upload:** Strict file extension enforcement (JPG, JPEG, PNG) paired with unique UUID/Uniqid file renaming protocols to ensure server security and eliminate name collisions.
* **Tiered Storage Architecture (Planned):** Progressive delivery system featuring Thumbnail, HD, and Original resolution options to preserve server bandwidth and local device storage.

---

## 🛠️ System Architecture & Tech Stack

### Backend (RESTful API)
* **Language:** PHP 8+ (Procedural / MVP Architecture)
* **Database:** MySQL
* **Authentication:** API Token-based authentication (`checkAuth` helper)
* **Security Protocols:** Prepared Statements (PDO) for SQL Injection protection, CORS Header Validation, and Restricted Directory Access controls.

### Android Client (Mobile Application)
* **Languages:** Java / Kotlin
* **Minimum SDK:** Android 8.0 (API Level 26) or higher
* **Background Engine:** Foreground Service, WorkManager, and MediaStore Observer
* **Libraries & Core Frameworks:**
  * **Room Database:** Local caching and sync tracking
  * **Retrofit:** Asynchronous HTTP client for API communication
  * **Glide:** Image loading, transformation, and caching
  * **Firebase Cloud Messaging (FCM):** Real-time push notification delivery

---

## 📁 Directory Structure

```text
hypergallery/
│
├── hyper-gallery/             # Android application codebase
├── api/
│   ├── auth/
│   │   ├── login.php          # User login endpoint
│   │   └── register.php       # User registration endpoint
│   │
│   ├── config/
│   │   ├── database.php       # PDO database connection & auth helper
│   │   └── config.local.php   # [LOCAL] Sensitive DB credentials (Ignored by Git)
│   │
│   ├── group/
│   │   ├── create.php         # Group creation endpoint (Transaction supported)
│   │   ├── join.php           # Join group via invite code
│   │   └── reset_code.php     # Admin invite code reset endpoint
│   │
│   ├── photo/
│   │   ├── upload.php         # Photo upload & extension validation endpoint
│   │   └── fetch.php          # Delta Sync endpoint for pulling new media
│   │
│   ├── uploads/               # Secure server storage folder for uploaded media
│   └── db_scheme.sql          # MySQL database schema definition
│
└── .gitignore                 # Git ignore configuration
```

---

## 📄 License

This project is licensed under the **GNU General Public License v3.0**. See the [LICENSE](LICENSE) file for details.