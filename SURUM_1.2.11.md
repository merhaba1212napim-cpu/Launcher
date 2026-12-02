# Enhanced Launcher v1.2.11

## Yeni özellikler
- **Keskinleştirme (0-20):** Video işleyici ekranına kaydırıcı eklendi. 0 kapalı, 20 en keskin. Görüntü, ekrana gönderilmeden önce CAS (AMD FSR ailesinden RCAS) ile keskinleştirilir. Varsayılan 0'dır.

## Düzeltmeler
- `java.awt.Font.initIDs` UnsatisfiedLinkError hatası düzeltildi. Gömülü runtime'larda bu sembol yalnızca `libawt_headless.so` içinde olduğu için JVM argümanı `-Djava.awt.headless=true` yapıldı.

## Değişiklikler
- Derleme adımı Maven Central'ın 429 (Too Many Requests) hatasına karşı 3 kez deniyor.
- Sürüm `v1.2.11` olarak güncellendi (`versionName` ve derleme workflow'u).
- Önceki sürüm notları (`SURUM_1.2.10.md`, `SURUM_1.2.9.md`, `SURUM_1.2.8.md`) olduğu gibi korundu.

## Bilinen sınırlamalar
- Keskinleştirme cihazda henüz test edilmedi. Yalnızca EGL üzerinden çizen renderer'larda (gl4es, MobileGlues) çalışması bekleniyor, Zink'te etkisi olmayabilir.
- Keskinleştirme her kareye uygulandığı için zayıf cihazlarda FPS düşebilir.
- `headless=true` ile AWT kanvası (`AWTCanvasView`) cihazda test edilmedi. AWT ile ilgili bir hata çıkarsa log paylaşılmalı.
