# Nunidle

Android için geliştirilmiş, tek kişilik ve gerçek zamanlı iki kişilik oynanabilen kelime tahmin oyunu. Oyuncu gizli kelimeyi en fazla 6 denemede bulmaya çalışır. Düello modunda iki oyuncu birbirine gizli kelime seçer ve aynı anda tahmin eder.

Ostim Teknik Üniversitesi, Bilgisayar Mühendisliği, Mobil Sistemlerde Uygulama Geliştirme dersi final projesi.

**Geliştiren:** Nuray Üçüncü (230206040)

## Özellikler

- **Tek kişilik oyun:** Türkçe ve İngilizce, 3-11 harf arası kelimeler, zor mod
- **Yolculuk:** 3 harften 11 harfe ilerleyen 9 seviye ve rekor
- **Düello:** en fazla 3 raundluk maç, rakibin ilerlemesini canlı görme
- **Maçtan ayrılma:** ayrılan oyuncu 30 saniye içinde dönmezse maçı kaybeder
- **Arkadaşlar:** kodla ekleme, odaya davet, karşılıklı skor
- **İstatistikler:** kazanma yüzdesi, seri, tahmin dağılımı
- **Hesap:** e-posta ve şifreyle giriş, e-posta doğrulama
- **Ayarlar:** açık ve koyu tema, renk körü modu, Türkçe ve İngilizce arayüz

## Kullanılan Teknolojiler

| Teknoloji | Kullanım amacı |
| --- | --- |
| Kotlin | Geliştirme dili |
| Jetpack Compose, Material 3 | Arayüz ve animasyonlar |
| ViewModel, StateFlow | Ekran durumunun yönetimi |
| Coroutines, Flow | Asenkron işlemler ve canlı veri akışı |
| Firebase Authentication | Kayıt, giriş, e-posta doğrulama |
| Firebase Realtime Database | Odalar, istatistikler, arkadaşlar, davetler |
| DataStore | Telefonda saklanan ayarlar |

## Mimari

Proje MVVM mimarisiyle geliştirilmiştir.

```text
Ekran (Compose)  ->  ViewModel (StateFlow)  ->  Repository  ->  Firebase / DataStore / assets
```

| Klasör | İçeriği |
| --- | --- |
| `data` | Veriye erişen Repository sınıfları |
| `model` | Veri sınıfları ve oyun kuralları |
| `ui` | Ekranlar, ViewModel ve UiState sınıfları |
| `assets` | Türkçe ve İngilizce kelime listeleri |

## Kurulum ve Çalıştırma

**Gereksinimler:** güncel Android Studio, Android 8.0 (API 26) veya üzeri emülatör ya da telefon, internet bağlantısı.

1. Projeyi indirin:

   ```bash
   git clone https://github.com/nurayucuncu/wordle_game.git
   ```

2. Klasörü Android Studio ile açın ve Gradle eşitlemesinin bitmesini bekleyin.

3. `google-services.json` dosyası güvenlik nedeniyle depoya eklenmemiştir. Kendi Firebase projenizi bağlamak için:
   - [Firebase Console](https://console.firebase.google.com) üzerinde bir proje oluşturun.
   - **Authentication** bölümünde **Email/Password** yöntemini açın.
   - **Realtime Database** oluşturun, **Rules** sekmesine `database.rules.json` dosyasının içeriğini yapıştırıp **Publish** deyin.
   - `com.example.wordle` paket adıyla bir Android uygulaması ekleyin.
   - İndirdiğiniz `google-services.json` dosyasını `app` klasörüne koyun.

4. Bir emülatör veya telefon seçip **Run** düğmesine basın.

Düelloyu denemek için uygulamayı iki cihazda, iki farklı hesapla açın.
