package com.cetinckaya.mizan.ledger;

import jakarta.persistence.*;



import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "journal_entry")
public class JournalEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE,
            generator = "journal_entry_seq_gen")
    @SequenceGenerator(
            name = "journal_entry_seq_gen",
            sequenceName = "journal_entry_seq",
            allocationSize = 1)
    @Column(name = "entry_id")
    private Long id;

    @Column(name = "reference_no")
    private String referenceNo;

    @Enumerated(EnumType.STRING)
    @Column(name = "transfer_type")
    private TransferType transferType;

    @Column(name = "description")
    private String description;

    @Column(name = "booking_date")
    private LocalDate bookingDate;

    @Column(name = "value_date")
    private LocalDate valueDate;

    @Column(name = "idempotency_key")
    private String idempotencyKey;

    @Column(name = "reverses_entry")
    private Long reversesEntryId;

    @Column(name = "created_at",
        insertable = false,
        updatable = false)
    private OffsetDateTime createdAt;

    public Long getId() {
        return id;
    }

    public String getReferenceNo() {
        return referenceNo;
    }

    public TransferType getTransferType() {
        return transferType;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getBookingDate() {
        return bookingDate;
    }

    public LocalDate getValueDate() {
        return valueDate;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public Long getReversesEntryId() {
        return reversesEntryId;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    protected JournalEntry() {}

    public JournalEntry(String referenceNo, TransferType transferType, String description,
                        LocalDate bookingDate, LocalDate valueDate, String idempotencyKey, Long reversesEntryId ) {
        this.referenceNo = referenceNo;
        this.transferType = transferType;
        this.description = description;
        this.bookingDate = bookingDate;
        this.valueDate = valueDate;
        this.idempotencyKey = idempotencyKey;
        this.reversesEntryId = reversesEntryId;
    }


}
