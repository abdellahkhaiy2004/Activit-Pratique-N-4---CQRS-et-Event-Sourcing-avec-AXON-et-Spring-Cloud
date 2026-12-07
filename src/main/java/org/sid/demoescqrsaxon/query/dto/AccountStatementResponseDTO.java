package org.sid.demoescqrsaxon.query.dto;

import org.sid.demoescqrsaxon.query.entities.Account;
import org.sid.demoescqrsaxon.query.entities.AccountOperation;

import java.util.List;

public record AccountStatementResponseDTO(Account account, List<AccountOperation> operations) {
}
