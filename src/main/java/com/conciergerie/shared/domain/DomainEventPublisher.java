package com.conciergerie.shared.domain;

import java.util.Collection;

public interface DomainEventPublisher {
    void publish(DomainEvent event);

    default void publishAll(Collection<? extends DomainEvent> events) {
        for (DomainEvent event : events) {
            publish(event);
        }
    }
}
