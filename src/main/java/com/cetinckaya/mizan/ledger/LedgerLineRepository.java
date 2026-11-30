package com.cetinckaya.mizan.ledger;

import org.springframework.data.jpa.repository.JpaRepository;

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
}
