# 🛒 ShoppingApp

[![Platform: Android](https://img.shields.io/badge/platform-Android-3DDC84?logo=android&logoColor=white)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

ShoppingApp, **Kotlin + Jetpack Compose (Material 3)** ile geliştirilmiş, **offline-first** çalışan bir Android alışveriş listesi / sipariş takip uygulamasıdır.

**Hızlı dene:** 📦 hazır APK’lar **GitHub Releases** kısmında paylaşılır (mevcutsa) → **[Releases](../../releases)**

🇹🇷 Türkçe (bu sayfa) • 🇬🇧 **[English README](README.md)**

---

<a name="toc"></a>
## 🧭 İçindekiler

- [📸 Ekran görüntüleri](#ekran-goruntuleri)
- [📦 APK indir (hazır)](#apk-indir)
- [🚀 Başlarken (build & run)](#baslarken)
- [✨ Özellikler](#ozellikler)
- [🧠 Offline-first & link önizleme](#offline-first)
- [🧱 Mimari (özet)](#mimari)
- [🗂️ Proje yapısı](#proje-yapisi)
- [🧰 Teknolojiler](#teknolojiler)
- [✅ Gereksinimler](#gereksinimler)
- [🤝 Katkı](#katki)
- [🗺️ Yol haritası](#yol-haritasi)
- [🧾 Lisans](#lisans)
- [🔒 Gizlilik](#gizlilik)

---

<a name="ekran-goruntuleri"></a>
## 📸 Ekran görüntüleri (Karanlık Tema)

| Genel görünüm | Geniş görünüm |
|---|---|
| ![Genel görünüm (karanlık mod)](docs/images/general%20view%20dark%20mode.jpeg) | ![Genişletilmiş görünüm (karanlık mod)](docs/images/enlarged%20view%20dark%20mode.jpeg) |

---

<a name="apk-indir"></a>
## 📦 APK indir (hazır)

Projeyi derlemeden hızlıca denemek isterseniz:

- Hazır APK’lar (mevcutsa) **GitHub Releases** sayfasında: **[Releases](../../releases)**
- APK görünmüyorsa henüz release yayınlanmamış olabilir (veya kaldırılmış olabilir).

Bakım yapanlar: otomatik imzalı release için **[`docs/RELEASING.md`](docs/RELEASING.md)** dosyasına bakın.

---

<a name="baslarken"></a>
## 🚀 Başlarken (build & run)

> İpucu: Sadece kurup denemek istiyorsanız **[Releases](../../releases)** içindeki hazır APK’yı kullanın.

### Seçenek A — Android Studio (önerilen)
1. Proje kök dizinini Android Studio ile açın.
2. Gradle senkronizasyonunu tamamlayın.
3. Emulator veya fiziksel cihaz seçin.
4. **Run** ile çalıştırın.

### Seçenek B — Script ile derleme (PowerShell)
Repoda bir yardımcı script bulunur:

- `scripts/check-assembleDebug.ps1`

Bu script build doğrulaması yapar ve bağlı cihaz varsa kurulum/çalıştırma adımlarını da gerçekleştirebilir.

---

<a name="ozellikler"></a>
## ✨ Özellikler

- 🧾 **Siparişler**: ekle/düzenle/sil, bekliyor/alındı takibi, öncelikler (Yüksek/Normal/Düşük)
- 🗂️ **Kategoriler**: ana kategori (opsiyonel detay) + alt kategori
  - Yerleşik: `FOOD`, `DRINK`, `TOOL`, `PERSONAL`, `OTHER`
  - Kullanıcı alt kategorisi: isim + ikon + renk
  - Yerleşik alt kategorileri devre dışı bırakma/geri alma, renk atama
- 🔎 **Arama & filtreleme**: metin, durum, kategori, alt kategori
- 🧩 **Görünüm modları**: Kart / Kompakt / Izgara
- 🎨 **Tema**: Açık / Karanlık / Sistem
- 🌍 **Dil**: Türkçe / İngilizce (uygulama içi localization)
- 🔠 **Ölçeklendirme**: sistem ölçeğini takip etme veya özel UI/yazı çarpanı

---

<a name="offline-first"></a>
## 🧠 Offline-first & link önizleme

Çekirdek işlevler **tamamen offline** çalışır; veriler cihaz üzerinde saklanır.

İnternet yalnızca opsiyonel “best-effort” bir özellik için kullanılır:
- Kullanıcı ürün linki eklerse uygulama **Open Graph önizleme görseli** bulmayı dener.
- İnternet yoksa/ayrıştırma başarısızsa uygulama normal şekilde çalışmaya devam eder.

### OG önizleme görseli çıkarma önceliği
1. `og:image`
2. `twitter:image`
3. `link[rel=image_src]`
4. JSON-LD (`application/ld+json`) içindeki `image` / `url` alanları

---

<a name="mimari"></a>
## 🧱 Mimari (özet)

- Single-Activity (`MainActivity`) + Compose
- Yatay pager içinde 3 ana ekran:
  - Kategoriler (`CategoryMenuScreen`)
  - Siparişler (`OrderScreen`)
  - Ayarlar (`SettingsScreen`)
- Repository’lerden gelen Flow’lar Compose state’e aktarılır (DataStore tabanlı)
- Ekranlar state’i üstten alır, değişiklikleri callback ile yukarı bildirir

Geri tuşu:
- Sol/sağ sayfalardan geri: orta sayfaya döner
- Orta sayfada: “çıkmak için iki kez bas”

---

<a name="proje-yapisi"></a>
## 🗂️ Proje yapısı

- `app/` — Android uygulama modülü
- `app/src/main/java/.../ui/` — Compose ekranları ve bileşenleri
- `app/src/main/java/.../data/` — DataStore repository + JSON kalıcılık
- `app/src/main/java/.../model/` — Domain modelleri ve sabit ID’ler
- `app/src/main/java/.../localization/` — Uygulama içi localization altyapısı
- `scripts/check-assembleDebug.ps1` — build/install/run yardımcı script

---

<a name="teknolojiler"></a>
## 🧰 Teknolojiler

- Kotlin
- Jetpack Compose + Material 3
- AndroidX DataStore Preferences (JSON)
- Coil (Compose)
- Jsoup
- Gradle (Kotlin DSL)

---

<a name="gereksinimler"></a>
## ✅ Gereksinimler

- Android **API 26+** (Android 8.0)
- JVM hedefi: **11**
- Önerilen: güncel Android Studio + Android SDK

---

<a name="katki"></a>
## 🤝 Katkı

Katkılar memnuniyetle karşılanır.

- Basit tutun (KISS)
- Gereksiz soyutlama/katman eklemeyin (YAGNI)
- UI / data / model ayrımını koruyun (loose coupling / high cohesion)

### Geliştirme kontrolü
Değişikliklerden sonra projenin derlendiğini doğrulamak için repo check script’ini çalıştırın.

---

<a name="yol-haritasi"></a>
## 🗺️ Yol haritası

- Siparişlere fotoğraf ekleme (kamera/galeri)
- Hatırlatıcı/notification
- İsteğe bağlı bulut senkronizasyonu
- Daha kapsamlı otomatik testler

---

<a name="lisans"></a>
## 🧾 Lisans

Bu proje **MIT License** ile lisanslanmıştır. Detaylar için **[`LICENSE`](LICENSE)** dosyasına bakın.

---

<a name="gizlilik"></a>
## 🔒 Gizlilik

- Çekirdek veriler cihaz üzerinde saklanır.
- İnternet yalnızca kullanıcı ürün linki eklediğinde önizleme görseli bulmak için kullanılabilir.
