package org.sid.demoescqrsaxon.query.handlers;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.EventMessage;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.sid.demoescqrsaxon.enums.AccountStatus;
import org.sid.demoescqrsaxon.enums.OperationType;
import org.sid.demoescqrsaxon.events.*;
import org.sid.demoescqrsaxon.query.entities.Account;
import org.sid.demoescqrsaxon.query.entities.AccountOperation;
import org.sid.demoescqrsaxon.query.queries.WatchEventQuery;
import org.sid.demoescqrsaxon.query.repositories.AccountOperationRepository;
import org.sid.demoescqrsaxon.query.repositories.AccountRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@AllArgsConstructor
@Slf4j
public class AccountEventHandler {
    private final AccountRepository accountRepository;
    private final AccountOperationRepository operationRepository;
    private final QueryUpdateEmitter queryUpdateEmitter;

    @EventHandler
    public void on(AccountCreatedEvent event, EventMessage<?> eventMessage) {
        log.info("Projection AccountCreatedEvent {}", event.getAccountId());
        accountRepository.save(Account.builder()
                .id(event.getAccountId())
                .balance(event.getInitialBalance())
                .status(event.getStatus())
                .currency(event.getCurrency())
                .createdAt(eventMessage.getTimestamp())
                .build());
    }

    @EventHandler
    public void on(AccountActivatedEvent event) {
        updateStatus(event.getAccountId(), event.getStatus());
    }

    @EventHandler
    public void on(AccountStatusUpdatedEvent event) {
        updateStatus(event.getAccountId(), event.getAccountStatus());
    }

    @EventHandler
    public void on(AccountCreditedEvent event, EventMessage<?> eventMessage) {
        recordOperation(event.getAccountId(), event.getAmount(), OperationType.CREDIT,
                event.getCurrency(), eventMessage.getTimestamp());
    }

    @EventHandler
    public void on(AccountDebitedEvent event, EventMessage<?> eventMessage) {
        recordOperation(event.getAccountId(), event.getAmount(), OperationType.DEBIT,
                event.getCurrency(), eventMessage.getTimestamp());
    }

    private void updateStatus(String accountId, AccountStatus status) {
        Account account = accountRepository.findById(accountId).orElseThrow();
        account.setStatus(status);
        accountRepository.save(account);
    }

    private void recordOperation(String accountId, double amount, OperationType type,
                                 String currency, Instant date) {
        Account account = accountRepository.findById(accountId).orElseThrow();
        AccountOperation operation = operationRepository.save(AccountOperation.builder()
                .amount(amount)
                .date(date)
                .type(type)
                .currency(currency)
                .account(account)
                .build());
        account.setBalance(account.getBalance() + (type == OperationType.CREDIT ? amount : -amount));
        accountRepository.save(account);
        // Pousse l operation vers les clients abonnes a ce compte
        queryUpdateEmitter.emit(WatchEventQuery.class,
                query -> query.getAccountId().equals(accountId), operation);
    }
}
