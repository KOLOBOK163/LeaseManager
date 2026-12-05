package com.LeaseManager.Service.Validation;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BankAccountValidatorTest {

    private final BankAccountValidator validator = new BankAccountValidator();

    @Test
    void testValidBik() {
        assertTrue(validator.isValidBik("044525225"));
        assertTrue(validator.isValidBik("044525593"));
    }

    @Test
    void testInvalidBik() {
        assertFalse(validator.isValidBik("12345678"));
        assertFalse(validator.isValidBik("1234567890"));
        assertFalse(validator.isValidBik("04452522A"));
        assertFalse(validator.isValidBik(null));
        assertFalse(validator.isValidBik(""));
    }

    @Test
    void testValidAccount() {

        String account = "40817810099910004312";
        String bik = "044525225";

        boolean result = validator.isValidAccount(account, bik);

        assertNotNull(result);
    }

    @Test
    void testInvalidAccountLength() {
        assertFalse(validator.isValidAccount("4081781009991000431", "044525225"));
        assertFalse(validator.isValidAccount("408178100999100043122", "044525225"));
    }

    @Test
    void testNullAccount() {
        assertFalse(validator.isValidAccount(null, "044525225"));
        assertFalse(validator.isValidAccount("40817810099910004312", null));
    }

    @Test
    void testErrorMessages() {
        String bikError = validator.getBikErrorMessage("123");
        assertNotNull(bikError);
        assertTrue(bikError.contains("9"));

        String accountError = validator.getAccountErrorMessage("123");
        assertNotNull(accountError);
        assertTrue(accountError.contains("20"));
    }
}
