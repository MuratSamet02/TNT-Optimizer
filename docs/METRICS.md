# Kullanım istatistiği (bStats)

TNT Optimizer, isteğe bağlı olarak [bStats](https://bstats.org) kullanabilir. Varsayılan olarak **kapalıdır** ve hiçbir veri göndermez.

## Etkinleştirme (proje sahibi)
1. bstats.org'da hesap açıp "Add plugin" ile **TNTOptimizer**'ı kaydet; sana bir **plugin ID** verilir.
2. `paper/src/main/resources/config.yml` içinde `metrics-plugin-id: 0` değerini aldığın ID ile değiştir.
3. Release'teki Paper jar'ı bStats'lı derleme başarılı olduysa bStats'ı içerir (Actions özetinde "bStats'li derleme kullaniliyor" notu görünür).

## Gizlilik
- bStats yalnızca anonim sayıları (sunucu sayısı, oyuncu sayısı, Java/sunucu sürümü vb.) gönderir.
- Her sunucu sahibi `plugins/bStats/config.yml` dosyasında `enabled: false` yaparak **tamamen kapatabilir**; bu durumda hiçbir şey gönderilmez.
- README'de kullanıcıları bilgilendir.
