package org.sid.demoescqrsaxon.query.handlers;

import lombok.AllArgsConstructor;
import org.axonframework.queryhandling.QueryHandler;
import org.sid.demoescqrsaxon.query.dto.AccountStatementResponseDTO;
import org.sid.demoescqrsaxon.query.dto.AccountsResponseDTO;
import org.sid.demoescqrsaxon.query.entities.Account;
import org.sid.demoescqrsaxon.query.entities.AccountOperation;
import org.sid.demoescqrsaxon.query.queries.GetAccountStatementQuery;
import org.sid.demoescqrsaxon.query.queries.GetAllAccountsQuery;
import org.sid.demoescqrsaxon.query.queries.WatchEventQuery;
import org.sid.demoescqrsaxon.query.repositories.AccountOperationRepository;
import org.sid.demoescqrsaxon.query.repositories.AccountRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@AllArgsConstructor
public class AccountQueryHandler {
    private final AccountRepository accountRepository;
    private final AccountOperationRepository operationRepository;

    @QueryHandler
    public AccountsResponseDTO on(GetAllAccountsQuery query) {
        return new AccountsResponseDTO(accountRepository.findAll());
    }

    @QueryHandler
    public AccountStatementResponseDTO on(GetAccountStatementQuery query) {
        Account account = accountRepository.findById(query.getAccountId())
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + query.getAccountId()));
        List<AccountOperation> operations = operationRepository.findByAccountIdOrderByDateAsc(query.getAccountId());
        return new AccountStatementResponseDTO(account, operations);
    }

    @QueryHandler
    public AccountOperation on(WatchEventQuery query) {
        return AccountOperation.builder().build();
    }
}
