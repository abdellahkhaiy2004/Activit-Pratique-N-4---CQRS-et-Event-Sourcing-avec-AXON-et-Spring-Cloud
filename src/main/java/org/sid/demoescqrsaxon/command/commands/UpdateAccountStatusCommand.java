package org.sid.demoescqrsaxon.command.commands;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.axonframework.modelling.command.TargetAggregateIdentifier;
import org.sid.demoescqrsaxon.enums.AccountStatus;

@Getter
@AllArgsConstructor
public class UpdateAccountStatusCommand {
    @TargetAggregateIdentifier
    private final String id;
    private final AccountStatus accountStatus;
}
