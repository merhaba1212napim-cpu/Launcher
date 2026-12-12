# Enhanced Launcher 1.5.4

## Eski arayüz
- Eski ana ekran layout'ları (`activity_pojav_launcher_classic.xml`, `fragment_launcher_classic.xml`) 1.4.1 dosyalarından aynen geri alındı, hiçbir satırı değiştirilmedi.
- Eski arayüzde eksik olan öğeler (Dünyalar, GitHub, Çık, üst bar kısayolları, Hesap ekle, arayüz düğmesi) XML'e değil, `ClassicControls.java` içinde kod ile ekleniyor.
- Eski ve yeni görünümün renk ve ikon adları ayrıldı (`ui_` önekiyle yeni tasarım), böylece birbirlerinin değerlerini bozmuyorlar.

## Ayarlar
- Genel ayarların Arayüz bölümüne "Eski arayüz" anahtarı eklendi. Açınca ekran yeniden oluşuyor.
- Ana ekrandaki "Eski arayüz" düğmesi de aynı işi yapıyor.

## Normal arayüz
- Ortadaki logo, uygulama ikonunun şeffaf ön plan katmanından alınıyor, arka planı yok.

## Düzeltmeler
- `ic_launcher_background` rengi çift tanımlanmıştı, tek tanım kaldı.
- Eski arayüzde ana ekranın arka planı beyaz kalıyordu, artık koyu.

## Sürüm
- `versionName` 1.5.4 olarak güncellendi.
- Derleme iş akışı adı "enhanced launcher v1.5.4" oldu.
