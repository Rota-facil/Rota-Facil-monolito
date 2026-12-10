package com.rota.facil.messaging.audit;

import java.time.temporal.TemporalAccessor;
import java.util.*;
import java.util.stream.Collectors;

/** Builds audit text and immutable snapshots from explicitly selected business fields. */
public final class AuditDetails {
    private AuditDetails() {}

    public static Map<String, Object> snapshot(Object... fieldsAndValues) {
        if (fieldsAndValues.length % 2 != 0) throw new IllegalArgumentException("Expected field/value pairs");
        var result = new LinkedHashMap<String, Object>();
        for (int i = 0; i < fieldsAndValues.length; i += 2) {
            result.put((String) fieldsAndValues[i], copy(fieldsAndValues[i + 1]));
        }
        return Collections.unmodifiableMap(result);
    }

    public static List<String> changedFields(Map<String, Object> before, Map<String, Object> after) {
        var fields = new LinkedHashSet<>(before.keySet());
        fields.addAll(after.keySet());
        return fields.stream().filter(field -> !Objects.equals(before.get(field), after.get(field))).toList();
    }

    public static String action(String actor, String action, String name, UUID resourceId) {
        return actor(actor) + " " + action + " " + resource(name, resourceId) + ".";
    }

    public static String updated(String actor, String resourceType, String name, UUID resourceId,
                                 Map<String, Object> before, Map<String, Object> after) {
        var changed = changedFields(before, after);
        if (changed.isEmpty()) {
            return actor(actor) + " enviou uma atualização para " + resourceType + " " + resource(name, resourceId)
                    + ", sem alterações nos dados.";
        }
        String changes = changed.stream().map(field -> label(field) + " de " + value(before.get(field))
                + " para " + value(after.get(field))).collect(Collectors.joining("; "));
        return actor(actor) + " atualizou " + resourceType + " " + resource(name, resourceId) + ": " + changes + ".";
    }

    public static String resource(String name, UUID id) {
        return "\"" + ((name == null || name.isBlank()) ? Objects.toString(id, "não identificado") : name) + "\"";
    }

    private static String actor(String name) {
        return name == null || name.isBlank() ? "Usuário não identificado" : name;
    }

    private static Object copy(Object value) {
        if (value == null || value instanceof String || value instanceof Number || value instanceof Boolean) return value;
        if (value instanceof UUID || value instanceof Enum<?> || value instanceof TemporalAccessor) return value.toString();
        if (value instanceof Map<?, ?> map) {
            var result = new LinkedHashMap<String, Object>();
            map.forEach((key, item) -> result.put(key.toString(), copy(item)));
            return Collections.unmodifiableMap(result);
        }
        if (value instanceof Set<?> set) return set.stream().map(AuditDetails::copy)
                .sorted(Comparator.comparing(Objects::toString)).toList();
        if (value instanceof Collection<?> collection) return collection.stream().map(AuditDetails::copy).toList();
        throw new IllegalArgumentException("Select scalar fields for audit snapshots instead of serializing entities");
    }

    private static String value(Object value) {
        if (value == null) return "não informado";
        if (value instanceof Boolean flag) return flag ? "sim" : "não";
        if (value instanceof Collection<?> collection) return collection.stream().map(AuditDetails::value)
                .collect(Collectors.joining(", ", "[", "]"));
        if (value instanceof Map<?, ?> map) return map.entrySet().stream()
                .map(entry -> label(entry.getKey().toString()) + ": " + value(entry.getValue()))
                .collect(Collectors.joining(", ", "{", "}"));
        return "\"" + value + "\"";
    }

    private static String label(String field) {
        return switch (field) {
            case "name" -> "nome";
            case "email" -> "e-mail";
            case "cpf" -> "CPF";
            case "active" -> "ativo";
            case "plate" -> "placa";
            case "capacity" -> "capacidade";
            case "vehicleType" -> "tipo de veículo";
            case "driver" -> "motorista";
            case "status" -> "situação";
            case "shift" -> "turno";
            case "going", "boardTimeGoing", "institutionTimeGoing" -> "horário de ida";
            case "return", "return_", "boardTimeFinish", "institutionTimeFinish" -> "horário de volta";
            case "goingFinish" -> "fim da ida";
            case "returnFinish" -> "fim da volta";
            case "daysOfWeek" -> "dias da semana";
            case "institutions" -> "instituições";
            case "boardPoints" -> "pontos de embarque";
            case "vehicles" -> "veículos";
            case "reasonOfCancellation" -> "motivo do cancelamento";
            default -> field;
        };
    }
}
