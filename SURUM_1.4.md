# Enhanced Launcher v1.4

## Yeni özellikler
- **Dünyalar ekranı:** Oynat düğmesinin üstündeki "Dünyalar" düğmesiyle açılır. Seçili profilin dünyaları listelenir (oyun modu, zorluk, son oynama, seed).
- **Dünya yedekleme:** Bir dünya tek dokunuşla zip olarak yedeklenir. Yedekler `.minecraft/worldbackups` klasörüne kaydedilir.
- **Yedekten geri yükleme:** Telefondan bir dünya yedeği zip'i seçilip yeni bir dünya olarak geri yüklenir. Zip'te yol saldırısına karşı kontrol yapılır.
- **Dünya oluşturma:** Ad, seed (boş bırakılırsa rastgele), oyun modu ve zorluk seçilerek yeni dünya oluşturulur.
- **Düzenleme:** Yeniden adlandırma, kopyalama, silme, seed'i görme, oyun modu ve zorluğu değiştirme.
- **level.dat:** Gzip'li NBT dosyası doğrudan okunup yazılır. Her değişiklikten önce eski dosya `level.dat.bak` olarak saklanır.

## Düzeltmeler
- "Dünyalar" düğmesi hesap seçicinin yanına, üst bara alındı, diğer öğelerin üstüne binmiyor.
- Yeni dünya oluştururken yüklü sürümlerden biri seçilir, seçili profilin sürümü önceden işaretli gelir. Seçilen sürüm dünyanın `level.dat` dosyasına yazılır.

## Değişiklikler
- Uygulama ikonu yeni pixel art ikonla değiştirildi (adaptive ve eski ikonlar).
- Sürüm `v1.4` olarak güncellendi (`versionName` ve derleme workflow'u).

## Bilinen sınırlamalar
- Yeni oluşturulan dünyalar minimal bir `level.dat` ile yazılır. Oyunun ilk açılışta eksik alanları tamamlayıp tamamlamadığı cihazda doğrulanmalı.
- Dünya yedekleri oyun sürümünden bağımsız zip'tir, ama sürüm uyumsuzluğu oluşabilir.
- Oyun açıkken dünya düzenlenmemeli. Launcher bunu şu an kontrol etmiyor.
- Dünya ekranı cihazda henüz denenmedi.
