package org.sid.demoescqrsaxon.command.dto;

public record DebitAccountRequestDTO(String accountId, double amount, String currency) {
}
