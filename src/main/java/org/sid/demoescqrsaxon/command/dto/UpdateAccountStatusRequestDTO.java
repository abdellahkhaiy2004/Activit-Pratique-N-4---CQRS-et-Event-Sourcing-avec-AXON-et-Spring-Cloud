package org.sid.demoescqrsaxon.command.dto;

import org.sid.demoescqrsaxon.enums.AccountStatus;

public record UpdateAccountStatusRequestDTO(String accountId, AccountStatus accountStatus) {
}
