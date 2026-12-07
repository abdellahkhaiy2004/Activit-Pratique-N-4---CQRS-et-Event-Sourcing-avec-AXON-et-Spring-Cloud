package org.sid.demoescqrsaxon.command.dto;

public record CreditAccountRequestDTO(String accountId, double amount, String currency) {
}
