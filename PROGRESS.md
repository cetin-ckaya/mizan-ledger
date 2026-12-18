# İlerleme Kaydı

## Gün 37 — 2026-12-18 (Faz 1, Hafta 6)
**Yapıldı:** Gün 36'nın isim düzeltmeleri ayrı commit (`lockAccount`, `lockedId`, `if (!fromInternal)`, yorum). `ConcurrentTransferTest.concurrentTransfersDoNotOverdrawAccount`'tan `@Disabled` kaldırıldı, test içeriği değişmedi: kilitsiz 10/8/10 kabul (−900/−700/−900) → kilitle her koşuda **1 kabul, bakiye 0** (üst üste 4 koşu). Yeni test `concurrentRetriesWithSameKeyCreateOneTransfer`: 100 TL'lik hesaptan aynı key ile aynı anda 20 istek; hepsi başarılı cevap alıyor, `Set<Long>` ile toplanan `entryId`'ler tek, bakiyeler 0/100. Gün 36'daki "kilit idempotency kontrolünden önce" kararı testle kanıtlandı. Bütün set: 21 test, 0 hata, 0 atlanan.
**Commit:** `refactor: rename lockedAccount to lockAccount and reuse fromInternal`, `test: enable concurrent transfer test and cover concurrent retries with the same key`
**Takıldığı yer:** `Callable<Long>` (işin dönüş tipi) ve cevaptan `entryId()` almak. İlk denemede key yerine yine rastgele UUID kullanıldı, `Set` oluşturulmadı (`new HashSet<>()`), `entryIds.add(tasks)` (liste yerine `result.get()`). Kontrol satırlarını kullanıcının isteğiyle asistan yazdı.
**Oracle kontrol listesi:** —
**Sıradaki:** Gün 38 — İki SQLcl oturumu aç, kilit beklemeyi gözle **[Oracle D2]**.
**Not:** Bir oturumda Docker kapalıyken testler çalıştırılamadı; Testcontainers için Docker Desktop açık olmalı.

## Gün 36 — 2026-12-17 (Faz 1, Hafta 6)
**Yapıldı:** `feature/locking` branch'i. Pesimistik kilit: `AccountRepository.lockById` (native `SELECT account_id ... FOR UPDATE`, `Optional<Long>`), `AccountService.lockAccount` (`Propagation.MANDATORY`), `TransferService.transfer` kaynak hesabı idempotency kontrolünden ve bakiye okumasından önce kilitliyor. INTERNAL kaynak (Kasa) kilitlenmiyor. Bütün set: 20 test, 0 hata, 1 atlanan.
**Commit:** `feat: lock source account row before checking balance`
**Takıldığı yer:** `fromInternal`'ın nereye taşınacağı (değişken tanımından önce kullanılamaz). `lockById` önce `Optional<Account>` yazıldı → `Optional<Long>` (dönüş tipini SELECT listesi belirler; Gün 25'te de olmuştu). Kilidin idempotency'den önce olma nedenini asistan açıkladı.
**Oracle kontrol listesi:** D1 ✔
**Sıradaki:** Gün 37 — `ConcurrentTransferTest`'ten `@Disabled`'ı kaldır; test değişmeden geçmeli.
**Not:** Kilidin race condition'ı kapattığı henüz testle kanıtlanmadı (Gün 37). Kasa kilitlenmediği için aynı key ile eşzamanlı iki NAKIT isteğinde çift kaydı sadece `idempotency_key` UNIQUE kısıtı engeller; ikinci istek ilk sonucu değil hata alır.

## Gün 35 — 2026-12-17 (Faz 1, Hafta 6) — AŞAMA T BİTTİ
**Yapıldı:** CI log'unda 20 testin koştuğu ve Oracle konteynerinin runner'da açıldığı kullanıcı tarafından doğrulandı. README'ye `main`'i gösteren CI rozeti eklendi. PR #6 (`ci/github-actions` → `main`) → merge commit `d439bc0`, branch silindi.
**Aşama T bitti kriteri:** `mvn verify` gerçek Oracle'a karşı yeşil ✔, her push'ta testler GitHub'da koşuyor ✔.
**Commit:** `docs: add CI status badge to README`
**Takıldığı yer:** —
**Oracle kontrol listesi:** —
**Sıradaki:** Gün 36 — `feature/locking` branch'i. `SELECT ... FOR UPDATE` ile kaynak hesabı kilitle **[Oracle D1]**.
**Not:** PR, pull_request koşusu bitmeden merge edildi (aynı commit'in push koşusu yeşildi). Bundan sonra merge'den önce bütün check'ler beklenecek.

## Gün 34 — 2026-12-17 (Faz 1, Hafta 6)
**Yapıldı:** `ci/github-actions` branch'i, `.github/workflows/ci.yml`: her branch'te push, her PR ve elle başlatmada `ubuntu-latest` üzerinde Java 21 (temurin, Maven cache) ile `./mvnw --batch-mode verify`. `permissions: contents: read`, 20 dk timeout. İlk koşu yeşil, toplam ~1,5 dk. Secret tanımlanmadı: veritabanını Testcontainers açıyor, bağlantı bilgisi `@ServiceConnection`'dan geliyor.
**Commit:** `ci: run maven verify on every push and pull request`
**Takıldığı yer:** `on.push.branches` filtresinin kaldırılması (asistan yaptı, açıkladı). Testcontainers'ın CI'da neden yeterli olduğunu kullanıcı doğru açıkladı.
**Oracle kontrol listesi:** —
**Sıradaki:** Gün 35 — CI log'unda Testcontainers'ı doğrula, README'ye rozet, PR ve merge **→ AŞAMA T BİTTİ**.
**Not:** PR açıkken push atılınca CI iki kez koşar (push + pull_request); bilinçli kabul edildi.

## Gün 33 — 2026-12-16 (Faz 1, Hafta 5 değerlendirme)
**Yapıldı:** PR #5 (`test/integration` → `main`; açıklamayı asistan yazdı) → merge commit `3fab0f8`, branch GitHub'da ve yerelde silindi. `@Disabled` gerekçesi PR'dan önce İngilizce ve açılma koşuluyla düzeltildi (`4342a5a`).
**Commit:** `Merge pull request #5 from cetin-ckaya/test/integration` (bu kayıt `ci/github-actions`'ın ilk commit'ine girecek)
**Hafta 5 değerlendirmesi:** Planlanan her şey (Gün 27–32) bitti, sarkan madde yok. Aşama 1 bitti, testler Testcontainers ile gerçek Oracle'a karşı koşuyor (20 test, 1 atlanan). Race condition testle gösterildi ve analiz edildi. Tekrar eden hatalar: yanlış IntelliJ import/sınıf seçimi, testlerde kontrollerin ilk turda eksik kalması. Kullanıcı artık iskelet olmadan, görev listesiyle yazıyor.
**Takıldığı yer:** Haftanın sorusunda olması gereken davranış anlatıldı, −900'ün nedeni anlaşılmamıştı. Banka gişesi benzetmesinden sonra kontrol sorusu doğru cevaplandı: 250 TL'den 5 × 100 → kilitsiz 5 geçer / −250, kilitli 2 geçer / 50.
**Oracle kontrol listesi:** A1–A5 ✔, B1 ✔, B2 ✔, B3 (O) ✔, E4 ✔
**Sıradaki:** Gün 34 — `ci/github-actions` branch'i. GitHub Actions workflow'u: `mvn verify`.
**Not:** Gün 36'da kilidi anlatırken aynı gişe benzetmesine dön.

## Gün 32 — 2026-12-16 (Faz 1, Hafta 5)
**Yapıldı:** Gün 31'deki race condition analiz edildi, `concurrentTransfersDoNotOverdrawAccount` gerekçesiyle `@Disabled`. Bütün set: 20 test, 0 hata, 1 atlanan, BUILD SUCCESS.
**Analiz:**
- *Yarış nerede:* `TransferService.transfer` içinde `ledgerService.getBalance(source.id())` (okuma) ile `ledgerService.postTransfer(...)` + commit (yazma) arası. Bu aralıkta başka bir transfer de aynı eski bakiyeyi okursa ikisi de geçer (check-then-act).
- *`@Transactional` neden korumadı:* Atomiklik verir, sıraya sokmaz. READ COMMITTED'da commit edilmemiş satırlar başka transaction'lara görünmez.
- *Defter bozuldu mu:* Hayır. Geçen her transfer bir D, bir C yazdı; `SUM(D) - SUM(C) = 0`. Bozulan kural "müşteri hesabı eksiye düşmez". Yani defter dengesi tek başına yeterli bir kontrol değil.
- *İşe yaramayan çözümler:* bakiyeyi yazmadan önce tekrar okumak (aralığı daraltır, kapatmaz); `synchronized` (kilit metot bitince, commit'ten önce bırakılır; ayrıca sadece tek JVM'i korur).
- *Seçilen yön:* kaynak hesap satırını bakiyeyi okumadan önce veritabanında kilitlemek (`SELECT ... FOR UPDATE`, Gün 36), sonra `@Version` ile karşılaştırmak (Hafta 7).
**Commit:** `test: disable concurrent transfer test until row locking is added`
**Takıldığı yer:** Analiz sorularını kullanıcının isteğiyle asistan cevapladı. Kullanıcı 2. soruda sadece bir transferin geçtiğini sanıyordu (gerçekte 8–10). `@Disabled` gerekçesi önce parantez içine değil yoruma yazıldı.
**Oracle kontrol listesi:** —
**Sıradaki:** Gün 33 — **Değerlendirme.** Hafta 5 PR'ı (`test/integration` → `main`), merge.
**Not:** Gün 37'de `@Disabled` kaldırılacak; test tek satırı değişmeden geçmeli. Kullanıcı analizi bir kez kendi cümleleriyle anlatmalı (Gün 33'te sorulacak).

