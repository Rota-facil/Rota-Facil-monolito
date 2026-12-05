package com.rota.facil.reports.business.helpers;

import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

final class BytesMultipartFile implements MultipartFile {
    private final String filename;
    private final byte[] content;

    BytesMultipartFile(String filename, byte[] content) { this.filename = filename; this.content = content; }
    public String getName() { return filename; }
    public String getOriginalFilename() { return filename; }
    public String getContentType() { return "application/pdf"; }
    public boolean isEmpty() { return content.length == 0; }
    public long getSize() { return content.length; }
    public byte[] getBytes() { return content; }
    public InputStream getInputStream() throws IOException { return new ByteArrayInputStream(content); }
    public void transferTo(java.io.File destination) throws IOException { java.nio.file.Files.write(destination.toPath(), content); }
}
