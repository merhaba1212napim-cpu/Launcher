# Enhanced Launcher v1.4.1

## Düzeltmeler
- "Dünyalar" düğmesi hesap seçicisinin yanına, üst bara alındı. Önceden sürüm seçicinin üstüne biniyordu.
- Yeni dünya oluştururken yüklü sürümlerden biri seçilir. Seçili profilin sürümü önceden işaretli gelir ve seçilen sürüm dünyanın `level.dat` dosyasına yazılır.
- Derleme hatası düzeltildi: dünya ekranındaki `Listener` arayüzü Java 8 kurallarına uygun şekilde fragment'ın üst seviyesine taşındı.

## Değişiklikler
- Sürüm `v1.4.1` olarak güncellendi (`versionName` ve derleme workflow'u).
- Önceki sürüm notları (`SURUM_1.4.md` ve öncekiler) olduğu gibi korundu.

## Bilinen sınırlamalar
- Dünyalar ekranı ve üst bar düğmesinin yerleşimi cihazda henüz doğrulanmadı.
- Yeni dünyalar minimal bir `level.dat` ile yazılır. Oyunun ilk açılışta eksik alanları tamamlayıp tamamlamadığı cihazda doğrulanmalı.
