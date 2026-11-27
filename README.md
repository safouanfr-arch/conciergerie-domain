# Conciergerie

A Java 21 and Spring Boot domain prototype for short-term rental operations. It models the work around a booking, from availability and reservation changes to access, cleaning, inspections, and incident resolution.

## Domain model

| Area | Responsibilities |
| --- | --- |
| Reservations | Booking lifecycle and changes |
| Availability | Availability, blocking and release |
| Operations | Access plans, check-in, no-show rules, cleaning, inspections and incidents |
| Reference data | Owners, staff and properties |
| Shared infrastructure contracts | Repositories, domain events and status transitions |

The operational case aggregate checks rules such as requiring an active access plan for check-in and blocking closure while an incident is open. This snapshot contains the domain, application services and repository contracts. It is currently exercised through unit tests.

## Run the tests

Install JDK 21. The Gradle wrapper downloads the configured Gradle distribution on first use.

```sh
./gradlew test
```

On Windows, use `gradlew.bat test`. The tests cover blocked arrivals, check-in prerequisites, inspection rework, the no-show cutoff, and open incidents.
