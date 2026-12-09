# Enhanced Launcher 1.5.1

## Ana ekran (yatay, varsayılan)
- Uygulama yatay modda kilitli.
- Sol üst köşede dört kısayol: Genel ayarlar (dişli), Görüntü ayarları (ekran ve kalem), Java ayarları (kahve), Kontroller (oyun konsolu).
- Sağ üstte hesap seçici ve Hesap ekle düğmesi.
- Ortada "Enhanced Launcher" başlığı, altında GitHub bağlantısı, sonra kıvrımlı açık yeşil Oyna düğmesi ve Sürümler kartı.
- Sol altta Dünyalar, sağ altta JAR yükleme, logları paylaşma, klasörü açma ve Çık.

## Renk ve tema
- Varsayılan tema beyaz arka plan, siyah yazı ve siyah simgeler.
- Genel ayarlara Siyah mod eklendi. Açıkken arka plan siyah, yazı ve simgeler beyaz olur.
- Layout'lardaki sabit renkler tema değişkenlerine çevrildi.

## Animasyonlar
- Ana ekran açılırken Oyna büyür, diğer öğeler sırayla kayarak gelir.
- Düğmelere basınca küçülüp geri yaylanır.
- Ekran geçişleri yukarıdan kayarak açılır.
- Ayar satırları sırayla gelir.
- Görüntü ayarlarında Animasyonlar açma/kapama ve Animasyon hızı (yavaş, normal, hızlı) seçenekleri eklendi.

## Ayarlar
- Genel: Arayüz (Siyah mod), Uygulama, İndirmeler ve dosyalar, Gelişmiş.
- Görüntü: Launcher ayarları (animasyonlar), renderer, performans, ekran, cihaz.
- Eski Görünüm / yeşil tema seçeneği ve tema listesi kaldırıldı.

## Hata düzeltmeleri
- Kaydırıcılı ayar satırlarında (bellek, FPS, tuş ölçeği vb.) açılışta çökme giderildi.
- Ana ekranda eksik bir düğme olsa bile çökme olmaması için null kontrolü eklendi.
- Yatay modda eski `layout-land/fragment_launcher.xml` dosyası kaldırıldı.
- Eski kullanılmayan simgeler ve PNG dosyalar silindi (spinner oku, mine button, ic_github, ic_discord, ic_menu_news, ic_setting_ram).

## Bilinen sınırlar
- Yeni metinlerin Türkçe ve İngilizce karşılıkları var, diğer dillerde İngilizce görünür.
- Oyna düğmesinin açık yeşili beyaz yazı için düşük kontrastlı olabilir (`play_green`).
