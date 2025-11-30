package com.example.demo.repository;

import com.example.demo.model.FileMetadata;
import java.util.List;
import java.util.Optional;

/**
 * 抽象文件元数据的存储实现，便于后续切换到数据库或对象存储。
 */
public interface FileRepository {

    void save(FileMetadata metadata);

    Optional<FileMetadata> findByKey(String documentKey);

    List<FileMetadata> findAll();

    FileMetadata delete(String documentKey);
}
