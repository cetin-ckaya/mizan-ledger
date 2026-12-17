package com.cetinckaya.mizan.transfer;

import com.cetinckaya.mizan.account.AccountResponse;
import com.cetinckaya.mizan.account.AccountService;
import com.cetinckaya.mizan.account.AccountStatus;
import com.cetinckaya.mizan.account.AccountType;
import com.cetinckaya.mizan.ledger.LedgerService;
import com.cetinckaya.mizan.ledger.PostedEntry;
import com.cetinckaya.mizan.ledger.RecordedTransfer;
import com.cetinckaya.mizan.ledger.TransferType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Optional;


@Service
public class TransferService {

    private static final LocalTime EFT_OPEN = LocalTime.of(8, 30);
    private static final LocalTime EFT_CLOSE = LocalTime.of(17, 30);
    private static final BigDecimal FAST_MAX_AMOUNT = new BigDecimal("300000");

    private final AccountService accountService;
    private final LedgerService ledgerService;
    private final Clock clock;


    public TransferService(AccountService accountService, LedgerService ledgerService, Clock clock) {
        this.accountService = accountService;
        this.ledgerService = ledgerService;
        this.clock = clock;
    }


    /*
    Varsayılan propagation REQUIRED: "Açık bir transaction varsa ona katıl, yoksa yeni aç."
    Ledger yazımı transferin transaction'ına katılır. Ledger'da hata çıkarsa transferin tamamı geri alınır. İstediğimiz de bu.
     */
    @Transactional
    public TransferResponse transfer(TransferRequest transferRequest) {

        if (transferRequest.sourceIban().equals(transferRequest.targetIban())) {
            throw new IllegalArgumentException("Source and target account must be different");
        }

        AccountResponse source = accountService.getByIban(transferRequest.sourceIban());
        AccountResponse target = accountService.getByIban(transferRequest.targetIban());

        boolean fromInternal = source.accountType() == AccountType.INTERNAL;

        if (source.accountType() != AccountType.INTERNAL) {
            accountService.lockedAccount(source.id());
        }


        Optional<RecordedTransfer> existing = ledgerService.findByIdempotencyKey(transferRequest.idempotencyKey());

        if (existing.isPresent()) {
            RecordedTransfer recorded = existing.get();

            //İçerik aynı mı?
            boolean sameRequest =
                    recorded.sourceAccountId().equals(source.id())
                    && recorded.targetAccountId().equals(target.id())
                    && recorded.amount().compareTo(transferRequest.amount()) == 0
                    && recorded.transferType() == transferRequest.transferType();

            if (!sameRequest) {
                throw new IllegalStateException("Idempotency key reused with a different request");
            }

            return new TransferResponse(
                    recorded.entryId(),
                    recorded.referenceNo(),
                    transferRequest.sourceIban(),
                    transferRequest.targetIban(),
                    recorded.amount(),
                    recorded.transferType(),
                    recorded.bookingDate(),
                    recorded.valueDate()
            );
        }





        if (source.status() != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Source account is not active: " + source.iban() + " (" + source.status() + ")");
        }
        if (target.status() != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Target account is not active: " + target.iban() + " (" + target.status() + ")");
        }
        if (source.currency() != target.currency()) {
            throw new IllegalArgumentException("Currency mismatch: source " + source.currency() + ", target " + target.currency());
        }

        if (transferRequest.transferType() == TransferType.NAKIT && !fromInternal) {
            throw new IllegalArgumentException("NAKIT is only allowed from an internal account");
        }

        if (fromInternal && transferRequest.transferType() != TransferType.NAKIT) {
            throw new IllegalArgumentException("Internal accounts can only be used for NAKIT");
        }

        //EFT işleminini hangi şartları sağlaması gerektiğini kontrol ettiğimiz koşul bloğu.
        if (transferRequest.transferType() == TransferType.EFT) {
            LocalDateTime now =  LocalDateTime.now(clock);

            DayOfWeek day = now.getDayOfWeek();
            LocalTime time = now.toLocalTime();

            boolean weekend = day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY;

            boolean inHours = !time.isBefore(EFT_OPEN) && time.isBefore(EFT_CLOSE);

            if (weekend || !inHours) {
                throw new IllegalStateException("EFT is only available on weekdays between 08:30 and 17:30 (Europe/Istanbul)");
            }
        }

        if (transferRequest.transferType() == TransferType.FAST && transferRequest.amount().compareTo(FAST_MAX_AMOUNT) > 0) {
            throw new IllegalArgumentException("FAST amount must not exceed " + FAST_MAX_AMOUNT + " TRY");
        }

        // Hesaba özel limit: tabloda satır varsa uygula, yoksa sadece genel kurallar geçerli.
        Optional<BigDecimal> accountLimit = accountService.findTransferLimit(
                source.id(),
                transferRequest.transferType().name());

        if (accountLimit.isPresent() && transferRequest.amount().compareTo(accountLimit.get()) > 0) {
            throw new IllegalStateException("Amount exceeds the account's " + transferRequest.transferType()
                    + " limit of " + accountLimit.get() + " TRY");
        }

        if (!fromInternal) {
            BigDecimal balance = ledgerService.getBalance(source.id());

            if (balance.compareTo(transferRequest.amount()) < 0) {
                throw new IllegalStateException("Insufficient balance");
            }
        }



        PostedEntry posted = ledgerService.postTransfer(
                source.id(),
                target.id(),
                transferRequest.amount(),
                source.currency(),
                transferRequest.transferType(),
                transferRequest.description(),
                transferRequest.idempotencyKey()
        );

        return new TransferResponse(
                posted.entryId(),
                posted.referenceNo(),
                transferRequest.sourceIban(),
                transferRequest.targetIban(),
                transferRequest.amount(),
                transferRequest.transferType(),
                posted.bookingDate(),
                posted.valueDate()
        );
    }
}
