/**
 * Double-entry ledger: journal entries, ledger lines, balances and account statements.
 * <p>
 * This package is the only place that writes ledger lines. Lines are never updated
 * or deleted; a correction is a new reversal entry.
 */
package com.cetinckaya.mizan.ledger;
