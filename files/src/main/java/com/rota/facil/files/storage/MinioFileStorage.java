package com.rota.facil.files.storage;

import com.rota.facil.files.persistence.entities.PrefectureApplicationDocumentsEntity;
import io.minio.*;
import io.minio.http.Method;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
public class MinioFileStorage implements FileStorage {
    private final MinioClient minioClient;
    private final MinioClient publicMinioClient;
    private final MinioProperties properties;

    public MinioFileStorage(MinioClient minioClient,
                            @Qualifier("publicMinioClient") MinioClient publicMinioClient,
                            MinioProperties properties) {
        this.minioClient = minioClient;
        this.publicMinioClient = publicMinioClient;
        this.properties = properties;
    }

    @Override
    public void upload(MultipartFile file, String objectKey) {
        try {
            minioClient.putObject(PutObjectArgs.builder().bucket(properties.bucketName()).object(objectKey)
                    .stream(file.getInputStream(), file.getSize(), -1).contentType(file.getContentType()).build());
        } catch (Exception exception) {
            throw new IllegalStateException("Não foi possível armazenar o arquivo", exception);
        }
    }

    @Override
    public String createTemporaryUrl(String objectKey) {
        try {
            return this.publicMinioClient.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder()
                    .bucket(this.properties.bucketName()).object(objectKey).method(Method.GET)
                    .expiry(2, TimeUnit.DAYS).build());
        } catch (Exception exception) {
            throw new IllegalStateException("Não foi possível gerar a URL do arquivo", exception);
        }
    }

    @Override
    public void delete(String objectKey) {
        try {
            publicMinioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(this.properties.bucketName())
                            .object(objectKey)
                            .build()
            );
        } catch (Exception exception) {
            throw new IllegalStateException("Não foi possível gerar a URL do arquivo", exception);
        }
    }

    @Override
    public void moveObject(String sourcePath, String destinationPath) {

        if (sourcePath.equals(destinationPath)) {
            return;
        }

        try {
            minioClient.copyObject(
                    CopyObjectArgs.builder()
                            .bucket(this.properties.bucketName())
                            .object(destinationPath)
                            .source(
                                    CopySource.builder()
                                            .bucket(this.properties.bucketName())
                                            .object(sourcePath)
                                            .build()
                            )
                            .build()
            );

            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(this.properties.bucketName())
                            .object(sourcePath)
                            .build()
            );
        } catch (Exception e) {
            throw new IllegalStateException("Não foi possivel trocar o arquivo de pasta arquivo", e);
        }

    }
}
