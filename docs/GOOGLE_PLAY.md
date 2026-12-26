# Google Play

Mağaza sayfası metinleri, Play Console'daki "Uygulama içeriği" beyanları ve yayın adımları. Metin değişirse
burayı da güncelleyin; görseller `docs/play/` klasöründe.

## Uygulama bilgileri

| Alan | Değer |
|---|---|
| Uygulama adı | Kur'an Kelimeleri |
| Paket adı | `com.mevlutcelik.kelimeler` (ilk yüklemeden sonra değişmez) |
| Varsayılan dil | Türkçe (tr-TR) |
| Uygulama / oyun | Uygulama |
| Ücretli / ücretsiz | Ücretsiz (sonradan ücretliye çevrilemez) |
| Kategori | Eğitim |
| Web sitesi | https://mevlut-celik.github.io/kuran-kelimeleri/ |
| Gizlilik politikası | https://mevlut-celik.github.io/kuran-kelimeleri/gizlilik.html |
| İletişim e-postası | Play Console geliştirici hesabındaki adres |

## Mağaza sayfası

### Kısa açıklama (en fazla 80 karakter)

```
Kur'an'daki kelimeleri aralıklı tekrarla öğrenin: örnek ayetler, çevrimdışı.
```

### Tam açıklama (en fazla 4000 karakter)

```
Kur'an Kelimeleri, Kur'an-ı Kerim'de geçen yaklaşık 4.700 kelimeyi aralıklı tekrar yöntemiyle öğrenmenizi sağlar. Kelimeler Kur'an'da kaç kez geçtiklerine göre sıralanır: en sık geçen 100 kelime metindeki kelime geçişlerinin yaklaşık %70'ini, ilk 1.000 kelime %93'ünü oluşturur. Böylece her gün birkaç dakikalık çalışmayla okuduğunuz ayetlerde tanıdığınız kelimeler hızla artar.

NASIL ÇALIŞIR
• Kartın önünde Arapça kelime ve türü yer alır. Önce hatırlamaya çalışır, sonra kartı çevirirsiniz.
• Arka yüzde anlam, çekimler ve kelimenin geçtiği ayetler mealiyle birlikte gösterilir.
• Tekrar, Zor, İyi ya da Kolay ile cevap verirsiniz. FSRS aralıklı tekrar algoritması her kelimeyi tam unutmak üzereyken yeniden karşınıza çıkarır.

ÖZELLİKLER
• Yaklaşık 4.700 kelime, Kur'an'daki sıklık sırasıyla
• Seviye tespiti: daha önce Arapça çalıştıysanız kısa bir test, bildiğiniz kelimeleri yeni kelimeler arasından çıkarır
• Örnek ayetler: kelime ayette işaretli, altında Elmalılı Hamdi Yazır'ın sadeleştirilmiş meali
• Kıraat: örnek ayetleri kâri Mishary Rashid Alafasy'den dinleme, okunan kelime ayette işaretlenir; ayet ilk dinleyişte iner, sonra internetsiz de çalar
• el-Müfredât: Râğıb el-İsfahânî'nin Kur'an sözlüğünden kelimeyle ilgili bölüm ve Türkçe çevirisi
• Çekim tabloları, kök ve Kur'an'da geçme sayıları
• Istılahat: kart türlerini ve gramer terimlerini açıklayan aranabilir sözlük
• Nasıl kullanılır: uygulamayı örnek bir kelime üzerinde gösteren kısa rehber
• İlerleme: öğrenilen kelime yüzdesi, metin kapsamı, son 30 günün grafiği ve çalışma serisi
• İstatistik: miladi ve hicrî aylarla çalışma takvimi, önümüzdeki 30 günün tekrar tahmini ve tahmini bitiş tarihi
• Bildiğiniz kelimeleri askıya alma
• Günlük yeni kelime sayısı, hedef hatırlama oranı ve yeni kelimelerin tekrarlara göre sırası ayarlanabilir
• "Bugün daha fazla yeni kelime" ile o günün sınırını artırma
• Açık ve koyu tema; Arapça ve Latin harfli yazı için ayrı yazı boyutu
• Arapça, Türkçe anlam ya da köke göre arama
• Çevrimdışı çalışır; kelime listesi düzeltilip genişledikçe yenisi uygulama güncellemesi beklemeden iner
• İlerlemenizi dosyaya yedekleme ve başka bir telefona taşıma

GİZLİLİK
Hesap açmanız gerekmez. Reklam, analiz ya da izleme yoktur. Çalışma kayıtlarınız yalnızca telefonunuzda durur.

KAYNAKLAR
Kur'an metni: Tanzil Project (Uthmani 1.0.2, CC BY-ND 3.0), değiştirilmeden kullanılmıştır. Morfoloji: Quranic Arabic Corpus. Meal: Elmalılı Muhammed Hamdi Yazır, Hak Dini Kur'an Dili (sadeleştirilmiş). Kelime açıklamaları: Râğıb el-İsfahânî, el-Müfredât fî Garîbi'l-Kur'ân. Kıraat: Mishary Rashid Alafasy (Hafs), kayıtlar everyayah.com'dan iner; kelime zamanları quran-align (Collin Fair, CC BY 4.0). Türkçe anlamlar ve çeviriler yapay zekâ yardımıyla hazırlanmıştır; gördüğünüz hataları bildirirseniz düzeltilir.

Uygulama açık kaynaklıdır (GNU GPLv3): github.com/fatihyaman661/kuran-kelimeleri-flashcard

Fatih Yaman ve Mevlüt Çelik tarafından geliştirilmiştir.
```

### Grafikler (`docs/play/`)

