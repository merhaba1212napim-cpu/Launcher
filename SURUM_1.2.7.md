# Enhanced Launcher v1.2.7

## Düzeltmeler
- Java (jre17) başlarken çökme düzeltildi: `libawt_xawt` sahte kütüphanesi, APK'dan silinen `libawt_headless` bağımlılığı yüzünden yüklenemiyordu. Bağımlılık kaldırıldı.

## Yeni özellikler
- Shader önbelleği: açma/kapama ve temizleme (Video işleyici ekranı).
- Renderer'a özel görüntü ayarları: gl4es için mipmap ve normalize, Zink için VSync. Seçilen renderer'ın grubu görünür.
- Hata ayıklama ekranı: cihaz, Android, ABI, GPU, renderer, kurulu runtime'lar, log boyutu ve log paylaşma (Diğer ayarlar).
- Yeni uygulama ikonu ve yeni PojavLauncher görseli (varsayılan profil ikonu).

## Değişiklikler
- Ana menüden wiki ve Discord düğmeleri kaldırıldı.
- README: yeni logo, MobileGlues açıklaması ve renderer tablosu.

## Bilinen sınırlamalar
- Renderer ayarları gl4es ve Zink için gerçek ortam değişkenlerine bağlı. MobileGlues'in kendi ayarlarını uygulaması native tarafta ayrıca gerekir (log, MobileGlues'in config'i `/sdcard/MG`'den okuduğunu ve launcher'ı tanımadığını gösteriyor).
- Keskinleştirme (deneysel) hâlâ görsel etkisiz.
