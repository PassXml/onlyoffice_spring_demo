package com.example.demo.service;

import com.example.demo.model.FileMetadata;
import com.example.demo.repository.FileRepository;
import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

/**
 * 负责演示场景的文件落盘与元数据管理，后续可替换为对象存储实现。
 */
@Service
@RequiredArgsConstructor
public class FileService {

    private static final String STORAGE_DIR = "onlyoffice-demo-files";

    private final FileRepository fileRepository;

    private Path rootDir;

    @PostConstruct
    void initStorage() {
        try {
            rootDir = Files.createDirectories(Path.of(System.getProperty("java.io.tmpdir"), STORAGE_DIR));
        } catch (IOException ex) {
            throw new IllegalStateException("无法创建临时存储目录", ex);
        }
    }

    /**
     * 保存文件到磁盘，并返回元数据。
     */
    public FileMetadata store(MultipartFile file, String ownerId, String ownerName) {
        if (file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "上传文件为空");
        }
        ensureInitialized();
        String documentKey = UUID.randomUUID().toString();
        String extension = detectExtension(file.getOriginalFilename());
        String filename = extension == null ? documentKey : documentKey + "." + extension;
        Path target = rootDir.resolve(filename);
        try {
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "保存文件失败", ex);
        }
        FileMetadata metadata = FileMetadata.builder()
                .documentKey(documentKey)
                .originalFilename(file.getOriginalFilename())
                .extension(extension)
                .storagePath(target.toString())
                .size(file.getSize())
                .uploadedAt(Instant.now())
                .ownerId(ownerId)
                .ownerName(ownerName)
                .build();
        fileRepository.save(metadata);
        return metadata;
    }

    /**
     * 查看当前所有文件，按上传时间倒序。
     */
    public List<FileMetadata> listFiles() {
        return fileRepository.findAll().stream()
                .sorted(Comparator.comparing(FileMetadata::getUploadedAt).reversed())
                .collect(Collectors.toList());
    }

    /**
     * 查询指定文件，若不存在抛出 404。
     */
    public FileMetadata getFile(String documentKey) {
        return fileRepository.findByKey(documentKey)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "文件不存在"));
    }

    /**
     * 删除文件与元数据。
     */
    public void delete(String documentKey) {
        FileMetadata metadata = fileRepository.delete(documentKey);
        if (metadata == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "文件不存在");
        }
        try {
            Files.deleteIfExists(Path.of(metadata.getStoragePath()));
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "删除文件失败", ex);
        }
    }

    /**
     * 读取文件内容，提供下载与 OnlyOffice 预览。
     */
    public Resource loadAsResource(String storagePath) {
        FileSystemResource resource = new FileSystemResource(storagePath);
        if (!resource.exists()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "文件已被移除");
        }
        return resource;
    }

    private void ensureInitialized() {
        if (rootDir == null) {
            initStorage();
        }
    }

    private String detectExtension(String filename) {
        if (!StringUtils.hasText(filename) || !filename.contains(".")) {
            return null;
        }
        return StringUtils.getFilenameExtension(filename);
    }
}
