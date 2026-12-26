package org.example.utility;

import org.example.exceptions.InvalidDocumentException;
import org.example.repositories.AccountRepository;
import org.example.testdata.AccountTestData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class AccountValidatorTest {

    @InjectMocks
    AccountTestData data;

    @Mock
    private AccountRepository accRep;

    @InjectMocks
    private AccountValidator validator;

    @Test
    void validate_ShouldPass_WhenPersonDocumentHas11Digits() {
        assertDoesNotThrow(() -> validator.validate(AccountTestData.validPersonRequest()));
    }

    @Test
    void validate_ShouldThrowException_WhenPersonDocumentDoesNotHave11digits() {
        assertThrows(InvalidDocumentException.class, () -> {
            validator.validate(AccountTestData.invalidDocumentPersonRequest());
        });
    }
}
