# Enhanced Launcher v1.3.2

## Düzeltmeler
- Forge kurulumu pencere açmadan çalışıyor. Kurucu `--installClient` komut satırı modunda çalıştırılıyor, bu yüzden Swing penceresi ve pencere otomasyon agent'ı artık gerekmiyor. Kurulum yalnızca konsolda ilerliyor, bitince sürüm listesinde görünür.
- `launcher_profiles.json` dosyası oyun klasöründe yoksa Forge kurucusu için otomatik oluşturuluyor.
- Java argümanında `-Djava.awt.headless=true` kullanılıyor. Oyunun ve kurucunun AWT başlatmasına gerek kalmadığı için `Font.initIDs` hatası oluşmuyor.
- Derleme sırasında denenen `libawt_headless` bağımlılık adımı kaldırıldı. Bu adım gömülü runtime'larda Font sembolünü JVM'e göstermediği için bir işe yaramıyordu.

## Değişiklikler
- Sürüm `v1.3.2` olarak güncellendi (`versionName` ve derleme workflow'u).
- Önceki sürüm notları (`SURUM_1.3.1.md` ve öncekiler) olduğu gibi korundu.

## Bilinen sınırlamalar
- OptiFine kurulumu hâlâ eski pencereli yöntemle çalışır, bu yüzden bu sürümde düzelmedi.
- Forge kurulumu bu ortamda doğrulanamadı. Cihazda test edilmeli, kurulum logu paylaşılmalı.
- Modpack içindeki Forge kurulumu (ModLoader) da eski yöntemi kullanıyor, değiştirilmedi.
- Keskinleştirme, tarayıcı ve özel renderer cihazda henüz doğrulanmadı.
