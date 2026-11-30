/**
 * Money transfer flow: request validation, idempotency and transfer types
 * (HAVALE, EFT, FAST).
 * <p>
 * A transfer is recorded through the ledger package's service, never by writing
 * ledger tables directly.
 */
package com.cetinckaya.mizan.transfer;
