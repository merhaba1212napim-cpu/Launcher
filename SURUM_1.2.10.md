# Enhanced Launcher v1.2.10

## Yeni özellikler
- **Keskinleştirme (0-20):** Video işleyici ekranına kaydırıcı eklendi. 0 kapalı, 20 en keskin. Görüntü, ekrana gönderilmeden önce CAS (AMD FSR ailesinden RCAS) ile keskinleştirilir. Varsayılan 0'dır.
- **MobileGlues ayarları:** Video işleyici ekranında renderer olarak MobileGlues seçilince kendi ayar grubu açılır (GLSL önbellek boyutu, ANGLE, hata filtreleme ve deneysel uzantılar). Ayarlar oyun başlamadan önce `MobileGlues/config.json` dosyasına yazılır.

## Düzeltmeler
- Oyun başlarken `UnsatisfiedLinkError: libawt_xawt.so` hatası düzeltildi. APK'ya gömülü Java runtime'ları kurulurken sahte `libawt_xawt.so` dosyası kopyalanmıyordu, bu yüzden JVM açılamıyordu.
- Daha önce kurulmuş runtime'lar da açılışta yenileniyor. Uygulamayı güncellemek yeterli, runtime'ı silmeye gerek yok.

## Değişiklikler
- Derleme adımı Maven Central'ın 429 (Too Many Requests) hatasına karşı 3 kez deniyor.
- Sürüm `v1.2.10` olarak kaldı (`versionName` ve derleme workflow'u).
- Önceki sürüm notları (`SURUM_1.2.9.md`, `SURUM_1.2.8.md`) olduğu gibi korundu.

## Bilinen sınırlamalar
- Keskinleştirme ve MobileGlues ayarları cihazda henüz test edilmedi. Keskinleştirme yalnızca EGL üzerinden çizen renderer'larda (gl4es, MobileGlues) çalışması bekleniyor, Zink'te etkisi olmayabilir.
- Keskinleştirme her kareye uygulandığı için zayıf cihazlarda FPS düşebilir.
- MobileGlues'in `MG_DIR_PATH` üzerinden config okuduğu varsayılıyor, cihazda doğrulanmalı.
