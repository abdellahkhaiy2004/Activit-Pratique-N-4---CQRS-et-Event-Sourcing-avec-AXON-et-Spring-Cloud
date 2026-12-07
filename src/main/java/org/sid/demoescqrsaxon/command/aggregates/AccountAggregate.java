package org.sid.demoescqrsaxon.command.aggregates;

import lombok.extern.slf4j.Slf4j;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;
import org.sid.demoescqrsaxon.command.commands.AddAccountCommand;
import org.sid.demoescqrsaxon.command.commands.CreditAccountCommand;
import org.sid.demoescqrsaxon.command.commands.DebitAccountCommand;
import org.sid.demoescqrsaxon.command.commands.UpdateAccountStatusCommand;
import org.sid.demoescqrsaxon.enums.AccountStatus;
import org.sid.demoescqrsaxon.events.*;

@Aggregate
@Slf4j
public class AccountAggregate {
    @AggregateIdentifier
    private String accountId;
    private double balance;
    private AccountStatus status;

    // Constructeur sans argument obligatoire pour Axon
    public AccountAggregate() {
    }

    // Fonction de decision : creation du compte
    @CommandHandler
    public AccountAggregate(AddAccountCommand command) {
        log.info("AddAccountCommand received");
        if (command.getInitialBalance() <= 0) {
            throw new IllegalArgumentException("Balance must be positive");
        }
        AggregateLifecycle.apply(new AccountCreatedEvent(
                command.getId(), command.getInitialBalance(), AccountStatus.CREATED, command.getCurrency()));
        AggregateLifecycle.apply(new AccountActivatedEvent(command.getId(), AccountStatus.ACTIVATED));
    }

    // Fonction d'evolution : application des evenements sur l'etat
    @EventSourcingHandler
    public void on(AccountCreatedEvent event) {
        this.accountId = event.getAccountId();
        this.balance = event.getInitialBalance();
        this.status = event.getStatus();
    }

    @EventSourcingHandler
    public void on(AccountActivatedEvent event) {
        this.status = event.getStatus();
    }

    @CommandHandler
    public void handle(CreditAccountCommand command) {
        log.info("CreditAccountCommand received");
        checkActivated(command.getId());
        if (command.getAmount() <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        AggregateLifecycle.apply(new AccountCreditedEvent(
                command.getId(), command.getAmount(), command.getCurrency()));
    }

    @EventSourcingHandler
    public void on(AccountCreditedEvent event) {
        this.balance += event.getAmount();
    }

    @CommandHandler
    public void handle(DebitAccountCommand command) {
        log.info("DebitAccountCommand received");
        checkActivated(command.getId());
        if (command.getAmount() <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        if (this.balance < command.getAmount()) {
            throw new IllegalStateException("Balance not sufficient");
        }
        AggregateLifecycle.apply(new AccountDebitedEvent(
                command.getId(), command.getAmount(), command.getCurrency()));
    }

    @EventSourcingHandler
    public void on(AccountDebitedEvent event) {
        this.balance -= event.getAmount();
    }

    @CommandHandler
    public void handle(UpdateAccountStatusCommand command) {
        log.info("UpdateAccountStatusCommand received");
        if (command.getAccountStatus() == this.status) {
            throw new IllegalStateException("This account is already in " + command.getAccountStatus());
        }
        AggregateLifecycle.apply(new AccountStatusUpdatedEvent(command.getId(), command.getAccountStatus()));
    }

    @EventSourcingHandler
    public void on(AccountStatusUpdatedEvent event) {
        this.status = event.getAccountStatus();
    }

    private void checkActivated(String id) {
        if (this.status != AccountStatus.ACTIVATED) {
            throw new IllegalStateException("The account " + id + " is not activated");
        }
    }
}
