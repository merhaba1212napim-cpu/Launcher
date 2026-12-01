# Enhanced Launcher v1.2.9

## Yeni özellikler
- **MobileGlues ayarları**: Video işleyici ekranında renderer olarak MobileGlues (`custom_mobileglues`) seçilince kendi ayar grubu açılır:
  - En büyük GLSL önbellek boyutu
  - ANGLE'ı sürücü olarak kullan (4 seçenek)
  - Hata filtreleme (4 seçenek)
  - F3 menüsünde GPU kullanımını kapat
  - El ve elde tutulan eşyaların bloklardan geçmesini düzelt (yalnızca ANGLE)
  - Deneysel Compute Shader ve Direct State Access uzantıları
- Ayarlar oyun başlamadan önce `MobileGlues/config.json` dosyasına yazılır ve `MG_DIR_PATH` ortam değişkeni ayarlanır.
- Türkçe ve İngilizce metinler eklendi.

## Değişiklikler
- Sürüm `v1.2.8` üzerine `v1.2.9` olarak güncellendi (`versionName` ve derleme workflow'u).
- Derleme workflow'unun adı `enhanced launcher v1.2.9` olarak düzeltildi.

## Bilinen sınırlamalar
- MobileGlues ayarları cihazda henüz test edilmedi. Kütüphanenin `MG_DIR_PATH` üzerinden config okuduğu varsayılıyor.
- MobileGlues'te "Hata filtreleme" seçeneği için değer eşlemesi Amethyst'teki kullanımdan çıkarıldı (4 seçenek, 0-3). Kütüphanenin davranışı cihazda doğrulanmalı.
- Keskinleştirme (deneysel) hâlâ görsel etkisiz.
