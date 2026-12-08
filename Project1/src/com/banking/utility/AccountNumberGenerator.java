package com.banking.utility;

import java.util.UUID;

public class AccountNumberGenerator {
    public static long generateAccountNumber() {
        UUID uuid = UUID.randomUUID();
        return uuid.getMostSignificantBits();
    }
}
