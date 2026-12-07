package com.rota.facil.notification.fixture;
import com.rota.facil.messaging.events.internal.*;
import java.util.List;
import java.util.UUID;
public final class NotificationFixture {
    private NotificationFixture() {}
    public static UserCreatedEvent account() { return new UserCreatedEvent("Ana", "ana@example.com", "Cidade"); }
    public static CreateDefaultAdminUserEvent admin() { return new CreateDefaultAdminUserEvent(UUID.randomUUID(), "Cidade", "Ana", "ana@example.com", "12345678900", "test-password"); }
    public static DriverCreatedEvent driver() { return new DriverCreatedEvent("Ana", "ana@example.com", "test-password", "Cidade"); }
    public static DocumentEvaluatedEvent document(String status) { return new DocumentEvaluatedEvent("Ana", "ana@example.com", "CNH", status); }
    public static PrefectureApplicationEvaluatedEvent prefecture(String status) { return new PrefectureApplicationEvaluatedEvent("Cidade", "Ana", "ana@example.com", status, "Motivo", "https://example.com/tracking"); }
    public static EmailRecipient student() { return new EmailRecipient("Ana", "ana@example.com"); }
    public static EmailRecipient tripDriver() { return new EmailRecipient("Paulo", "paulo@example.com"); }
    public static TripStartedEvent started(boolean students) { return new TripStartedEvent(UUID.randomUUID(), "Rota", students ? List.of(student()) : List.of(), tripDriver()); }
    public static TripFinishedEvent finished(boolean driver) { return new TripFinishedEvent(UUID.randomUUID(), "Rota", List.of(student()), driver ? tripDriver() : null); }
    public static TripCancelledEvent cancelled(boolean driver) { return new TripCancelledEvent(UUID.randomUUID(), "Rota", "Motivo", List.of(student()), driver ? tripDriver() : null); }
}
