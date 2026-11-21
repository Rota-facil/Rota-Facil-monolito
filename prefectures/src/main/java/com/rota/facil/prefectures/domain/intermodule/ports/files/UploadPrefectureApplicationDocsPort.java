package com.rota.facil.prefectures.domain.intermodule.ports.files;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public interface UploadPrefectureApplicationDocsPort {
    void execute(UUID applicationId, List<MultipartFile> files);
}
