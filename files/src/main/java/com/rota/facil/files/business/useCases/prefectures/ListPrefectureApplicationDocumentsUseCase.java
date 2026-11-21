package com.rota.facil.files.business.useCases.prefectures;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.files.http.dto.response.FileResponse;
import com.rota.facil.files.http.mappers.FileMapper;
import com.rota.facil.files.persistence.repositories.PrefectureApplicationDocumentsRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class ListPrefectureApplicationDocumentsUseCase {
    private final PrefectureApplicationDocumentsRepository prefectureApplicationDocumentsRepository;
    private final FileMapper fileMapper;

    public List<FileResponse> execute(UUID applicationId) {
        return this.prefectureApplicationDocumentsRepository.findAllByPrefectureApplicationId(applicationId)
                .stream()
                .map(this.fileMapper::map)
                .toList();
    }
}
