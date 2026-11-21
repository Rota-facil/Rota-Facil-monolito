package com.rota.facil.prefectures.http.exceptions;

public class PrefectureApplicationNotFoundException extends RuntimeException {
    public PrefectureApplicationNotFoundException(String message) {
        super(message);
    }

    public PrefectureApplicationNotFoundException() {
        super("Prefeitura candidata não foi encontrada");
    }
}