| Dosya | Play Console alanı |
|---|---|
| `ikon-512.png` | Uygulama simgesi (512×512) |
| `one-cikan-1024x500.png` | Öne çıkan grafik (1024×500) |
| `ekran-1-home.png` … `ekran-7-settings.png` | Telefon ekran görüntüleri (1080×1920, bu sırayla) |

Ekran görüntüleri uygulamanın gerçek ekranları; ana sayfadaki ilerleme (30 gün, %6,4) bir aylık örnek çalışma
geçmişiyle çekildi. Play, uzun kenarın kısa kenarın iki katını geçmesine izin vermediği için ham 1080×2400
görüntüler başlıklı 1080×1920 çerçevelere yerleştirildi.

## Uygulama içeriği (Politika → Uygulama içeriği)

| Beyan | Cevap |
|---|---|
| Gizlilik politikası | Yukarıdaki adres |
| Reklamlar | Hayır, reklam içermiyor |
| Uygulama erişimi | Tüm işlevler özel erişim gerektirmeden kullanılabilir |
| İçerik derecelendirmesi | Kategori: Referans, Haber veya Eğitim. Şiddet, cinsellik, küfür, uyuşturucu, kumar: hayır. Kullanıcılar arası etkileşim, konum paylaşımı, dijital satın alma: hayır. |
| Hedef kitle | 13–15, 16–17, 18 ve üzeri (13 yaş altı seçilirse Aileler politikası devreye girer). Çocuklara hitap ediyor mu: hayır. |
| Haber uygulaması | Hayır |
| Veri güvenliği | Uygulama kullanıcı verisi toplamıyor ve paylaşmıyor → "Hayır". (Deste güncellemesi ve everyayah.com'dan inen ayet sesleri isteğe kimlik eklemez; Android yedeği Google'ın hizmetidir, geliştirici toplamaz.) |
| Reklam kimliği | Kullanmıyor (manifestte `AD_ID` izni yok; izinler `INTERNET`, günlük hatırlatma için `POST_NOTIFICATIONS` ve `RECEIVE_BOOT_COMPLETED`) |
| Devlet uygulaması / Finans / Sağlık | Hayır |

Senkron (Google ile giriş) yayına alınırsa veri güvenliği formu ve gizlilik politikası yeniden doldurulmalı.

## Sürüm notları

### 1.2.0 (versionCode 9)

```
• 1015 kelimenin kartında görsel; tek tek ya da Ayarlar'dan tümüyle gizlenebilir.
• Örnek ayetleri Mishary Rashid Alafasy'nin kıraatiyle dinleyebilirsiniz.
• Günlük hatırlatma: Ayarlar'dan açılır, saatini siz seçersiniz.
• Örnek bir kelime üzerinde gösteren daha kısa rehber.
• Günün kelimeleri bitince çalışmanın bitmemesi sorunu düzeltildi.
• Gün sonu ekranında yeni görseller, Hz. Sâlih için ayrı kart.
```

### 1.1.0 (versionCode 8)

```
• Örnek ayetlerin mealinde, kelimenin Türkçe karşılığı da yeşil vurgulanıyor.
• Yalnızca cinsiyeti farklı olan dişil kelimeler eril kartlarla birleştirildi.
• el-Müfredât alıntılarında ve kelime listesinde düzeltmeler.
```

### 1.1.0 (versionCode 7) — ilk üretim sürümü

```
İlk sürüm:
• Kur'an'daki yaklaşık 4.700 kelime, sıklık sırasıyla ve FSRS aralıklı tekrarla
• Örnek ayetler ve mealleri, el-Müfredât, çekim tabloları
• Seviye tespiti, Nasıl kullanılır rehberi ve Istılahat
• İlerleme ve istatistik ekranları, açık ve koyu tema
• Çevrimdışı çalışır, hesap gerekmez
```

### 1.1.0 (versionCode 3)

```
• Açık tema: Ayarlar → Görünüm'den Sistem, Açık veya Koyu seçilebilir.
• İstatistik ekranı: çalışma takvimi (miladi ve hicrî aylarla), önümüzdeki 30 günün tekrar tahmini ve tahmini bitiş tarihi.
• Çalışırken açılan kart X tuşuyla ya da geri hareketiyle yeniden kapatılabilir.
```

### 1.0.0 (versionCode 1)

```
İlk sürüm: Kur'an'daki 4.858 kelime, FSRS ile aralıklı tekrar, örnek ayetler ve el-Müfredât, çekim tabloları, ilerleme grafikleri, kelimeyi askıya alma, ayarlanabilir kart sırası ve yazı boyutu.
```

## Yayın

1. **Yükleme anahtarı** (bir kez): `~/keys/kuran-kelimeleri-upload.jks`. Proje kökündeki `keystore.properties`
   bu dosyayı gösterir (depoya girmez). Anahtarı ve şifresini yedekleyin; Play Uygulama İmzalama açık olduğu için
   kaybolursa Play Console'dan sıfırlanabilir, ama bu günler sürer.
2. **Derleme:** `./gradlew :app:bundleRelease` → `app/build/outputs/bundle/release/app-release.aab`
3. **Kapalı test:** Kişisel geliştirici hesaplarında (13 Kasım 2023'ten sonra açılmış) üretime çıkmadan önce
   en az 12 test kullanıcısıyla 14 gün kesintisiz kapalı test şart. Test → Kapalı test → yeni kanal, test
   kullanıcılarının e-posta listesi, AAB'yi yükle, sürüm notunu yaz, incelemeye gönder.
4. **Üretim erişimi:** 14 gün dolunca Kontrol paneli → "Üretim erişimine başvur".
5. **Sonraki sürümler:** `app/build.gradle.kts` içinde `versionCode`'u bir artırın (`versionName` isteğe bağlı).
   Play aynı `versionCode`'u ikinci kez kabul etmez.
