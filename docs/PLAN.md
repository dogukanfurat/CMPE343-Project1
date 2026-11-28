# CMPE 343 Proje 1 – Yol Haritası

Teslim: **7 Aralık 2026 10:00** · Demo: 9 ve 16 Aralık 2026 (B212)

## Yapı
- `src/com/shop/model`   – User/Customer/Seller/Admin, Product, Cart, Order, Coupon, Rating
- `src/com/shop/dao`     – JDBC erişimi (yalnızca PreparedStatement)
- `src/com/shop/service` – iş kuralları (sepet, ödeme, kupon, undo, istatistik)
- `src/com/shop/ui`      – konsol menüleri, renkler, ASCII animasyon
- `src/com/shop/util`    – şifre hash, girdi doğrulama, DB bağlantısı
- `sql/`                 – schema.sql, seed.sql, export
- `lib/`                 – mysql-connector-j jar
- `docs/`                – plan, javadoc çıktısı, demo notları

## Adımlar
1. **Kurulum**: repo, DB (`cmpe343_proj1`), build/run scriptleri
2. **Şema + seed**: tablolar, 45 ürün (kategori başına 15), cust/sell/admin kullanıcıları
3. **Altyapı**: DB bağlantısı, PBKDF2 hash, girdi okuma/doğrulama, renkli konsol yardımcıları
4. **Auth**: kayıt, giriş, çıkış, rol menüsü, üstte ad-soyad (Türkçe karakter)
5. **Ürün**: listeleme, arama, sıralama (artan/azalan), kategori
6. **Sepet ve satın alma**: ekle/çıkar, KDV, kargo, COD, stok düşme
7. **Kupon ve rating**: sipariş başına 1 kupon (çark/oyun), sadece alan kişi puanlar
8. **Seller**: ürün ekle/güncelle/sil, satış geçmişi, istatistik, başvuru
9. **Admin**: başvuru onay/red, kullanıcı/ürün görüntüleme, sistem istatistikleri
10. **Undo**: hesap ayarı (onaylı) ve admin işlemleri
11. **Cila**: ASCII açılış/kapanış animasyonu, hata yönetimi (çökme yok), ekstra özellik
12. **Teslim**: Javadoc, SQL export, 8 dk video, **README doldur (`./scripts/check-readme.sh` geçmeli)**, zip

## Kararlar (grupla netleşecek)
- Kargo ücreti ve ücretsiz kargo eşiği
- Kupon mekanizması ve kullanım kuralları
- Rating ölçeği (1–5?) ve ortalama hesabı
- Seller/Admin istatistik içeriği
- Undo için hangi alanlar/işlemler kapsamda

## Notlar
- README.md grup üyeleri tarafından yazılmalı, AI üretimi olmamalı (bilerek oluşturulmadı).
- Gruptaki herkesin dosyaları aynı olmalı.
