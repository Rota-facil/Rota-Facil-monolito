package com.rota.facil.places.business.helpers.boardpoints;

import com.rota.facil.places.http.exceptions.BoardPointNotFoundException;
import com.rota.facil.places.persistence.entitites.BoardPointEntity;
import com.rota.facil.places.persistence.repositories.BoardPointRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class FindBoardPointByNameHelper {
    private final BoardPointRepository boardPointRepository;

    public BoardPointEntity execute(String name, UUID prefectureId) {
        return boardPointRepository.findByNameIgnoreCaseAndPrefectureIdAndActiveTrue(name, prefectureId)
                .orElseThrow(() -> new BoardPointNotFoundException("Ponto de embarque não foi encontrado"));
    }
}
