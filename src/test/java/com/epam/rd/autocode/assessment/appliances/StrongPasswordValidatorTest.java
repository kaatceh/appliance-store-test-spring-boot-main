package com.epam.rd.autocode.assessment.appliances;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.epam.rd.autocode.assessment.appliances.validation.StrongPasswordValidator;

class StrongPasswordValidatorTest {

    private StrongPasswordValidator validator;

    @BeforeEach
    void setUp() {
        validator = new StrongPasswordValidator();
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "Pass1!",
        "Store@2026",
        "Abc123$xyz",
        "P@ssw0rd1234567" // ровно 15 символов
    })
    void shouldAcceptValidPasswords(String password) {
        assertTrue(validator.isValid(password, null));
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "Pa1!",              // короче 6 символов
        "P@ssw0rd12345678",  // длиннее 15 символов (16)
        "123456!",           // нет букв
        "Password!",         // нет цифр
        "Password1",         // нет спецсимвола
        "Pass 1!",           // есть пробел
        "   "                // только пробелы
    })
    void shouldRejectInvalidPasswords(String password) {
        assertFalse(validator.isValid(password, null));
    }

    @Test
    void shouldRejectNullAndEmpty() {
        assertFalse(validator.isValid(null, null));
        assertFalse(validator.isValid("", null));
    }
}