## Gün 31 — 2026-12-16 (Faz 1, Hafta 5)
**Yapıldı:** `transfer/ConcurrentTransferTest.concurrentTransfersDoNotOverdrawAccount`: 100 TL'lik hesaptan 20 thread ile aynı anda 20 × 100 TL HAVALE (`ExecutorService`, `invokeAll`, `Future<Boolean>`). Sınıfta bilerek `@Transactional` yok: diğer thread'ler commit edilmemiş hesabı göremezdi. Beklenen: 1 kabul, kaynak 0, hedef 100. **Gözlenen: test kırmızı, hesap eksiye düşüyor.** Üç koşu: 10 kabul / −900, 8 kabul / −700, 10 kabul / −900. Bütün set: 20 test, 1 hata (sadece bu test, beklenen).
**Commit:** `test: add concurrent transfer test that exposes overdraft race`
**Takıldığı yer:** `tasks.add(...)` kapanış parantezi. `InterruptedException` boş catch ile yutuluyordu → imzada `throws Exception`. Lambda'da `catch (Exception)` beklenmeyen hataları "reddedildi" sayıyordu → `IllegalStateException`. Sonuç listesini dolaşıp `true` sayma.
**Oracle kontrol listesi:** —
**Sıradaki:** Gün 32 — Race condition analizi; test `@Disabled`, gerekçesi yorumda.
**Not:** Branch şu an bilinçli olarak kırmızı; PR'dan önce (Gün 32) `@Disabled` eklenecek. Kabul sayısının 10'u aşmamasının muhtemel nedeni HikariCP'nin varsayılan 10 bağlantısı (ayrıca denenmedi). Test Testcontainers veritabanına kalıcı (commit'li) veri yazıyor; konteyner her koşuda sıfırdan kurulduğu için sorun değil.

