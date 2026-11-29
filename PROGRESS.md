# İlerleme Kaydı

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
