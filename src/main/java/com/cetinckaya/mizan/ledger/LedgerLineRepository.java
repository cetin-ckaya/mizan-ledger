package com.cetinckaya.mizan.ledger;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface LedgerLineRepository extends JpaRepository<LedgerLine, Long> {

    /*
     Derived query: gövdesi yok, SQL'i Spring Data metot adından üretir.
     Ad parça parça okunur:
       findBy   -> "SELECT ... WHERE" kalıbı
       Entry    -> LedgerLine içindeki "entry" alanı (JournalEntry tipinde)
       Id       -> o JournalEntry'nin "id" alanı
     Yani yol entry.id -> sütun karşılığı ledger_line.entry_id.
     Üretilen SQL: select ... from ledger_line where entry_id = ?
     Alan adını yanlış yazarsan uygulama açılışta hata verir (derleme değil, başlangıç anında).
     */
    List<LedgerLine> findByEntryId(Long entryId);

    /*
     Bir hesabın bakiyesi. ACCOUNT tablosunda bakiye kolonu yok; bakiye satırlardan hesaplanır.
     Müşteri hesabı bankanın borcudur (pasif): C bakiyeyi artırır, D azaltır → bakiye = SUM(C) - SUM(D).

     SQL içten dışa üç katman:
       1) CASE direction WHEN 'C' THEN amount ELSE -amount END
          Her satıra işaret verir: C ise +tutar, D ise -tutar.
          (Hesap 90: C 250 → +250. Hesap 89: D 250 → -250.)
          CASE fonksiyon değil, parantez almaz; END ile biter.
       2) SUM( ... )
          İşaretli tutarları toplar → net bakiye. Birden çok satırı tek sayıya indirir.
       3) NVL( ... , 0)
          Hiç satırı olmayan hesapta SUM 0 değil NULL döner. NVL "NULL ise 0 ver" der;
          böylece Java'ya null BigDecimal gelmez (NullPointerException olmaz).

     WHERE account_id = :accountId
          :accountId isimli parametre. @Param("accountId") Java parametresini bu isme bağlar,
          Hibernate onu bind variable'a (?) çevirir: değer SQL metnine gömülmez (SQL injection yok,
          Oracle aynı planı tekrar kullanır).

     nativeQuery = true: saf Oracle SQL (NVL, tablo adı ledger_line). Olmazsa Spring bunu JPQL sanar,
     ledger_line tablosunu tanımaz ve uygulama açılışta hata verir.
     */
    @Query(value = "SELECT NVL(SUM(CASE direction WHEN 'C' THEN amount ELSE -amount END), 0) "
                 + "FROM ledger_line WHERE account_id = :accountId",
           nativeQuery = true)
    BigDecimal balanceOf(@Param("accountId") Long accountId);


    @Query(value = """
            WITH account_lines AS (
                SELECT l.line_id,
                       l.entry_id,
                       l.direction,
                       l.amount,
                       l.created_at,
                       SUM(CASE l.direction WHEN 'C' THEN l.amount ELSE -l.amount END)
                           OVER (PARTITION BY l.account_id
                                 ORDER BY l.created_at, l.line_id
                                 ROWS BETWEEN UNBOUNDED PRECEDING AND CURRENT ROW) AS balance_after
                FROM   ledger_line l
                WHERE  l.account_id = :accountId
            )
            SELECT e.reference_no                 AS "referenceNo",
                   e.transfer_type                AS "transferType",
                   x.direction                    AS "direction",
                   x.amount                       AS "amount",
                   x.balance_after                AS "balanceAfter",
                   cp.iban                        AS "counterpartyIban",
                   e.description                  AS "description",
                   e.booking_date                 AS "bookingDate",
                   e.value_date                   AS "valueDate",
                   SYS_EXTRACT_UTC(x.created_at)  AS "createdAt"
            FROM   account_lines x
            JOIN   journal_entry e  ON e.entry_id = x.entry_id
            JOIN   ledger_line   o  ON o.entry_id = x.entry_id
                                   AND o.line_id <> x.line_id
            JOIN   account       cp ON cp.account_id = o.account_id
            WHERE  e.booking_date >= :fromDate
              AND  e.booking_date <  :toExclusive
            ORDER  BY x.created_at, x.line_id
            OFFSET :offset ROWS FETCH NEXT :size ROWS ONLY
            """, nativeQuery = true)
    List<StatementLine> statementOf(
            @Param("accountId") Long accountId,
            @Param("fromDate") LocalDate fromDate,
            @Param("toExclusive") LocalDate toExclusive,
            @Param("offset") int offset,
            @Param("size") int size
            );

    //Bütün defter: D toplamı − C toplamı. Hiç satır yoksa NULL yerine 0.
    @Query(value = "SELECT NVL(SUM(CASE direction WHEN 'D' THEN amount ELSE -amount END), 0)\n" +
            "FROM   ledger_line", nativeQuery = true)
    BigDecimal ledgerImbalance();

    //2) Satırlarının toplamı sıfır OLMAYAN fişlerin sayısı. Doğru defterde 0.
    @Query(value = "SELECT COUNT(*)\n" + "FROM  (SELECT entry_id\n" +
            "       FROM   ledger_line\n" +
            "       GROUP  BY entry_id\n" +
            "       HAVING SUM(CASE direction WHEN 'D' THEN amount ELSE -amount END) <> 0)",nativeQuery = true)
    Long countUnbalancedEntries();



}
