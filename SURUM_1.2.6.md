# Enhanced Launcher v1.2.6

## Yeni özellikler
- Tema seçimi: Açık, Koyu, Pojav yeşili (ana ayarlar).
- Animasyonlar anahtarı: kapalıyken kayan paneller ve giriş çubuğu anında değişir.
- Renderer tanılama: hangi renderer'ların kullanılabildiği ve neden olmayanların listesi (video işleyici, en altta).
- Otomatik gl4es'e dönüş: seçilen renderer 30 saniye içinde açılmazsa bir sonraki açılışta gl4es kullanılır ve bildirilir.
- Bellek sayacı: oyunun kullandığı belleği sol üstte gösterir.
- Oyun içi hızlı ayar: renderer seçip "Değiştir ve yeniden başlat" (launcher yeniden açılır, oyunu tekrar başlatman gerekir).
- Ayar yedekleme: launcher ayarlarını dosyaya aktarıp geri yükleme. Token, parola ve e-posta yedeğe yazılmaz.
- FSR 1 kaynağı: `jni/third_party/fsr/` altında, MIT lisanslı. Henüz oyun çıktısına bağlı değil.

## Bilinen sınırlamalar
- Keskinleştirme (deneysel): ayar saklanır, görsel etkisi yoktur.
- Tema açık modda bazı çerçeve kartları hâlâ koyu renkli.
- Yeni metinler İngilizce ve Türkçe. Diğer dillerde İngilizce gösterilir.
- Bu sürüm cihazda henüz test edilmedi; derleme hatası çıkarsa bildirin.

## v1.2.6 değişiklikleri (önceki sürüm: v1.2)
- Demo modu kaldırıldı: profil alınamazsa demo hesabı yerine hata gösterilir, oyun tam sürümle açılır.
- Ekranlar arası kayma ve solma animasyonları eklendi (Animasyonlar anahtarı).
- Eski demo hesapları açılışta otomatik silinir; Microsoft hesabı yeniden eklenmelidir.

## v1.2.6 değişiklikleri
- Yerel (çevrimdışı) hesapla oyun dosyaları indirilebiliyor. Önceden "Microsoft hesabı ile giriş yapın" hatası veriyordu.
- Yerel hesapla yeni profil oluşturma ve installer kurulumu artık engellenmiyor.
- Sürüm notları her release'e otomatik olarak bu dosyadan yazılır.
- Uygulama ikonu yeni logo ile değiştirildi (tüm yoğunluklar, adaptive ve yuvarlak ikon dahil).
