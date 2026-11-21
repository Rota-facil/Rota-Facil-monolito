package com.rota.facil.prefectures.domain.intermodule.ports.files;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface UploadPrefectureApplicationDocsPort {
    void execute(List<MultipartFile> files);
}
