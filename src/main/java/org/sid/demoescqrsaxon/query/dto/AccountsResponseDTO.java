package org.sid.demoescqrsaxon.query.dto;

import org.sid.demoescqrsaxon.query.entities.Account;

import java.util.List;

// Enveloppe la liste pour conserver le type Account lors du passage JSON par Axon Server
public record AccountsResponseDTO(List<Account> accounts) {
}
