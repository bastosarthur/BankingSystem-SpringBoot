package org.example.utility;

import org.example.dto.requests.CreateAccountRequest;
import org.example.entities.Account;
import org.example.entities.AccountCredentials;
import org.example.enums.AccountStatus;
import org.example.enums.AccountType;
import org.example.exceptions.ErrorMessages;
import org.example.exceptions.InvalidDocumentException;
import org.example.exceptions.ResourceAlreadyRegisteredException;
import org.example.repositories.AccountCredentialsRepository;
import org.example.repositories.AccountRepository;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Component;

@Component
public class AccountValidator {

    private final AccountRepository accountRep;

    public AccountValidator(AccountRepository accountRep) {
        this.accountRep = accountRep;
    }

    public void validate(CreateAccountRequest request) {
        int docLength = request.document().length();

        if (((request.type() == AccountType.PERSON && docLength != 11) ||
                (request.type() == AccountType.BUSINESS && docLength != 14))) {
            throw new InvalidDocumentException();
        }
        if (accountRep.existsByCpfOrCnpj(request.document(), request.document())) {
            throw new ResourceAlreadyRegisteredException(ErrorMessages.DOCUMENT_ALREADY_REGISTERED);
        }
        if (accountRep.existsByPhoneIgnoreCase(request.phone())) {
            throw new ResourceAlreadyRegisteredException(ErrorMessages.PHONE_ALREADY_REGISTERED);
        }
        if (accountRep.existsByEmailIgnoreCase(request.email())) {
            throw new ResourceAlreadyRegisteredException(ErrorMessages.EMAIL_ALREADY_REGISTERED);
        }
    }
}
