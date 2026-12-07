package org.sid.demoescqrsaxon.events;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.sid.demoescqrsaxon.enums.AccountStatus;

@Getter
@AllArgsConstructor
public class AccountActivatedEvent {
    private final String accountId;
    private final AccountStatus status;
}
