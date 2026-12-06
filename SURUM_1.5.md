# Enhanced Launcher v1.5

## Yeni arayüz
- Yeşil butonlar kaldırıldı. Butonlar koyu gri, yuvarlak köşeli ve beyaz yazılı.
- Vurgu rengi mavi: "Oynat" düğmesi, hesap çubuğu, kaydırma çubukları ve switch'ler.
- Üst bar (hesap, Dünyalar, ayar/ev) tek satırda, gri arka planla.
- Ana menü kartları arasında ve kenarlarda boşluk, yuvarlak köşeler, büyük harf yerine normal yazı.
- Alt bölüm: sürüm kartı (yuvarlak), altında mavi "Oynat" düğmesi.
- Ayarlar → Görünüm: "Eski arayüz (yeşil butonlar)" anahtarıyla eski yeşil görünüm geri açılır. Uygulamayı yeniden başlatmak gerekir.

## Ayarlar
- Ayarlar dört kategoriye ayrıldı: Genel, Görüntü ayarları, Kontroller, Java ayarları. Dünyalar ayarların ilk kategorisinde.
- Üst bar: ayarlar düğmesi sol üstte, hesap ekle düğmesi onun yanında. Dünyalar düğmesi üst bardan kaldırıldı.
- Mod tarayıcı, yeni profil seçeneklerinin hemen altında.
- Yeni dünya formunda ad, seed, sürüm, oyun modu ve zorluk tek ekranda.

## Animasyonlar
- Düğmelere basınca küçülüp geri dönen animasyon.
- Dünya satırları kayarak gelir. Ekran geçişleri zaten animasyonlu, ayar "animasyonlar" ile kapatılabilir.

## Yatay mod
- Yatay modda sürüm seçici ve profil düzenleme düğmesi büyütüldü (dokunma hedefi 48dp).
- Ekran döndürülünce oluşan çökme düzeltildi: yatay aktivite düzeni portre ile eşitlendi, eksik bir öğe artık uygulamayı çökertmiyor.

## Dünyalar
- Dünya yedekleme, geri yükleme, oluşturma ve düzenleme (1.4'ten).
- Yeni dünya oluştururken yüklü sürümlerden biri seçilir.

## Değişiklikler
- Sürüm `v1.5` olarak güncellendi (`versionName` ve derleme workflow'u).
- Önceki sürüm notları olduğu gibi korundu.

## Bilinen sınırlamalar
- Yeni arayüz cihazda henüz görülmedi. Renkler, boşluklar ve yazı boyutları ekran görüntüsüyle ayarlanabilir.
- Ayarlar, profil düzenleyici ve sürüm listesi ekranları ayrı ayrı yeniden tasarlanmadı. Bu ekranlar ortak butonlar üzerinden yeni görünümü alıyor. Tam yeniden tasarımları sonraki adımda ele alınacak.
- Yatay düzenin tamamı cihazda doğrulanmadı.
