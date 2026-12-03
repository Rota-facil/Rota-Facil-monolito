package com.rota.facil.files.business.helpers;

import com.rota.facil.files.http.exceptions.FileNotFoundException;
import com.rota.facil.files.persistence.entities.FileEntity;
import com.rota.facil.files.persistence.repositories.FileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class FindFileByIdHelper {
    private final FileRepository fileRepository;

    public FileEntity execute(UUID fileId, UUID prefectureId) {
        return this.fileRepository.findByIdAndPrefectureId(fileId, prefectureId)
                .orElseThrow(FileNotFoundException::new);
    }
}
