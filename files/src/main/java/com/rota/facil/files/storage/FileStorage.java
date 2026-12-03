package com.rota.facil.files.storage;
import com.rota.facil.files.persistence.entities.PrefectureApplicationDocumentsEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface FileStorage {
    void upload(MultipartFile file, String objectKey);
    String createTemporaryUrl(String objectKey);
    void delete(String objectKey);
    void moveObject(String sourcePath, String destinationPath);
}
