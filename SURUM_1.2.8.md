# Enhanced Launcher v1.2.8

## Düzeltmeler
- `MainMenuFragment.java` içerisindeki derlemeyi durduran `mNewsButton` hatası giderildi.
- Java (jre17) başlarken çökme düzeltildi: `libawt_xawt` sahte kütüphanesi, APK'dan silinen `libawt_headless` bağımlılığı yüzünden yüklenemiyordu. Bağımlılık kaldırıldı.

## Yeni özellikler
- Ana menüdeki eski Wiki ve Discord butonlarının kapladığı 2 butonluk alanın tamamını kaplayan yeni **GitHub** butonu ve ikonu eklendi (`https://github.com/merhaba1212napim-cpu/Launcher`).
- Shader önbelleği: açma/kapama ve temizleme (Video işleyici ekranı).
- Renderer'a özel görüntü ayarları: gl4es için mipmap ve normalize, Zink için VSync. Seçilen renderer'ın grubu görünür.
- Hata ayıklama ekranı: cihaz, Android, ABI, GPU, renderer, kurulu runtime'lar, log boyutu ve log paylaşma (Diğer ayarlar).
- Yeni uygulama ikonu ve yeni PojavLauncher görseli (varsayılan profil ikonu).

## Değişiklikler
- Sürüm `v1.2.7` üzerine `v1.2.8` olarak güncellendi.
- Ana menüden wiki ve Discord düğmeleri kaldırılarak yerine tek parça geniş GitHub butonu yerleştirildi.
- README: yeni logo, MobileGlues açıklaması ve renderer tablosu.

## Bilinen sınırlamalar
- Renderer ayarları gl4es ve Zink için gerçek ortam değişkenlerine bağlı. MobileGlues'in kendi ayarlarını uygulaması native tarafta ayrıca gerekir (log, MobileGlues'in config'i `/sdcard/MG`'den okuduğunu ve launcher'ı tanımadığını gösteriyor).
- Keskinleştirme (deneysel) hâlâ görsel etkisiz.
- 
