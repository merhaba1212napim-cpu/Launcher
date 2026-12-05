# Enhanced Launcher v1.3

## Yeni özellikler
- **Mod tarayıcı:** Profil türü seçme ekranındaki "Mod tarayıcı" düğmesiyle açılır. İçinde adres çubuğu, geri/ileri ve CurseForge, Modrinth, 9Minecraft kısayolları var.
- **Kaynak etiketi:** Açık sayfanın sitesi (CurseForge, Modrinth, 9Minecraft) her sayfada gösterilir.
- **Modlar sekmesi:** CurseForge ve Modrinth'te arama yapar. Sonuçlar kaynağına göre filtrelenebilir.
- **Hazır indirme:** Her modun yanındaki İndir düğmesi modu mevcut profilin `mods` klasörüne indirir.
- **Web'den indirme:** Sitede bir `.jar` linkine tıklanınca mod aynı klasöre iner.
- **Özel renderer:** Ayar ekranından telefondan bir arm64 `.so` renderer dosyası eklenebilir ve yönetilebilir. Dosya uygulamanın içine kopyalanır ve doğrulanır.
- **Animasyonlar:** Sekme geçişleri, mod satırlarının kayarak gelmesi, kaynak etiketinin değişimi ve sayfa yükleme çubuğu.

## Düzeltmeler
- İndirme yarıda kalırsa mods klasörüne bozuk bir `.jar` bırakılmıyordu. Artık önce `.part` dosyasına indirilir, tamamlanıp zip imzası doğrulanınca gerçek adına taşınır.
- Zip (jar) olmayan bir dosya mods klasörüne alınmaz.

- Forge (ve OptiFine) kurucusunda pencere açılmıyordu, kurulum yalnızca konsola yazıyordu. Java argümanındaki `headless=true` pencereleri gizliyordu. Artık `headless=false`.
- Gömülü Java runtime'larında `Font.initIDs` sembolü yalnızca `libawt_headless.so` içinde olduğu için JVM oyunu ve kurucu pencerelerini açamıyordu. Derleme sırasında `libawt.so` dosyasına `libawt_headless.so` bağımlılığı ekleniyor.

## Değişiklikler
- Sürüm `v1.3` olarak güncellendi (`versionName` ve derleme workflow'u).
- Önceki sürüm notları (`SURUM_1.2.11.md` ve öncekiler) olduğu gibi korundu.

## Bilinen sınırlamalar
- 9Minecraft'ın resmî bir API'si yok. Mod listesi yalnızca CurseForge ve Modrinth'ten gelir. 9Minecraft'ta indirme sitenin kendi sayfasından yapılır.
- Tarayıcı üzerinden yapılan indirmeler oturum çerezlerini göndermez. Giriş gerektiren linkler çalışmayabilir.
- Modlar, o anda seçili profilin `mods` klasörüne iner.
- Tarayıcı, özel renderer ve keskinleştirme cihazda henüz test edilmedi.
- Derleme, Java runtime'larını yeniden paketlediği için birkaç dakika uzayabilir.
