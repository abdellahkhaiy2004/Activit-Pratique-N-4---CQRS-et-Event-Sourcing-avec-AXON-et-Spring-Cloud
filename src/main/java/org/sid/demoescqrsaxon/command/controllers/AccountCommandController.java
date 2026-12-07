package org.sid.demoescqrsaxon.command.controllers;

import lombok.AllArgsConstructor;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.sid.demoescqrsaxon.command.commands.AddAccountCommand;
import org.sid.demoescqrsaxon.command.commands.CreditAccountCommand;
import org.sid.demoescqrsaxon.command.commands.DebitAccountCommand;
import org.sid.demoescqrsaxon.command.commands.UpdateAccountStatusCommand;
import org.sid.demoescqrsaxon.command.dto.AddNewAccountRequestDTO;
import org.sid.demoescqrsaxon.command.dto.CreditAccountRequestDTO;
import org.sid.demoescqrsaxon.command.dto.DebitAccountRequestDTO;
import org.sid.demoescqrsaxon.command.dto.UpdateAccountStatusRequestDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/commands/account")
@AllArgsConstructor
public class AccountCommandController {
    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    @PostMapping("/add")
    public CompletableFuture<String> addNewAccount(@RequestBody AddNewAccountRequestDTO request) {
        return commandGateway.send(new AddAccountCommand(
                UUID.randomUUID().toString(), request.initialBalance(), request.currency()));
    }

    @PostMapping("/credit")
    public CompletableFuture<String> creditAccount(@RequestBody CreditAccountRequestDTO request) {
        return commandGateway.send(new CreditAccountCommand(
                request.accountId(), request.amount(), request.currency()));
    }

    @PostMapping("/debit")
    public CompletableFuture<String> debitAccount(@RequestBody DebitAccountRequestDTO request) {
        return commandGateway.send(new DebitAccountCommand(
                request.accountId(), request.amount(), request.currency()));
    }

    @PutMapping("/updateStatus")
    public CompletableFuture<String> updateStatus(@RequestBody UpdateAccountStatusRequestDTO request) {
        return commandGateway.send(new UpdateAccountStatusCommand(
                request.accountId(), request.accountStatus()));
    }

    // Consultation directe de l'Event Store pour un compte
    @GetMapping("/events/{accountId}")
    public List<?> eventStore(@PathVariable String accountId) {
        return eventStore.readEvents(accountId).asStream().toList();
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> exceptionHandler(Exception exception) {
        return ResponseEntity.badRequest().body(exception.getMessage());
    }
}