## Gün 30 — 2026-12-16 (Faz 1, Hafta 5)
**Yapıldı:** `transfer/TransferTypeRulesTest` (8 test). `serviceAt(LocalDateTime)` yardımcı metodu `TransferService`'i `Clock.fixed` (Europe/Istanbul) ile elle kuruyor, böylece testler çalıştığı günden ve saatten bağımsız. EFT: hafta içi 10:30 geçer, cumartesi 10:30 ret, 08:30 geçer (sınır dahil), 17:30 ret (sınır hariç). FAST: tam 300000 geçer, 300000.01 → `IllegalArgumentException`. Hesap limiti: HAVALE için 500 limit; 500 geçer, 501 → `IllegalStateException`. Ret testlerinde mesaj birebir ve kaynak bakiyesinin değişmediği kontrol ediliyor. Limit için API olmadığından `setTransferLimit` yardımcı metodu `JdbcTemplate` ile `account_limit`'e satır ekliyor (test transaction'ında, rollback oluyor). "Ledger toplamı sıfır" maddesi Gün 27'deki `RandomTransferTest` ile zaten karşılanıyor. Bütün set: `mvnw test` → **19 test, 0 hata, BUILD SUCCESS** (1 dk 38 sn).
**Commit:** `test: cover EFT hours, FAST limit and account transfer limits`
**Takıldığı yer:** Servisi elle kurmanın nedeni ve `LocalDateTime` → `Instant` dönüşümü (`atZone(...).toInstant()`). `ZoneId.systemDefault()` kullanılmıştı. "Hafta içi" testinde cumartesi tarihi (19 Aralık) vardı. Yardımcı metoda `@Test` kondu. `jdbcTemplate.update`'e `?` değerleri verilmedi. `IllegalStateException` yerine `HttpClientErrorException` seçildi. Mesajlar ilk turda yarım yazıldı (FAST ve hesap limiti). Production sabiti `FAST_MAX_AMOUNT` teste import edilmeye çalışıldı (private; beklenen değer testte elle yazılmalı). EFT ret/sınır testlerini (3 adet) kullanıcının isteğiyle asistan yazdı.
**Oracle kontrol listesi:** —
**Sıradaki:** Gün 31 — Eşzamanlılık testi: aynı hesaptan 20 paralel transfer (`ExecutorService`). Muhtemelen başarısız olacak; beklenen sonuç.
**Not:** Konteyner paylaşımı doğrulandı: 7 test sınıfı için tek Oracle konteyneri açılıyor (Gün 28'deki açık soru kapandı). `setTransferLimit` IntelliJ'de kırmızı görünüyor ama Maven'da derleniyor ve geçiyor. Testler için Docker Desktop açık olmalı. EFT kuralında resmi tatiller hâlâ yok.

## Gün 29 — 2026-12-15 (Faz 1, Hafta 5)
**Yapıldı:** `TransferServiceTest`'e yardımcı metot `openAccountWithBalance(String iban, BigDecimal amount)` (VADESIZ/TRY hesap açar, tutar `> 0` ise Kasa'dan NAKIT yatırır); mevcut 3 test buna geçirildi. 3 yeni test: `insufficientBalanceIsRejectedWithoutTrace` (100 TL'den 150 → `IllegalStateException`, mesaj "Insufficient balance" birebir, bakiyeler 100/0 değişmedi, `findByIdempotencyKey(key).isEmpty()`), `transferAllBalance` (sınır değer: 100'den tam 100 → 0/100), `rejectedTransferDoesNotConsumeIdempotencyKey` (150 reddedilir → NAKIT 100 yatırılır → aynı key ve içerikle tekrar → geçer, 50/150, key artık kayıtlı). Kullanıcı tasarım sorusunu doğru cevapladı: B, key sadece başarılı transferle aynı transaction'da `journal_entry`'ye yazılıyor. İlk kez görev listesi formatıyla (iskelet yok) çalışıldı.
**Commit:** `test: cover insufficient balance, exact balance and key reuse after rejection`
**Takıldığı yer:** Yardımcı metotta `amount != null` (sıfır tutarda DB check hatası) → `compareTo(ZERO) > 0`; isim `createAccount` → `openAccountWithBalance`. Testlerde ilk turda doğrulama adımları eksik bırakıldı (mesaj, iz kontrolleri, sınır testinin bakiyeleri). `assertEquals(0, x.compareTo(y))` neden `0` sorusu → compareTo işaret tablosu. `assertEquals(0, boolean)` ve `assertTrue(true  ...)` → assertion türleri özeti (sayı / BigDecimal / boolean). Mesaj metnini bulamadı → Ctrl+Shift+F önerildi.
**Oracle kontrol listesi:** —
**Sıradaki:** Gün 30 — Testler: ledger toplamı sıfır, transfer tipi kuralları (`Clock.fixed` ile EFT, FAST limiti, hesap limiti).
**Not:** Mockito "self-attaching / dynamic agent" uyarıları zararsız (gelecek JDK'larda Maven'da `-javaagent` tanımı gerekecek). `insufficientBalanceIsRejectedWithoutTrace`'te değişken adları hâlâ `account`/`account2` (öneri: `source`/`target`). Aynı key'in önce 409 sonra 201 alabilmesi bilinçli trade-off (MULAKAT.md'de).

## Gün 28 — 2026-12-14 (Faz 1, Hafta 5)
**Yapıldı:** Testcontainers. `pom.xml`: `spring-boot-testcontainers`, `testcontainers-junit-jupiter`, `testcontainers-oracle-free` (test scope, sürümler Spring Boot parent'tan; Testcontainers 2.0.5). `src/test/.../TestcontainersConfiguration`: `@TestConfiguration(proxyBeanMethods = false)`, `@Bean @ServiceConnection OracleContainer("gvenzl/oracle-free:23")`. 6 test sınıfının hepsine `@Import(TestcontainersConfiguration.class)`. Geliştirme Oracle'ı kapalıyken (`docker compose stop`) ve `DB_PASSWORD` tanımlı olmayan bir terminalde `.\mvnw test` → **8 test, 0 hata, BUILD SUCCESS** (~2,5 dk; konteyner açılışı + V1–V7 migration sıfırdan). CI ortamının birebir benzeri.
**Commit:** `test: run integration tests against Oracle via Testcontainers`
**Takıldığı yer:** Konfigürasyon sınıfına `TestConfiguration` adı verildi (annotation'ı gölgeledi, tam paket adı gerekti) ve üstüne `@SpringBootTest` kondu → `TestcontainersConfiguration` olarak yeniden adlandırıldı. `@Import(Testcontainers.class)`: IntelliJ kütüphanenin annotation'ını seçti (6. yanlış otomatik seçim) → test `localhost:1521`'e gitti, ORA-12541. `MizanApplicationTests`'e `@Import` unutuldu → "Failed to load ApplicationContext". Ortam sorunu (asistan çözdü): `gvenzl/oracle-free:23-slim-faststart` bu makinede açılmıyor (`SP2-0667: Message file not found`, exit 1) → `gvenzl/oracle-free:23` (açılış 30–90 sn). Bozuk imaj kullanıcı tarafından silindi.
**Oracle kontrol listesi:** E4 ✔
**Sıradaki:** Gün 29 — Testler: idempotency, yetersiz bakiye.
**Not:** Geliştirme Oracle'ı `docker compose stop` ile kapalı; Swagger için `docker compose up -d`. `docker-compose.yml` hâlâ etiketsiz `gvenzl/oracle-free` (latest) kullanıyor; testlerdeki `:23` ile hizalamak düşünülebilir. Konteyner paylaşımı (context cache) için "Creating container" sayısı teyit edilmedi. `RandomTransferTest`'te fazladan boş satırlar var (kozmetik).

## Gün 27 — 2026-12-14 (Faz 1, Hafta 5) — AŞAMA 1 BİTTİ
**Yapıldı:** `test/integration` branch'i. `LedgerLineRepository`: `ledgerImbalance()` (bütün defter `SUM(D) - SUM(C)`, `NVL`) ve `countUnbalancedEntries()` (`GROUP BY entry_id HAVING SUM(...) <> 0`, dış `COUNT(*)`). `transfer/RandomTransferTest` (`@SpringBootTest @Transactional`, `new Random(42)`): 10 hesap × Kasa'dan NAKIT 1000, sonra 1000 rastgele HAVALE (rastgele kaynak, farklı hedef, `BigDecimal.valueOf(1..49999, 2)` = 0,01–499,99 TL; `IllegalStateException` → reddedildi sayılır). Sonuç: **824 kabul, 176 ret**. Dört invariant yeşil: defter farkı 0, dengesiz fiş 0, hiçbir hesap eksi değil, 10 hesabın toplamı 10000 (para korunuyor).
**Aşama 1 bitti kriteri:** 1000 rastgele transfer sonrası `SUM(D) - SUM(C) = 0` ✔ (bugün), aynı key ile 10 istek = 1 işlem ✔ (Gün 21).
**Commit:** `test: verify ledger invariants after 1000 random transfers`
**Takıldığı yer:** `ACCOUNT_COUNT = 100` (10 olacaktı), ikinci döngü `TRANSFER_COUNT` yerine `ACCOUNT_COUNT` ile dönüyordu (yine "çalışır ama yanlış" ailesi), `TransferRequest`'e IBAN yerine `AccountResponse` verildi, `println` döngü içindeydi, dengesiz fiş kontrolünde yanlış metot (`ledgerImbalance`), "eksiye düşmedi" kontrolü ilk turda unutuldu. `assertEquals` ve `BigDecimal` için `compareTo` ile `Long` için doğrudan karşılaştırma farkı (scale) yeniden anlatıldı.
**Oracle kontrol listesi:** —
**Sıradaki:** Gün 28 — **[V]** "Testcontainers Spring Boot tutorial". Gerçek Oracle'a karşı ilk entegrasyon testi **[Oracle E4]**.
**Not:** Test şu an geliştirme veritabanına karşı koşuyor (rollback ile iz bırakmıyor); Testcontainers'a Gün 28'de geçilecek. Tüm transferler tek transaction'da ve sıralı; eşzamanlılık bu testte yok (Gün 31). Test `balanceOf` (repository) ve `getBalance` (service) karışık kullanıyor; servise birleştirilmesi önerildi.

## Gün 26 — 2026-12-12 (Faz 1, Hafta 4 değerlendirme)
**Yapıldı:** PR #4 "Idempotent transfers, account statement and transfer type rules" (açıklamayı kullanıcının isteğiyle asistan yazdı; What / Why / How to verify / Known limitations) → merge commit `b44c92f`, branch GitHub'da ve yerelde silindi, `fetch --prune` yapıldı.
**Commit:** `Merge pull request #4 from cetin-ckaya/feature/statement` (bu kayıt `test/integration`'ın ilk commit'ine girecek)
**Hafta 4 değerlendirmesi:** Planlanan her şey (Gün 20–25) bitti, sarkan madde yok. Idempotency ("10 istek = 1 işlem", Aşama 1 kriteri) testle kanıtlandı. Ekstre: JOIN, self-join, sayfalama, yürüyen bakiye. Transfer tipleri TCMB değerleriyle gerçek kurallara bağlandı. Tekrar eden hatalar: gelen parametre yerine başka değer kullanmak (`LocalDate.now()` / `to`), isim harf hataları (projection getter'ları, `StatmentLine`, büyük harfli parametre), kalıbı kopyalayıp içeriği uyarlamamak (`Optional<Account>`, `HAVALE` koşulu), boolean operatör (`&&` / `||`), IntelliJ auto-import (5 + yanlış dosyaya sızan import). SQL'i kullanıcı tercihiyle asistan yazıyor; mantığı anlıyor (filtre tuzağı sorusunu doğru cevapladı) ama SQLcl'de çalıştırma adımları atlanıyor. Kullanıcının "en çok ne zorladı / iş miktarı" cevabı alınmadı.
**Oracle kontrol listesi:** A1–A5 ✔, B1 ✔, B2 ✔, B3 (O) ✔
**Sıradaki:** Gün 27 — `test/integration` branch'i. 1000 rastgele transfer üreten test ve `SUM(D) - SUM(C) = 0` kontrolü **→ AŞAMA 1 BİTTİ**.
**Not:** PR açıklamasını yine asistan yazdı; kullanıcıya yüksek sesle okuyup kendi cümleleriyle anlatabilmesi önerildi. Hafta 5 test haftası: ekstre ve tip kuralları (`Clock.fixed` ile EFT) testleri Gün 29–30'da.

## Gün 25 — 2026-12-12 (Faz 1, Hafta 4)
**Yapıldı:** Transfer tipi kuralları. Güncel değerleri kullanıcı TCMB'den buldu: FAST işlem başına üst limit 300.000 TL (TCMB duyurusu DUY2026-36: https://www.tcmb.gov.tr/wps/wcm/connect/TR/TCMB+TR/Main+Menu/Duyurular/Basin/2026/DUY2026-36), EFT hafta içi 08:30–17:30, resmi tatiller hariç (https://www.tcmb.gov.tr/wps/wcm/connect/TR/TCMB+TR/Main+Menu/Temel+Faaliyetler/Odeme+Sistemleri/Turkiyedeki+Odeme+Sistemleri/Elektronik+Fon+Transfer+%28EFT%29+Sistemi). `common/ClockConfig`: `Clock.system(ZoneId.of("Europe/Istanbul"))` bean'i; `TransferService` `Clock`'u constructor'dan alıyor (testte `Clock.fixed` verilebilir). Kurallar (sıra: ucuzdan pahalıya, bakiye sorgusundan önce): EFT hafta sonu veya `[08:30, 17:30)` dışı → `IllegalStateException` 409; FAST > `FAST_MAX_AMOUNT` (300000) → `IllegalArgumentException` 400; hesaba özel limit aşılırsa → 409. V7 `account_limit` (bileşik PK `(account_id, transfer_type)`, FK, tip ve tutar check'leri). `AccountRepository.findTransferLimit` native, `Optional<BigDecimal>`; `AccountService.findTransferLimit(Long, String)` (enum ledger paketinde olduğu için account paketine String geçiyor, `.name()`). Swagger: 171'e FAST limiti 500 (SQLcl), EFT 10 → 409 (cumartesi), FAST 400000 → 400, FAST 600 → 409, FAST 500 → 201, HAVALE 300 → 201; testler yeşil.
**Commit:** `feat: enforce EFT hours, FAST limit and per-account transfer limits`
**Takıldığı yer:** Alan tipi `ClockConfig` (tarif) yerine `Clock` (ürün). EFT kuralı `HAVALE`'ye bağlanmıştı; `weekend && !inHours` → `||`. FAST sabiti `"300000,01"` (virgül → `NumberFormatException`, uygulama açılmazdı; ayrıca kapsayıcılık sabitte değil operatörde). Mesajda boşluklar tırnak dışında. `Optional<Account>` yerine `Optional<BigDecimal>`. Parametre adı `TransferType` (büyük harf). `LedgerLineRepository`'ye kullanılmayan `account.Account` / `Optional` importları sızmıştı (commit öncesi geri alındı).
**Oracle kontrol listesi:** —
**Sıradaki:** Gün 26 — **Değerlendirme.** Hafta 4 PR'ı (`feature/statement` → `main`), merge.
**Not:** Resmi tatiller EFT kuralında yok (bilinen sınırlama). FAST yalnızca TL'dir; para birimi kuralı eklenmedi. Hesap limiti işlem başına; günlük toplam limit yok. Limitler sadece SQL ile girilebiliyor (API yok). EFT kuralının `Clock.fixed` ile otomatik testi Gün 30'a (transfer tipi kuralları testleri). EFT/FAST gerçekte bankalar arası; burada hedef hesap aynı veritabanında, sadece iş kuralları modellendi.

## Gün 24 — 2026-12-12 (Faz 1, Hafta 4)
**Yapıldı:** Ekstreye yürüyen bakiye (`balanceAfter`). Window function: `SUM(CASE direction WHEN 'C' THEN amount ELSE -amount END) OVER (PARTITION BY account_id ORDER BY created_at, line_id ROWS BETWEEN UNBOUNDED PRECEDING AND CURRENT ROW)`. Sorgu iki aşamalı: `WITH account_lines` (CTE) hesabın bütün geçmişi üzerinden bakiyeyi hesaplar; tarih filtresi + `OFFSET/FETCH` dış sorguda, bakiyeden sonra. Pencere ve dış `ORDER BY` aynı. `StatementLine.getBalanceAfter()` (`BigDecimal`). Swagger: 170 → NAKIT 1000 / HAVALE 0; `page=1&size=1` → HAVALE tek başına `balanceAfter = 0` (sayfalamadan önce hesaplandığı kanıtlandı).
**Commit:** `feat: add running balance to account statement`
**Takıldığı yer:** Yok. Tuzak sorusunu (filtre pencereden önce çalışırsa bakiye yanlış başlar: −200 yerine 800) kullanıcı doğru cevapladı. Sorguyu asistan yazdı (kullanıcının SQL tercihi).
**Oracle kontrol listesi:** B2 ✔, B3 (O) ✔
**Sıradaki:** Gün 25 — Havale/EFT/FAST: ACCOUNT_LIMIT, FAST limiti, EFT saat kuralı. Güncel değerler TCMB'den.
**Not:** Video izlendi mi teyit edilmedi. İç sorgu her çağrıda hesabın bütün geçmişini tarıyor; büyük hesapta maliyetli (Hafta 8 indeks / Hafta 9 partition ölçümlerinde ele alınacak). Ekstre için otomatik test hâlâ yok.

## Gün 23 — 2026-12-12 (Faz 1, Hafta 4)
**Yapıldı:** Ekstreye tarih aralığı ve sayfalama. Sorgu: `e.booking_date >= :fromDate AND e.booking_date < :toExclusive` (yarı açık aralık, Oracle `DATE` saat taşıdığı için) + `OFFSET :offset ROWS FETCH NEXT :size ROWS ONLY`. Repository 5 parametre (`LocalDate` × 2, `int` × 2). `LedgerService.getStatement`: `from.isAfter(to)` / `page < 0` / `size` 1..`MAX_PAGE_SIZE` (100) dışı → `IllegalArgumentException` (400); `offset = page * size`; `toExclusive = to.plusDays(1)`. Controller: `@RequestParam` + `@DateTimeFormat(iso = ISO.DATE)`, `page` varsayılan 0, `size` varsayılan 20; `from`/`to` zorunlu. Swagger'da 7 senaryo (sayfa 0/1/2, aynı gün aralığı → 2 satır, boş aralık, `from > to` → 400, `size=500` → 400) beklendiği gibi.
**Commit:** `feat: add date range and pagination to account statement`
**Takıldığı yer:** `@Param` adına SELECT alias'ı (`"bookingDate"`) yazıldı, iki parametreye aynı isim → alias (Oracle → Java) ile `:param` (Java → Oracle) farkı anlatıldı. Parametre tipi `LocalDateTime` → `LocalDate`. `toExclusive = LocalDate.now().plusDays(1)` (kullanıcının `to`'su yok sayılıyordu; Gün 14'teki sabit 250 ile aynı hata ailesi). Ters mesaj ("from must be after to"), sabit tırnak içinde (`"...MAX_PAGE_SIZE"`), `final static` sırası, `size` varsayılanı 1.
**Oracle kontrol listesi:** —
**Sıradaki:** Gün 24 — **[V]** "SQL window functions tutorial". Ekstreye yürüyen bakiye **[Oracle B2]**.
**Not:** OFFSET sayfalaması derin sayfalarda yavaşlar (atlanan satırları yine okur); keyset sayfalaması Hafta 8 indeks ölçümlerinde konuşulabilir. Toplam satır sayısı / toplam sayfa dönülmüyor (istemci boş liste gelince durur). Filtre `booking_date` üzerinden, sıralama `created_at` üzerinden; ikisi şu an aynı gün ama valörlü işlemlerde ayrışabilir.

## Gün 22 — 2026-12-12 (Faz 1, Hafta 4)
**Yapıldı:** Hesap ekstresi. `LedgerLineRepository.statementOf`: 4 tablolu native JOIN (`ledger_line l` → `journal_entry e` → self-join `ledger_line o` (aynı entry, farklı line) → `account cp` = karşı IBAN), text block, çift tırnaklı alias'lar, `ORDER BY l.created_at, l.line_id`. `ledger/StatementLine` interface projection (getter adı = alias). `LedgerService.getStatement` (`readOnly`), `GET /accounts/{accountId}/statement` (`LedgerController`). Swagger: Kasa → 170 NAKIT 1000, 170 → 171 HAVALE 1000; 171'in ekstresi döndü. Boş `idempotencyKey` → 400 doğrulandı (validation çalışıyor).
**Commit:** `feat: add account statement endpoint with native join query`
**Takıldığı yer:** SQLcl adımı kullanıcının isteğiyle atlandı; SQL'i asistan yazdı (mantık anlatıldı, kullanıcı "anladım" dedi). Projection: `StatmentLine` (yazım), `getCounterPartyIban` / `getCreatedDate` (alias'la eşleşmeyen getter → sessiz `null`), `Direction` enum yerine `String`. 500 "Failed to write request": sebep ProblemDetail yüzünden logda yoktu → geçici `logging.level.org.springframework.web=DEBUG` → Oracle `DATE` → `LocalDateTime` (getter `LocalDate` idi), `TIMESTAMP WITH TIME ZONE` → `oracle.sql.TIMESTAMPTZ` (`SYS_EXTRACT_UTC` ile çözüldü). IntelliJ yanlış import (5. kez): `org.springframework.cglib.core.Local`. 19:12'deki bir transfer isteğinde logda key `null` bind edilmiş görünüyordu (servise ulaşmış); kontrollü tekrar denemede boş key → 400 geldi, o isteğin içeriği bilinmiyor.
**Oracle kontrol listesi:** B1 ✔
**Sıradaki:** Gün 23 — Ekstreye tarih aralığı ve sayfalama.
**Not:** Ekstrede tarihler `LocalDateTime` (`bookingDate` `T00:00:00` ile görünüyor), `createdAt` UTC. Bilinmeyen hesap için ekstre boş liste döner (404 değil; balance ile aynı sınırlama). Self-join her fişte tam 2 satır varsayıyor. Ekstreyi kanıtlayan bir test yok (Hafta 5 test günlerine). SQLcl'de sorguyu çalıştırma ve iki soru (`o.line_id <> l.line_id` silinirse? NAKIT satırında karşı IBAN?) açık kaldı.

## Gün 21 — 2026-12-06 (Faz 1, Hafta 4)
**Yapıldı:** Idempotency uygulandı. `TransferRequest.idempotencyKey` → `@NotBlank`. `JournalEntryRepository.findByIdempotencyKey` (derived, `Optional`). `ledger.RecordedTransfer` record + `LedgerService.findByIdempotencyKey` (`readOnly`; entry + satırlardan D = kaynak, C = hedef; `Optional.empty()` / `Optional.of(...)`). `TransferService.transfer`: hesaplar bulunduktan sonra, kurallardan ÖNCE kontrol (tekrar denemede bakiye vb. kurallar yeniden uygulanmasın): kutu doluysa kaynak/hedef ID (`equals`), tutar (`compareTo`), tip karşılaştırılır; farklıysa `IllegalStateException` → 409 "Idempotency key reused with a different request", aynıysa ilk `TransferResponse` (yeni işlem yok). Testler: mevcut çağrılara UUID key; `sameIdempotencyKeyCreatesOneTransfer` (1 + 9 istek → aynı entryId, kaynak 900 / hedef 100) yeşil; `sameKeyWithDifferentRequestIsRejected` (aynı key 500 → `assertThrows`, bakiye 900/100).
**Commit:** `feat: make transfers idempotent with client keys`
**Takıldığı yer:** `findIdempotencyKey` (`By` eksik); `key.equals(key)` ile her isteği reddeden kontrol (silindi); iki kez `;` eksik (`return ... );`); `LedgerService` sınıf kapanış `}`'si silinmişti. Optional "kutu" kavramı oturmamıştı → kargo kutusu + dört işlem tablosu ile yeniden anlatıldı. `@NotBlank`'in servis çağrısında çalışmaması (sadece `@Valid` tetikler). IntelliJ yanlış import (4. kez): `jakarta.persistence.GenerationType.UUID`. `TransferRequest`'e 5 parametre verildi (description atlandı) → Ctrl+P önerildi. ORA-12541 (Docker kapalı). 5a düzeltmelerini ve 3. testin `assertThrows` kısmını kullanıcının isteğiyle asistan yazdı.
**Oracle kontrol listesi:** —
**Sıradaki:** Gün 22 — Hesap ekstresi: native SQL, JOIN **[Oracle B1]**.
**Not:** Bütün testlerin birlikte çalıştırılması ve Swagger'da aynı key ile iki istek denemesi (ikincisi aynı entryId) commit öncesi istendi. Swagger'da artık `idempotencyKey` zorunlu (boş → 400). Servis seviyesinde key null kontrolü yok (`@Validated` veya elle kontrol ileride). Eşzamanlı aynı-key isteğinin UNIQUE → 409 davranışı testle kanıtlanmadı (Hafta 6 eşzamanlılık testleriyle).

## Gün 20 — 2026-12-05 (Faz 1, Hafta 4)
**Yapıldı:** `feature/statement` branch'i. Idempotency kavramı (cevabı kaybolan istek → tekrar deneme → çift transfer). Kullanıcı 6 tasarım sorusunu cevapladı: 1 (journal_entry) ve 2 (ilk cevap, 201) ve 5 (zorunlu) doğru; 3 (farklı içerik) ve 4 (eşzamanlı) bilinmiyordu, 6'da "sunucu üretmeli" dedi → düzeltildi.
**Idempotency tasarımı (Gün 21'de kodlanacak):**
- Saklama: `journal_entry.idempotency_key` (UNIQUE, V4'ten beri var). Transferle aynı transaction'da yazılır; ayrı tabloda olsaydı key ile transfer ayrışabilirdi.
- Zorunlu: `TransferRequest.idempotencyKey` → `@NotBlank @Size(max = 64)`.
- İstemci üretir (UUID), kullanıcı "Gönder"e bastığında, ilk denemeden önce; tekrar denemede aynı key. Sunucu üretseydi her isteğe farklı key verir, aynı niyeti tanıyamazdı.
- Tekrar + aynı içerik: yeni işlem yok, ilk işlemin `TransferResponse`'u (aynı `entryId`, `referenceNo`), 201.
- Tekrar + farklı içerik (kaynak, hedef, tutar, tip): 409 `Idempotency key reused with a different request`.
- Eşzamanlı aynı key: iki istek de "yok" görür, ikinci INSERT UNIQUE'e takılır (ORA-00001) → rollback → mevcut handler 409; istemci tekrar denediğinde ilk cevabı alır. Garanti uygulama kontrolünden değil veritabanı kısıtından gelir.
- Akış: `TransferService.transfer` başında `JournalEntryRepository.findByIdempotencyKey` (ledger üzerinden, servis metoduyla); varsa içerik karşılaştır ve ilk cevabı kur, yoksa normal akış. İlk cevabı kurmak için entry'nin satırlarından hesap ID'leri → IBAN gerekir (`AccountService`'e ID ile arama gerekebilir).
**Commit:** `docs: add idempotency design`
**Takıldığı yer:** Eşzamanlılık ve farklı içerik senaryoları ilk kez görüldü. Videonun izlenip izlenmediği teyit edilmedi.
**Oracle kontrol listesi:** —
**Sıradaki:** Gün 21 — Idempotency'yi uygula. Bitti: aynı key ile 10 istek = 1 işlem (testle).
**Not:** Mevcut testler ve Swagger denemeleri `idempotencyKey: null` gönderiyor; zorunlu olunca hepsi güncellenecek (testlerde `UUID.randomUUID().toString()`).

## Gün 19 — 2026-12-04 (Faz 1, Hafta 3 değerlendirme)
**Yapıldı:** Swagger NAKIT denemeleri: Kasa → müşteri NAKIT 500 → 201, Kasa → HAVALE → 400, müşteri → müşteri NAKIT → 400, müşteri bakiyesi +500; Kasa (ID 122) bakiyesi −500. Kasa/INTERNAL/NAKIT ve aktif-pasif (D/C sütunları, `C − D` formülünün Kasa'da ters işaretli olması) şube çekmecesi örneğiyle yeniden anlatıldı; kullanıcı "anladım" dedi. PR #3 "Transfers, error handling and balance check" (açıklamayı kullanıcının isteğiyle asistan yazdı; What / Why / How to verify / Known limitations) → merge commit `75f263f`, branch GitHub'da ve yerelde silindi.
**Commit:** `Merge pull request #3 from cetin-ckaya/feature/transfer` (bu kayıt `feature/statement`'ın ilk commit'ine girecek)
**Hafta 3 değerlendirmesi:** Planlanan her şey bitti (Gün 13–18), tampon günü pekiştirmeye ayrıldı. Kapsam planın ötesine geçti: test kırılınca Kasa (V6) ve NAKIT kuralları eklendi. Kullanıcıyı en çok service yazarken "nereye ve nasıl yazacağım" zorladı; mantığı kuruyor, yapıda ipucuna ihtiyaç duyuyor → iskelet + `???` formatı işe yarıyor. İş miktarı kullanıcıya göre "iyi". Tekrar eden hatalar: atama yönü / scope, yanlış endpoint'te deneme, benzer test değerleri, `!x == y`.
**Oracle kontrol listesi:** Hafta sonu durumu A1–A5 ✔. B, C, D, E başlamadı (B1/B2 Hafta 4'te).
**Sıradaki:** Gün 20 — Hafta 4 (`feature/statement`): [V] "idempotency key explained"; idempotency tasarımı (key nerede tutulur, tekrar gelince ne döner), tasarım PROGRESS.md'ye.
**Not:** Kasa bakiyesi ilk denemede yanlış ID ile 0 görüldü → bakiye endpoint'inin var olmayan hesapta 0 dönmesi yanıltıcı (PR'da known limitation). Kullanıcı PR açıklamasını iki hafta üst üste asistana yazdırdı; Hafta 4'te en azından "What" kısmını iskeletle kendisinin doldurması önerilebilir.

## Gün 18 — 2026-12-03 (Faz 1, Hafta 3)
**Yapıldı:** `LedgerLineRepository.balanceOf` (native: `NVL(SUM(CASE direction WHEN 'C' THEN amount ELSE -amount END), 0)`, `:accountId` + `@Param`), `LedgerService.getBalance` (`readOnly`), `ledger.BalanceResponse` + `ledger.LedgerController` (`GET /accounts/{accountId}/balance`, `@PathVariable`, 200; ledger paketinde, account→ledger bağımlılığı olmasın). Swagger: 90 → 400.75 (250 + Gün 15'teki 150.75), 89 → −400.75, yeni hesap → 0. `TransferService`'e yetersiz bakiye kuralı (`compareTo(amount) < 0` → `IllegalStateException` 409); Swagger'da 89'dan 10, 90'dan 1000 → 409, 90'dan 100 → 201. Kural `TransferServiceTest`'i kırdı → asıl sorun: sisteme para girişi yoktu. `V6__seed_cash_account.sql` (Kasa: INTERNAL, TRY, `MZN-KASA-TRY`, customer NULL). Kurallar: NAKIT sadece INTERNAL kaynaktan, INTERNAL kaynaktan sadece NAKIT, INTERNAL kaynakta bakiye kontrolü yok (Kasa aktif hesap). Test: önce Kasa'dan 1000 NAKIT, sonra 300 HAVALE, sonda bakiye 700; yeşil.
**Commit:** `feat: add account balance query and endpoint`, `feat: reject overdrafts and accept cash deposits from cash account`
**Takıldığı yer:** Bakiye SQL'i (`CASE` parantezi, `AS` içeride, NVL ve `nativeQuery` eksik) → parça parça kuruldu, sonunda kullanıcının isteğiyle asistan yazdı (yorumlu). `LedgerController`'da satır metot dışına yazıldı (scope) → iskelet + `???` formatıyla ilk denemede doğru yazdı; kullanıcı "bu şekilde anlatınca yazabiliyorum" dedi (memory güncellendi). Yetersiz bakiye ilk halinde `compareTo(BigDecimal.ZERO)` ve `IllegalArgumentException`. Bakiye GET'i transfer denemesi sanıldı. V6'da `INTERNAL` tırnaksız (çalıştırmadan önce yakalandı). Kural B'de `!x == NAKIT` (→ `!=`). Testte NAKIT yanlış hesaba yatırıldı (benzer IBAN'lar), `getBalance(response.entryId())` (entry ID ≠ hesap ID, ikisi de `Long`), beklenen 1000 yerine 700; log okunarak bulundu.
**Oracle kontrol listesi:** —
**Sıradaki:** Gün 19 — Hafta 3 değerlendirmesi, `feature/transfer` PR'ı (merge commit), branch silme.
**Not:** INTERNAL hesap / aktif-pasif ayrımı kavramsal olarak anlatıldı, MULAKAT.md'ye eklendi. Check-then-act yarışı (eşzamanlı iki transfer) henüz açık → Hafta 6–7 kilitleme. Swagger'dan Kasa → müşteri NAKIT denemesi yapılmadı; PR "How to verify"ından önce yap. Bakiye endpoint'i var olmayan hesap için 404 değil 0 döner (ledger account'u bilmiyor) → ileride. `TR359751258` BLOCKED. Bütün testlerin birlikte çalıştırılması commit öncesi istendi.

## Gün 17 — 2026-12-03 (Faz 1, Hafta 3)
**Yapıldı:** Merkezi hata yönetimi. `common.NotFoundException` + `account.AccountNotFoundException` (ondan türer; `getByIban` artık bunu fırlatır). `common.GlobalExceptionHandler` (`@RestControllerAdvice`, `ProblemDetail.forStatusAndDetail`): `IllegalArgumentException` → 400, `NotFoundException` → 404, `IllegalStateException` → 409, `DataIntegrityViolationException` → 409 sabit mesaj (ORA detayı sızmaz). `spring.mvc.problemdetails.enabled=true` → validasyon hataları da ProblemDetail. Swagger'da hepsi doğrulandı: aynı IBAN transfer 400, olmayan IBAN 404, bloke hesap (SQLcl `UPDATE ... BLOCKED; COMMIT`) 409 + mesaj, aynı IBAN ile hesap 409, `amount: 0` 400 ProblemDetail.
**Commit:** `feat: add global exception handler with problem details`
**Takıldığı yer:** `AccountNotFoundException` ilk halinde `super(iban)` (mesaj sadece IBAN). "Bloke hesap" denemesi yanlışlıkla `/accounts`'a gönderildi ve sabit 409 mesajı alındı; kod suçlanmadan önce DB durumu ve log (ORA-00001 `UK_ACCOUNT_IBAN`, ORA-03301 satır değeriyle) kanıt olarak okundu → deneme karışmış. Tasarım kararı: `common`'ın `account`'a bağımlı olmaması için `NotFoundException` üst sınıfı (kullanıcı uyguladı).
**Oracle kontrol listesi:** —
**Sıradaki:** Gün 18 — Bakiye: native SQL `SUM`, `GET /accounts/{id}/balance`; yetersiz bakiyede transferi reddet.
**Not:** `TR359751258` hesabı şu an BLOCKED (test verisi). Validasyon ProblemDetail'inin `detail`'i genel ("Invalid request content."); hangi alanın hatalı olduğu gövdede yok → ileride `MethodArgumentNotValidException` için alan listesi eklenebilir. Hata handler'ı için otomatik test yok (Aşama T'de MockMvc). Mesaj yazımı tutarsız: `"Account Not Found: "`.

## Gün 16 — 2026-12-03 (Faz 1, Hafta 3, tampon)
**Yapıldı:** Sarkan iş yoktu; tampon pekiştirmeye ayrıldı. Kullanıcı `POST /transfers` akışını kendi cümleleriyle anlattı; iskelet doğruydu. Eksikler tamamlandı: controller + `@Valid` (400, servise girmez), kural sırasının sebebi (DB'siz kontroller önce), `journal_entry` + iki `ledger_line`, 201. Transaction sınırı ve rollback (`@Transactional`, `REQUIRED`) yeniden anlatıldı. Birleştirilmiş anlatım MULAKAT.md'ye eklendi.
**Commit:** `docs: update progress for day 16`
**Takıldığı yer:** 5. durak (transaction nerede başlar/biter, hata olursa ne olur) anlaşılmamıştı; Gün 14 testine bağlanarak açıklandı. Anlatımda `journal_entry` unutuldu, JSON yerine "kullanıcı TransferRequest dosyasını dolduruyor" dendi.
**Oracle kontrol listesi:** —
**Sıradaki:** Gün 17 — `@ControllerAdvice` ile merkezi hata yönetimi: iş kuralı hataları 400, hesap bulunamadı 404, aynı IBAN ile hesap 409; anlamlı hata gövdesi.
**Not:** Kullanıcı compose'a `restart: unless-stopped` eklemeyi istemedi (bilinçli karar); her gün `docker compose up -d`. Transaction kavramı Gün 17–18'de (yetersiz bakiye reddi) tekrar pekiştirilmeli. Kullanıcıya anlatımı metne bakmadan sesli tekrar etmesi önerildi.

## Gün 15 — 2026-12-02 (Faz 1, Hafta 3)
**Yapıldı:** `TransferController` (`POST /transfers`, `@Valid @RequestBody`, 201) — `AccountController` kalıbıyla, takılmadan yazıldı. Swagger'dan gerçek transfer: entry 84, `MZN20261202000000062`, hesap 89 D / hesap 90 C 250 TRY; SQLcl'de journal_entry, iki ledger_line ve `net = 0` doğrulandı. Validasyon denemeleri (kullanıcı beyanı: hepsi beklendiği gibi): `amount` 0 → 400, `100.12345` → 400 (`@Digits`, Oracle'ın sessiz yuvarlamasına ulaşmadan), `150.75` → 201, `transferType` yok → 400; aynı IBAN, NAKIT, olmayan IBAN → 500 (servis mesajları konsolda). Paket yapısı ve journal_entry/ledger_line ayrımı (fiş başlığı/satırları, yevmiye/büyük defter/mizan) kavramsal olarak konuşuldu; kullanıcı kontrol sorularını doğru cevapladı.
**Commit:** `feat: add transfer endpoint`
**Takıldığı yer:** Kod tarafında yok. Kullanıcı Gün 15 öncesi "yazıyorum ama mantığını oturtamıyorum" dedi → banka benzetmesiyle (form / gişe memuru / defter / dekont / kapı) katmanlar anlatıldı. SQL sorgularını kullanıcının isteğiyle asistan verdi.
**Oracle kontrol listesi:** —
**Sıradaki:** Gün 16 — Tampon. Sarkan iş yok; önerilen: compose'a `restart: unless-stopped`, akışı kendi cümleleriyle anlatma pratiği veya Gün 17'ye (`@ControllerAdvice`) hazırlık.
**Not:** Swagger'da 201 "Undocumented", sadece 200 listeleniyor (springdoc `ResponseEntity.status`'u görmez) → Aşama P'de `@ApiResponse`. `created_at` UTC (20:18 GMT = 23:18 TR). 150.75'in SQLcl'deki görünümü ayrıca yapıştırılmadı. 500 dönen iş kuralı hataları Gün 17'de 400/404/409'a çevrilecek.

## Gün 14 — 2026-12-02 (Faz 1, Hafta 3)
**Yapıldı:** `AccountRepository.findByIban` (Optional) + `AccountService.getByIban` (`orElseThrow`, `readOnly`), ortak `toResponse`. İlk native SQL: `JournalEntryRepository.nextReferenceNo()` (`'MZN' || TO_CHAR(SYSDATE,'YYYYMMDD') || LPAD(reference_no_seq.NEXTVAL,9,'0') FROM DUAL`). `LedgerService.postTransfer` → `PostedEntry` record (entry + kaynak D / hedef C, aynı tutar ve para birimi). `TransferService.transfer`: önce DB'siz kurallar (aynı IBAN, NAKIT reddi), sonra hesap durumu ve para birimi; mesajlı exception'lar; `TransferResponse`. Testler: `TransferServiceTest` (mutlu yol: 2 satır, D = C = 300, `MZN` formatı; log doğrulandı) ve `LedgerServiceTest` (`@Transactional`'sız; var olmayan hedef hesap → entry ve D satırı Oracle'a gitti, C satırı `ORA-02291` → rollback, `count()` önce/sonra aynı, `DataIntegrityViolationException`). **Gün 14 bitti kriteri ("ya iki satır birlikte ya hiç") testle kanıtlandı.**
**Commit:** `feat: add account lookup by iban`, `feat: post transfer as journal entry with two ledger lines`, `test: verify transfer posting and atomicity`
**Takıldığı yer:** `Optional<Account>` üzerinde `getId()` arandı, `Optional == null` kontrolü yazıldı, `orElseThrow`'a lambda yerine exception verildi; `Optional` kutu benzetmesi ve zincirde ifade tipi anlatıldı. Atama yönü iki kez ters yazıldı (`LocalDate.now() = ...`). `LedgerService`'te testten kopyalanan sabitler (`250`, `Currency.TRY`) kaldı, iki turda düzeltildi. `TransferService`'e `AccountRepository` eklendi (paket kuralı ihlali, kaldırıldı). Test sınıfında constructor injection denendi (JUnit nesneyi oluşturur → field injection). `assertTrue(2, size)`; `assertEquals(1, count())` sabit beklenen değer. 2. madde (native sorgu) atlanmıştı; SQL'i kullanıcının isteğiyle asistan verdi; exception mesajlarını ve test yorumlarını asistan yazdı. Spy yerine FK ihlaliyle gerçek hata tercih edildi.
**Oracle kontrol listesi:** —
**Sıradaki:** Gün 15 — `POST /transfers` ve girdi validasyonu (`TransferController`, `@Valid`, 201; Swagger'dan transfer).
**Not:** Kullanıcı tek adım + ipucu ile ilerlemek istiyor, tekrar eden kalıplarda sadece önceki dosyayı göster (memory: task-guidance-style). `SYSDATE` UTC, `LocalDate.now()` +03: 00:00–03:00 arası referanstaki tarih ile `booking_date` farklı olabilir; Gün 22–23'te ele al. `LedgerServiceTest` her çalıştırmada bir hesap commit ediyor (Testcontainers'a kadar kabul). Bakiye kontrolü yok (Gün 18).

## Gün 13 — 2026-12-01 (Faz 1, Hafta 3)
**Yapıldı:** `feature/transfer` branch'i açıldı. `transfer.TransferRequest` (record; `@NotBlank`/`@Size(max = 34)` IBAN'lar, `amount` `@NotNull @Positive @Digits(integer = 15, fraction = 4)` = `NUMBER(19,4)`, `transferType`, opsiyonel `description` ≤ 200 ve `idempotencyKey` ≤ 64) ve `TransferResponse`. `ledger.LedgerService` iskeleti (iki repository, constructor injection). `transfer.TransferService` iskeleti: sadece `AccountService` + `LedgerService` alır (repository değil, paket kuralı), `@Transactional transfer()` gövdesi adım yorumları + `UnsupportedOperationException("Gün 14")`. `@Transactional` soruları (rollback kuralları, proxy/self-invocation, propagation `REQUIRED`) konuşuldu.
**Commit:** `feat: add transfer dtos and service skeletons`
**Takıldığı yer:** Branch açılmadan `main`'de çalışıldı, commit'ten önce fark edildi. `TransferService` gövdesinde metot çağrısına atama (`transferRequest.sourceIban() =`) denendi; record'un immutable olduğu ve gövdenin bugün yazılmayacağı anlatıldı. Video soruları kullanıcının isteğiyle asistan tarafından cevaplandı; videonun izlenip izlenmediği teyit edilmedi.
**Oracle kontrol listesi:** —
**Sıradaki:** Gün 14 — Transfer servisi: JOURNAL_ENTRY + iki LEDGER_LINE tek transaction'da. `AccountService`'e IBAN ile bulma, `LedgerService`'e kayıt metodu, referans numarası (`'MZN' || YYYYMMDD || LPAD(seq, 9, '0')`), bitti kriteri "ya iki satır birlikte yazılıyor ya hiç" (testle).
**Not:** Gün başında `git status` ilk satırına bakma alışkanlığı vurgulandı. `TransferType.NAKIT` IBAN'lar arası transfer değil; `POST /transfers`'ta reddedilmeli mi, Gün 14–15'te karar ver.

## Gün 12 — 2026-12-01 (Faz 1, Hafta 2 değerlendirme)
**Yapıldı:** Swagger hata denemeleri: boş IBAN → 400, INTERNAL + customerId → 500, aynı IBAN → 500 (ORA-00001); beklendiği gibi. Hafta 2 değerlendirmesi. PR #2 "Ledger schema, entities and create account endpoint" (What / Why / How to verify / Known limitations; açıklamayı kullanıcının isteğiyle asistan yazdı, bölüm bölüm açıkladı) → merge commit ile `main`'e alındı, branch GitHub'da ve yerelde silindi.
**Commit:** `Merge pull request #2 from cetin-ckaya/feature/ledger-schema` (bu kayıt `main`'e doğrudan commit atılmadığı için `feature/transfer`'in ilk commit'ine girecek)
**Hafta 2 değerlendirmesi:** Plandaki her şey bitti; Gün 10'dan devreden madde Gün 11'de kapandı. Kullanıcıyı en çok service/controller metotlarını yazmak zorladı ("yavaş yavaş anlıyorum"). İş miktarı kullanıcıya göre "tam ayarında". Tekrar eden hatalar: kolon listesiz INSERT, IntelliJ'in yanlış otomatik import/tamamlaması (3 kez).
**Oracle kontrol listesi:** Hafta sonu durumu A1–A5 ✔ (A bölümü tamam).
**Sıradaki:** Gün 13 — Hafta 3 (Transfer, `feature/transfer`): [V] "Spring @Transactional explained", transfer servisinin iskeleti ve DTO'ları.
**Not:** Opsiyonel `restart: unless-stopped` (compose) yapılmadı; `feature/transfer`'de önerilebilir. Service/controller zorlandığı konu; transfer servisinde aynı kalıp tekrar edecek, iskeleti adım adım ver. MULAKAT.md'ye "PR açıklaması" ve "Hafta 2'yi anlat" eklendi; kullanıcıya sesli okuması önerildi.

## Gün 11 — 2026-12-01 (Faz 1, Hafta 2)
**Yapıldı:** Devreden madde: `JournalEntry` ve `LedgerLine` entity'leri + repository'ler. `LedgerLine.entry` `@ManyToOne(fetch = LAZY, optional = false)`, `accountId` `Long` (paket sınırı), constructor'da tutar > 0 ve en fazla 4 ondalık kontrolü. `LedgerRepositoryTest`: iki hesap, bir journal entry, D/C 250 satırları, `flush/clear`, `findByEntryId` (derived query) ile geri okuma, `compareTo` ile D = C = 250; log'da INSERT'ler ve `where entry_id=?` doğrulandı. B maddesi: springdoc-openapi 3.0.0, `CreateAccountRequest`/`AccountResponse` (record), `AccountService` (constructor injection, INTERNAL ↔ customerId kuralı, `ACTIVE`, `saveAndFlush`), `AccountController` (`POST /accounts`, `@Valid @RequestBody`, 201). `Account.openedAt`'e `@Generated`; Swagger'dan hesap açıldı, `openedAt` dolu döndü.
**Commit:** `feat: add journal entry and ledger line entities`, `test: add ledger repository test for balanced lines`, `chore: add springdoc openapi dependency`, `feat: add create account endpoint`
**Takıldığı yer:** Testte assert'ler döngü içindeydi (ilk turda D=250, C=0 → kırmızı; ayrıca `findAll` sırasına bağımlı); `findAll().size()` tablodaki başka veriye bağımlıydı → `findByEntryId` (kullanıcının isteğiyle asistan yazdı, yorumlarla açıkladı). Record'lar class gibi yazıldı (boş parantez, gövdede `static` alanlar) → `request.iban()` yoktu. Enum'lara `@NotBlank`/`@Size` kondu. Controller'da `@RequestBody` yerine `@RequestMapping` (otomatik tamamlama), sonuç değişkeni `AccountService` tipinde. `openedAt` `null` döndü: DB DEFAULT + write-behind; `@Generated` tek başına yetmedi (cevap INSERT'ten önce kuruluyordu) → `saveAndFlush`.
**Oracle kontrol listesi:** —
**Sıradaki:** Gün 12 — Değerlendirme. Hafta 2 PR'ı (`feature/ledger-schema` → `main`), merge commit, branch silme.
**Not:** Swagger'da 400 (boş IBAN) ve 500 (INTERNAL + customerId, aynı IBAN → ORA-00001) denemelerinin sonucu teyit edilmedi; PR'ın "How to verify" kısmından önce sor. Hatalı istekler şu an 500 dönüyor; Gün 17'de `@ControllerAdvice` ile 400/409. IntelliJ otomatik import/tamamlama hatası 3. kez (`Snippet.Status`, Spring `@Id`, `@RequestMapping`); `Generated` için doğru import önceden uyarıldı, doğru seçildi.

## Gün 10 — 2026-11-29 (Faz 1, Hafta 2)
**Yapıldı:** `application.properties`'e Hibernate SQL ve bind parametre logları. Enum'lar: `common.Currency`, `account.AccountType/AccountStatus`, `ledger.TransferType/Direction`. `Account` entity (sequence `account_seq` + `allocationSize = 1`, `EnumType.STRING`, `currency` için `@JdbcTypeCode(SqlTypes.CHAR)`, `opened_at` `insertable/updatable = false`, `version = 0L`, setter yok, protected no-arg + public constructor, getter'lar) ve `AccountRepository`. `AccountRepositoryTest`: `@SpringBootTest` + `@Transactional`, `flush()/clear()` ile gerçek INSERT ve SELECT; log'da SQL ve bind parametreleri doğrulandı. IntelliJ JUnit şablonuna `DB_PASSWORD` eklendi.
**Commit:** `feat: add account entity, enums and repository test`
**Takıldığı yer:** `package-info.java` dosyaları yanlışlıkla silinip stage'lendi, `git restore` ile geri getirildi. Entity ilk halinde: alan tipleri enum yerine `String`, `@SequenceGenerator`'da `name` (sonra `sequenceName`) eksik, repository ID tipi `Integer`, getter/public constructor yok, snake_case alan isimleri. IntelliJ otomatik import ile `jdk.jshell.Snippet.Status` seçildi. `ddl-auto=validate` `currency CHAR(3)` uyuşmazlığını yakaladı; `@JdbcTypeCode(SqlTypes.CHAR)` iki kez yanlış alana (önce `accountType`, sonra `status`) kondu, hata mesajındaki kolon adı okunarak düzeltildi. Docker kapalıyken test → `ORA-12541`. `flush/clear` olmadan test yeşil yandı ama log'da sadece `select account_seq.nextval` vardı (write-behind + persistence context) → yanıltıcı test fark edildi.
**Oracle kontrol listesi:** —
**Devreden:** 5. madde — `JournalEntry` ve `LedgerLine` entity'leri + repository'ler + test (iki satır, D ve C). `LedgerLine` → `Account` nesnesi değil `Long accountId` (paket sınırı); `currency` ve `direction` CHAR; `created_at` insertable=false; `amount` `BigDecimal` precision 19 scale 4.
**Sıradaki:** Gün 11 — önce devreden 5. madde, sonra `POST /accounts` ve springdoc-openapi.
**Not:** Kullanıcı validate hata mesajında kolon adını okumak yerine tahminle anotasyon taşıdı; mesajı okuma alışkanlığı üzerinde durulmalı. Docker Desktop her oturum başında kapalı geliyor; compose'a `restart: unless-stopped` eklemek Hafta 2 PR'ından önce önerilebilir.

## Gün 9 — 2026-11-29 (Faz 1, Hafta 2)
**Yapıldı:** `V5__create_ledger_line.sql`: `ledger_line_seq` + `ledger_line` (`amount NUMBER(19,4)`, FK → journal_entry ve account, check: direction D/C, amount > 0, currency). Karar: `account_id` FK şimdi konuldu, Faz 2'de bilinçli olarak kaldırılacak. Testler: `123.45678` → `123.4568` (sessiz yuvarlama), `0.00001` → `0.0000` → `CK_LEDGER_LINE_AMOUNT`, `10^16` → `ORA-01438`. Dengesiz bir işlem (D 30 / C 10) Oracle tarafından kabul edildi → "satır toplamı sıfır" kuralının check constraint ile yazılamayacağı görüldü; `SUM(CASE direction ...)` sorgusu net = 20 ile hatayı yakaladı. CLAUDE.md veri modeli güncellendi.
**Commit:** `feat: add ledger line table with money precision`
**Takıldığı yer:** V5 ilk çalıştırmada `DEFAULT` eksikti (`ORA-03099`); `CREATE SEQUENCE` başarılı olup `CREATE TABLE` başarısız olduğu için yarım değişiklik kaldı, düzeltilmiş dosya temizlik yapılmadan çalıştırılınca `ORA-00955`. Kullanıcı sequence'ı drop edip geçmişi temizleyerek kendisi çözdü. INSERT'lerde yine kolon listesi unutuldu (`ORA-00947`, `ORA-01747`), FK için var olmayan ID'ye `NEXTVAL` verildi, `CURRVAL` anlatıldı. Video ve jshell deneyi yapılıp yapılmadığı teyit edilmedi.
**Oracle kontrol listesi:** A4 ✔ (A1–A5 tamam)
**Sıradaki:** Gün 10 — Entity'ler (`BigDecimal`) ve repository'ler. `@SequenceGenerator(allocationSize = 1)` (sequence'lar INCREMENT BY 1), `BigDecimal.setScale(4, RoundingMode...)`, `TIMESTAMP WITH TIME ZONE` ↔ `OffsetDateTime`/`Instant`.
**Not:** Kullanıcı "doğru geldi" dediğinde sonucu değil veriyi sorgulamayı öğrenmeli (net = 20'yi doğru sandı). Kolon listesiz INSERT üç gündür tekrar ediyor. Konteyner UTC; Gün 22–23 tarih aralığı sorgularında saat dilimini hatırlat.

## Gün 8 — 2026-11-28 (Faz 1, Hafta 2)
**Yapıldı:** Tasarım kararları: `transfer_type`'a `NAKIT` eklendi (nakit yatırma / hesaplara ilk para girişi); "bir işlem en fazla bir kez iptal edilir" kuralı veritabanında `UNIQUE(reverses_entry)` ile (kullanıcının kararı). `V4__create_journal_entry.sql`: `journal_entry_seq`, `reference_no_seq`, `journal_entry` tablosu; self-referencing FK (`fk_journal_entry_reverses`), `uk_journal_entry_reverses`, `ck_journal_entry_self_reverse`, unique `reference_no` ve `idempotency_key`. Referans numarası SQL ile üretildi: `'MZN' || TO_CHAR(SYSDATE,'YYYYMMDD') || LPAD(reference_no_seq.NEXTVAL, 9, '0')`. Kısıtlar test edildi (ORA-02291 FK, ORA-00001 ikinci iptal, ORA-02290 tip). CLAUDE.md veri modeli güncellendi.
**Commit:** `feat: add journal entry table and reference number sequence`
**Takıldığı yer:** V4 ilk yazımında iki eksik virgül, check'te `reverse_entry` yazım hatası, tutarsız kısıt isimleri (şema genelinde benzersiz olmaları gerektiği anlatıldı). Referans sorgusu adım adım öğretildi (DUAL, NEXTVAL, LPAD, TO_CHAR, ||); kullanıcı fonksiyonları tırnak içine yazmaya çalıştı. İlk INSERT kolon listesiz (ORA-00947) ve tarihler `TO_CHAR` ile metne çevrilmişti; `TRUNC(SYSDATE)` ve Oracle `DATE`'in saat de tutması anlatıldı. Test INSERT'lerini kullanıcının isteğiyle asistan yazdı.
**Oracle kontrol listesi:** A3 ✔, A2 ✔ (FK ile tamamlandı)
**Sıradaki:** Gün 9 — [V] BigDecimal vs double in Java money; LEDGER_LINE migration'ı: `NUMBER(19,4)`, FK → journal_entry ve account, `CHECK (amount > 0)`. **[Oracle A4]**
**Not:** Kullanıcı migration yorumlarını bilerek Türkçe bırakıyor (kendi notları); kabul edildi. Migration çalıştıktan sonra yorum da checksum'a dahil, dokunulmayacak. Gün 14'te referans numarası ifadesi Java tarafında kullanılacak. Kullanıcı SQL yazımında (kolon listesi, tip uyumu) hâlâ desteğe ihtiyaç duyuyor; Gün 9'da INSERT'leri kendisi yazmaya teşvik et.

## Gün 7 — 2026-11-27 (Faz 1, Hafta 2)
**Yapıldı:** `main`'den yeniden `feature/ledger-schema` açıldı. Paket yapısı: `account`, `ledger`, `transfer`, `common` + her birinde `package-info.java` (İngilizce Javadoc, mimari kurallar dahil). Tasarım kararı: bankanın kendi hesapları için `account_type = 'INTERNAL'`; `customer_id` INTERNAL'da NULL, diğerlerinde zorunlu. `V3__create_account.sql`: `account_seq` + `account` tablosu, isimli out-of-line kısıtlar (`pk_account`, `uk_account_iban`, `ck_account_currency/type/status/customer`). Bütün kısıtlar SQLcl'de bilerek ihlal edildi, her biri kendi adıyla `ORA-02290` / `ORA-00001` verdi; `INTERNAL` + NULL kabul edildi; `ROLLBACK` ile tablo boş bırakıldı. CLAUDE.md veri modeli buna göre güncellendi.
**Commit:** `docs: switch to weekly pull request workflow`, `chore: add package structure`, `feat: add account table with constraints`
**Takıldığı yer:** Önerilen video ("designing a ledger database schema") bulunamadı → PLAN.md'de "SQL constraints tutorial" ile değiştirildi. İlk `package-info` class olarak `packageInfo.java` adıyla yazıldı. V3'ün ilk halinde: küçük `v` dosya adı, `CHAR2`, `customer_id` kolonu yok, `PRIMARY KEY` kolonsuz (Gün 5'teki hatanın tekrarı), check'te `account_type` yerine `status` (mantık hatası), IBAN 24. Kullanıcı yapısal hataları düzeltti; kalanları (sequence, customer_id, iban 34, version default, isimler, parantez) kullanıcının isteğiyle asistan yaptı ve satır satır açıkladı. SQLcl'de: `ORA-00947` (değer sayısı eksik), tırnak içinde Enter, kopyalanan görünmez karakter → `ORA-00911`, Docker kapalıyken `ORA-12541`.
**Oracle kontrol listesi:** A2 ✔ (FK henüz yok; Gün 9'da LEDGER_LINE → JOURNAL_ENTRY ile tamamlanacak)
**Sıradaki:** Gün 8 — JOURNAL_ENTRY migration'ı ve referans numarası sequence'ı. **[Oracle A3]**
**Not:** `account_seq` INCREMENT BY 1 → Gün 10'da entity'de `allocationSize = 1` olmalı. Kasa (INTERNAL) hesabı ileride bir migration ile seed edilecek, elle değil. SQLcl `EXIT` commit eder (EXITCOMMIT); kullanıcıya anlatıldı. `mizan` ve `system` şifresi aynı olabilir; kullanıcı ayırmayı düşünmeli.

## Gün 6 — 2026-11-20 (Faz 1, Hafta 2)
**Yapıldı:** `feature/ledger-schema` branch'i açıldı (artık `main`'e doğrudan commit yok). Çift kayıt kâğıt üzerinde: nakit yatırma (Kasa D / Ali C), havale (Ali D / Ayşe C), ters kayıt (Ali C / Ayşe D, `reverses_entry` → 2). Aktif/pasif hesap ve D/C yönü, `balance = SUM(C) - SUM(D)` (müşteri hesabı). `docs/double-entry.md` yazıldı.
**Commit:** `docs: add double-entry bookkeeping examples`
**Takıldığı yer:** 2. ve 3. işlemin yönlerini kullanıcı doğru buldu. Bakiye hesabı (C − D) ve "bakiye kolonu neden yok" sorusunu çözemedi, açıklandı. Kullanıcı "toplam sıfır" ve "silme yerine ters kayıt" sorularını kendi cümleleriyle cevapladı (Türkçe); dosyanın İngilizce metnini kullanıcının isteğiyle asistan yazdı.
**Oracle kontrol listesi:** —
**PR:** Kullanıcı isteğiyle hafta ortasında PR #1 açıldı ve merge commit ile `main`'e alındı (ilk PR deneyimi: What/Why/How to verify, Files changed, merge commit, branch silme). Sonrasında **haftalık branch / haftalık PR** düzenine dönüldü; PLAN.md Bölüm 2 ve CLAUDE.md güncellendi. Gün 7'de `main`'den yeniden `feature/ledger-schema` açılacak, PR Gün 12'de.
**Sıradaki:** Gün 7 — [V] designing a ledger database schema; paket yapısı (account / ledger / transfer / common), ACCOUNT migration'ı (constraint, check constraint elle). **[Oracle A2]**
**Not:** Kasa (bankanın nakit hesabı) da bir ACCOUNT kaydı olacak; ilk para girişi için karşı hesap gerekiyor. Gün 7'de ACCOUNT tasarımında bunu hatırlat (müşteri hesabı mı, iç hesap mı ayrımı). "Ayşe parayı harcadıysa ters kayıt eksiye düşürür" kenar durumu Gün 70'e not edildi. Kullanıcı İngilizce metin yazmakta zorlanıyor; belgelerde Türkçe cevap + çeviri yöntemi işe yaradı.

## Hafta 1 değerlendirmesi (Gün 1–5)
**Biten:** Aşama 0 tamamlandı: Docker'da Oracle (compose + volume + healthcheck), SQLcl, `mizan` uygulama kullanıcısı (least privilege), Spring Boot 4.1.2 bağlantısı, Flyway.
**Oracle kontrol listesi:** A1 ✔, A5 ✔
**Sarkan:** yok.
**Kullanıcının yorumu:** En çok Oracle kurulumu zorladı (önceki deneyim PostgreSQL). Günlük iş miktarı yeterli.
**Gözlem:** Tekrarlayan hata türü "yanlış isim → sessiz hata" (`ORACLE_PWD`, `password`, `spring.datasource.name`, `FREEDB1`). Commit disiplini: iki kez commit adımı atlandı/karıştı (Gün 2 mesaj, Gün 4 tek commit). system/mizan ayrımı sorusu cevaplanmadı, Hafta 2'de tekrar sorulacak.
**Hafta 2 hedefi:** `feature/ledger-schema` branch'i, ilk PR. Çift kayıt kavramı (Gün 6), ACCOUNT / JOURNAL_ENTRY / LEDGER_LINE migration'ları (A2, A3, A4), entity'ler, `POST /accounts` + Swagger.

## Gün 5 — 2026-11-18 (Faz 1, Hafta 1)
**Yapıldı:** İlk Flyway migration'ları: `V1__create_flyway_demo.sql` (demo tablo), `V2__drop_flyway_demo.sql` (kaldırma). `flyway_schema_history` incelendi. Checksum deneyi yapıldı: çalışmış V1 değiştirilince uygulama açılmadı, geri alınınca açıldı. Haftalık değerlendirme.
**Commit:** `chore: add first flyway migrations`
**Takıldığı yer:** V1'de `id NUMBER,PRIMARY KEY` (virgül → `ORA-00906`), `VARCHAR` yerine `VARCHAR2`, dosya adında `flayway`. Başarısız ilk deneme `flyway_schema_history`'ye `success = 0` olarak kaydedildi → `Detected failed migration`; kayıt elle silindi (repair). Flyway tablosu tırnaklı küçük harfle oluşturulduğu için `SELECT ... FROM flyway_schema_history` `ORA-00942` verdi; `"flyway_schema_history"` gerekiyor. V2 ilk yazımda tablo adı eksikti (`DROP TABLE;`), çalıştırmadan önce düzeltildi.
**Oracle kontrol listesi:** A5 ✔ → **AŞAMA 0 BİTTİ**
**Sıradaki:** Gün 6 — `feature/ledger-schema` branch'i açılacak. [V] double entry bookkeeping; kâğıt üzerinde 3 örnek işlemin borç/alacak satırları.
**Not:** Kullanıcı PostgreSQL'den geliyor; Oracle farkları (DDL transaction dışı, tırnaklı isimler, `VARCHAR2`) bilinçli olarak vurgulanmalı. V1 ve V2 repoda kalıcı (çalışmış migration silinmez).

## Gün 4 — 2026-11-13 (Faz 1, Hafta 1)
**Yapıldı:** JDK 21 (Temurin 21.0.13) kuruldu, `JAVA_HOME` ayarlı. start.spring.io ile proje oluşturuldu: Spring Boot **4.1.2** (Initializr artık 3.x sunmuyor; CLAUDE.md teknoloji tablosu 4.x olarak güncellendi), Maven, Java 21, `com.cetinckaya.mizan`; Web, JPA, Validation, Flyway, Oracle Driver. IntelliJ IDEA'da açıldı (SDK temurin-21, language level 21). `application.properties`: URL `FREEPDB1`, kullanıcı `mizan`, şifre `${DB_PASSWORD}` (IntelliJ Run Configuration'da ortam değişkeni), `ddl-auto=validate`. Uygulama `Started MizanApplication` ile kalktı; HikariCP bağlandı, Flyway şemayı `MIZAN` olarak gördü.
**Commit:** `chore: bootstrap spring boot project with oracle datasource` (CLAUDE.md sürüm değişikliği de bu commit'e girdi; ayrı `docs:` commit'i atlanmıştı, push edildiği için düzeltilmedi)
**Takıldığı yer:** IntelliJ 2025.2.3, Maven wrapper'ın istediği Maven 3.10.0'ı okuyamadı (`Guice/MissingImplementation ArtifactHandlerManager`); IntelliJ güncellendi (2026.3), wrapper modunda çalışıyor. Proje SDK'sı openjdk-26 seçiliydi, temurin-21 yapıldı. `application.properties`'te `FREEDB1` ve `spring.datasource.name` (doğrusu `username`) hataları. Ortam değişkeni yokken Spring `${...}` metnini şifre olarak gönderdi → `ORA-01017`. 8080'i otomatik başlayan ayrı bir Windows servisi (Apache Tomcat 11) tutuyordu.
**Oracle kontrol listesi:** — (A5 Gün 5'te)
**Sıradaki:** Gün 5 — [V] Flyway; ilk deneme migration'ı (`src/main/resources/db/migration/V1__...sql`). Haftalık değerlendirme. **[Oracle A5] → Aşama 0 bitti.**
**Not:** `MizanApplicationTests.contextLoads` gerçek Oracle'a bağlanmaya çalışır; `DB_PASSWORD` olmadan `mvnw verify` başarısız olur → Gün 28'de Testcontainers ile çözülecek. `mvnw` dosyası Linux'ta (CI, Gün 34) çalışabilsin diye git'te çalıştırılabilir işaretlendi. `spring.jpa.open-in-view=false` eklendi. `application.properties` yorumları hâlâ Türkçe.

## Gün 3 — 2026-11-09 (Faz 1, Hafta 1)
**Yapıldı:** `docker-compose.yml` yazıldı: `gvenzl/oracle-free`, `container_name: mizan-oracle`, port 1521, şifre `.env`'den (`${ORACLE_PASSWORD}`), named volume `oracle_data` → `/opt/oracle/oradata`, `healthcheck.sh` ile healthcheck. Eski `docker run` konteyneri silindi, compose ile kalktı (`healthy`). `db/setup.sql` ile `mizan` yeniden oluşturuldu. `docker compose down` + `up -d` sonrası `mizan` kullanıcısı duruyor; log'da "first database startup" yok → volume çalışıyor. Gün 2'den kalan mülakat notları commit'i atıldı.
**Commit:** `chore: add interview notes rule and keep notes out of repo`, `chore: add docker compose for oracle free`
**Takıldığı yer:** `retries: 5s` (sayı olmalı), `container-name` / `enviroment` yazım hataları, şifre önce dosyaya gömülü yazıldı, `environment` altında liste ve map biçimi karıştırıldı (`- password: ...`) ve anahtar adı `ORACLE_PASSWORD` yerine `password` yazıldı. Bağlantıda `FREEDB1` (→ `ORA-12514`) ve yer tutucu `< >` işaretleri bırakıldı.
**Oracle kontrol listesi:** —
**Sıradaki:** Gün 4 — Spring Initializr ile proje (group `com.<ad>`, artifact `mizan`; Web, JPA, Validation, Flyway, Oracle JDBC), Oracle bağlantı ayarları. Uygulama hatasız kalkmalı.
**Not:** JDK 21 Gün 4'te gerekli, henüz kurulmadı (makinede Java 25). Java paket adı için `<ad>` kararı verilecek. `.gitignore`'daki `oracle-data/` satırı named volume seçildiği için kullanılmıyor. Compose volume'u proje adıyla önekliyor: `mizan-ledger_oracle_data`. `docker compose down -v` volume'u siler, uyarıldı.

## Gün 2 — 2026-10-25 (Faz 1, Hafta 1)
**Yapıldı:** SQLcl 26.3 kuruldu (`C:\tools\sqlcl`, PATH'e eklendi). `system` ile FREEPDB1'e bağlanıp `SELECT SYSDATE FROM DUAL` çalıştırıldı. `db/setup.sql` yazıldı: `ACCEPT ... HIDE` ile şifre alınıyor, `SET VERIFY OFF`, `CREATE USER mizan`, 6 sistem yetkisi, `USERS` kotası. `mizan` ile bağlanıldı, `SESSION_PRIVS` 6 yetkiyi gösteriyor. Gün 1'den devreden `.env.example` düzeltmesi commit edildi.
**Commit:** `chore: fix typo in env example`, `chore: add oracle app user setup script`
**Takıldığı yer:** SQLcl Türkçe locale yüzünden açılmadı (`optimized` → `optımızed`, Türkçe I problemi); `JAVA_TOOL_OPTIONS=-Duser.language=en -Duser.country=US` kullanıcı ortam değişkeni olarak eklendi. Script ilk önce SSMS'te yazılmaya çalışıldı. Şifre değişkeni `&` ve tırnaksız yazılmıştı; `old:/new:` çıktısı şifreyi açığa çıkardı → `SET VERIFY OFF`. `sql` komutu SQLcl içinde denendi (içeride `CONNECT` kullanılır).
**Oracle kontrol listesi:** A1 ✔
**Sıradaki:** Gün 3 — [V] Docker Compose; `docker-compose.yml` (Oracle, port, volume, healthcheck), şifre `.env`'den.
**Not:** Kullanıcı CDB/PDB, şema = kullanıcı, least privilege, image/container farkını gördü. Volume kavramı Gün 3'te açıklanacak (konteyner silinince verinin gittiği görüldü). Terminali proje kökünden açma alışkanlığı henüz yok. `mizan` şifresi şu an zayıf, yerel ortam için kabul edildi. İsteğe bağlı `UNDEFINE` eklenmedi.

## Gün 1 — 2026-10-24 (Faz 1, Hafta 1)
**Yapıldı:** GitHub deposu (`cetin-ckaya/mizan-ledger`) açıldı. `.gitignore`, `README.md`, `.env.example`, MIT `LICENSE` eklendi. `gvenzl/oracle-free` konteyneri (`mizan-oracle`, port 1521) "DATABASE IS READY TO USE!" durumunda.
**Commit:** `chore: initialize repository with gitignore and project docs`, `chore: add MIT license`
**Takıldığı yer:** Video Oracle'ın resmi imajını (`container-registry.oracle.com`) gösteriyordu; o imaj login istiyor ve şifreyi `ORACLE_PWD`'den okuyor, `ORACLE_PASSWORD` sessizce yok sayıldı. `gvenzl/oracle-free`'ye geçildi. `.gitignore`'u asistan yazdı (kullanıcı istedi, satır satır açıklandı).
**Oracle kontrol listesi:** —
**Sıradaki:** Gün 2 — SQLcl kurulumu, terminalden bağlantı, uygulama kullanıcısı, `db/setup.sql`. **[Oracle A1]**
**Devreden:** `.env.example` yazım düzeltmesi (`passowrd` → `password`) diskte yapıldı ama commit edilmedi; Gün 2 commit'ine girecek.
**Not:** Şifre şu an `docker run` komutunda; Gün 3'te `.env`'e taşınacak. JDK 21 Gün 4'ten önce kurulmalı (makinede şu an Java 25 var). İmaj sürümü 23.26 (Oracle "26ai" adını kullanıyor).
