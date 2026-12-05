# Enhanced Launcher v1.3.1

## Düzeltmeler
- Mod araması ağ hatasında "Aranıyor..." yazısında takılı kalıyordu. Artık hata mesajı gösteriliyor.
- İndirme hatası mesajı, açıklama yoksa ekranda "null" yazıyordu. Artık hatanın türü yazılıyor.
- Özel renderer eklenince renderer listesinin önbelleği arka plan thread'inden sıfırlanıyordu. Artık ana thread'de sıfırlanıyor.
- Mod listesinde kaydırırken görünen satırlar her seferinde yeniden animasyonla geliyordu (takılma). Artık yalnızca yeni arama sonucu geldiğinde animasyon oynuyor.

## Değişiklikler
- Sürüm `v1.3.1` olarak güncellendi (`versionName` ve derleme workflow'u).
- Önceki sürüm notları (`SURUM_1.3.md` ve öncekiler) olduğu gibi korundu.

## Bilinen sınırlamalar
- Tarayıcı, özel renderer, keskinleştirme ve Forge kurucu penceresi cihazda henüz doğrulanmadı.
- 9Minecraft'ın resmî API'si yok, mod listesi yalnızca CurseForge ve Modrinth'ten gelir.
- Tarayıcı üzerinden yapılan indirmeler oturum çerezlerini göndermez.
