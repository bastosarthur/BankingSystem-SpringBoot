package org.example.utility;

import org.example.enums.IdentifierType;

public record RecipientIdentifier(IdentifierType type, String value) {

    public String getValue() {
        return value;
    }
}
