# Enhanced Launcher v1.2.10

## Düzeltmeler
- Oyun başlarken `UnsatisfiedLinkError: libawt_xawt.so` hatası düzeltildi. APK'ya gömülü Java runtime'ları (`assets/components/java/*.tar.xz`, örneğin jre17) kurulurken sahte `libawt_xawt.so` dosyası runtime'a kopyalanmıyordu, bu yüzden JVM açılamıyordu.
- Daha önce kurulmuş olan runtime'lar da artık açılışta yenileniyor. Uygulamayı güncellemek yeterli, runtime'ı silip yeniden kurmaya gerek yok.

## Yeni özellikler
- 1.2.9 ile gelen MobileGlues ayarları bu sürümde de geçerli (Video işleyici ekranı, MobileGlues renderer seçiliyken).

## Değişiklikler
- Sürüm `v1.2.9` üzerine `v1.2.10` olarak güncellendi (`versionName` ve derleme workflow'u).
- Önceki sürüm notları (`SURUM_1.2.9.md`, `SURUM_1.2.8.md`) olduğu gibi korundu.

## Bilinen sınırlamalar
- MobileGlues ayarları cihazda henüz test edilmedi. Kütüphanenin `MG_DIR_PATH` üzerinden config okuduğu varsayılıyor.
- Keskinleştirme (deneysel) hâlâ görsel etkisiz.
