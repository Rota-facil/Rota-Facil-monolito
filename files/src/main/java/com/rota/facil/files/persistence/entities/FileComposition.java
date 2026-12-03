package com.rota.facil.files.persistence.entities;

import com.rota.facil.files.domain.enums.FileCategory;
import com.rota.facil.prefectures.persistence.entitites.PrefectureEntity;
import com.rota.facil.users.persistence.entities.UserEntity;

import java.time.LocalDateTime;
import java.util.UUID;

public interface FileComposition {
    FileEntity getFile();

    default UUID getId() { return getFile().getId(); }
    default String getOriginalFilename() { return getFile().getOriginalFilename(); }
    default void setOriginalFilename(String value) { getFile().setOriginalFilename(value); }
    default String getObjectKey() { return getFile().getObjectKey(); }
    default void setObjectKey(String value) { getFile().setObjectKey(value); }
    default UserEntity getCreator() { return getFile().getCreator(); }
    default PrefectureEntity getPrefecture() { return getFile().getPrefecture(); }
    default FileCategory getFileCategory() { return getFile().getFileCategory(); }
    default void setFileCategory(FileCategory category) {getFile().setFileCategory(category);}
    default String getMimeType() { return getFile().getMimeType(); }
    default void setMimeType(String value) { getFile().setMimeType(value); }
    default Long getFileSizeBytes() { return getFile().getFileSizeBytes(); }
    default void setFileSizeBytes(Long value) { getFile().setFileSizeBytes(value); }
    default LocalDateTime getCreatedAt() { return getFile().getCreatedAt(); }

    default void update(String originalFilename, String mimeType, long fileSizeBytes) {
        getFile().update(originalFilename, mimeType, fileSizeBytes);
    }
}
