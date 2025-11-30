package com.example.demo.repository;

import com.example.demo.model.FileMetadata;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.springframework.stereotype.Repository;

/**
 * 使用 ConcurrentHashMap 保存文件元数据，演示场景即可满足。
 */
@Repository
public class InMemoryFileRepository implements FileRepository {

    private final ConcurrentMap<String, FileMetadata> storage = new ConcurrentHashMap<>();

    @Override
    public void save(FileMetadata metadata) {
        storage.put(metadata.getDocumentKey(), metadata);
    }

    @Override
    public Optional<FileMetadata> findByKey(String documentKey) {
        return Optional.ofNullable(storage.get(documentKey));
    }

    @Override
    public List<FileMetadata> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public FileMetadata delete(String documentKey) {
        return storage.remove(documentKey);
    }
}
