package com.cetinckaya.mizan.ledger;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface JournalEntryRepository extends JpaRepository<JournalEntry, Long> {

    @Query(value = "SELECT 'MZN' || TO_CHAR(SYSDATE, 'YYYYMMDD') || LPAD(reference_no_seq.NEXTVAL, 9, '0') FROM DUAL",
            nativeQuery = true)
    String nextReferenceNo();


    Optional<JournalEntry> findByIdempotencyKey(String idempotencyKey);
}
