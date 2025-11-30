package com.example.demo.controller;

import com.example.demo.dto.DocumentConfigRequest;
import com.example.demo.dto.DocumentConfigResponse;
import com.example.demo.dto.DocumentVersionResponse;
import com.example.demo.dto.FileInfoResponse;
import com.example.demo.dto.FileUploadResponse;
import com.example.demo.dto.OpenEditorRequest;
import com.example.demo.model.FileMetadata;
import com.example.demo.service.DocumentFacade;
import com.example.demo.service.DocumentUsageService;
import com.example.demo.service.FileService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * 文件演示接口，囊括上传、删除、在线编辑、版本查询等场景。
 */
@RestController
@RequestMapping("/files")
@RequiredArgsConstructor
public class FileController {

    private static final Logger log = LoggerFactory.getLogger(FileController.class);

    private static final String DEFAULT_USER_ID = "demo-user";
    private static final String DEFAULT_USER_NAME = "演示用户";

    private final FileService fileService;
    private final DocumentFacade documentFacade;
    private final DocumentUsageService documentUsageService;

    /**
     * 上传文件并返回文档 key，后续据此生成 OnlyOffice 配置。
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FileUploadResponse> upload(@RequestParam("file") MultipartFile file,
                                                     @RequestParam(value = "userId", required = false) String userId,
                                                     @RequestParam(value = "userName", required = false) String userName,
                                                     HttpServletRequest request) {
        FileMetadata metadata = fileService.store(file,
                Optional.ofNullable(userId).filter(id -> !id.isBlank()).orElse(DEFAULT_USER_ID),
                Optional.ofNullable(userName).filter(name -> !name.isBlank()).orElse(DEFAULT_USER_NAME));
        log.info("上传文件成功 documentKey={} size={} uploader={}", metadata.getDocumentKey(), metadata.getSize(), metadata.getOwnerId());
        return ResponseEntity.ok(toUploadResponse(metadata, request));
    }

    /**
     * 列出当前内存中的所有文件，便于快速切换文档。
     */
    @GetMapping
    public ResponseEntity<List<FileInfoResponse>> list(HttpServletRequest request) {
        List<FileInfoResponse> responses = fileService.listFiles().stream()
                .map(meta -> toInfoResponse(meta, request))
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    /**
     * 删除指定文件（元数据 + 磁盘文件），演示最基本的文件管理能力。
     */
    @DeleteMapping("/{documentKey}")
    public ResponseEntity<Void> delete(@PathVariable String documentKey) {
        fileService.delete(documentKey);
        documentUsageService.remove(documentKey);
        log.info("删除文件 documentKey={}", documentKey);
        return ResponseEntity.noContent().build();
    }

    /**
     * 返回文件内容，供 Document Server 下载编辑。
     */
    @GetMapping("/{documentKey}/content")
    public ResponseEntity<Resource> download(@PathVariable String documentKey) {
        FileMetadata metadata = fileService.getFile(documentKey);
        Resource resource = fileService.loadAsResource(metadata.getStoragePath());
        String downloadName = Optional.ofNullable(metadata.getOriginalFilename()).orElse(metadata.getDocumentKey());
        MediaType mediaType = MediaTypeFactory.getMediaType(downloadName)
                .orElse(MediaType.APPLICATION_OCTET_STREAM);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + downloadName + "\"")
                .contentLength(metadata.getSize())
                .contentType(mediaType)
                .body(resource);
    }

    /**
     * 为指定文件生成 OnlyOffice 编辑配置，演示在线编辑功能。
     */
    @PostMapping("/{documentKey}/config")
    public ResponseEntity<DocumentConfigResponse> openEditor(@PathVariable String documentKey,
                                                             @RequestBody OpenEditorRequest editorRequest,
                                                             HttpServletRequest request) {
        FileMetadata metadata = fileService.getFile(documentKey);
        DocumentConfigRequest configRequest = DocumentConfigRequest.builder()
                .documentKey(metadata.getDocumentKey())
                .title(Optional.ofNullable(metadata.getOriginalFilename()).orElse("演示文档"))
                .fileType(Optional.ofNullable(metadata.getExtension()).orElse("docx"))
                .fileUrl(buildDownloadUrl(request, documentKey))
                .userId(Optional.ofNullable(editorRequest.getUserId()).filter(id -> !id.isBlank()).orElse(DEFAULT_USER_ID))
                .userName(Optional.ofNullable(editorRequest.getUserName()).filter(name -> !name.isBlank()).orElse(DEFAULT_USER_NAME))
                .editable(editorRequest.isEditable())
                .downloadable(editorRequest.isDownloadable())
                .build();
        log.info("生成文件编辑配置 documentKey={} editable={} downloadable={}",
                metadata.getDocumentKey(), editorRequest.isEditable(), editorRequest.isDownloadable());
        return ResponseEntity.ok(documentFacade.createConfig(configRequest));
    }

    /**
     * 查看指定文件的历史版本，底层复用 DocumentFacade。
     */
    @GetMapping("/{documentKey}/versions")
    public ResponseEntity<List<DocumentVersionResponse>> versions(@PathVariable String documentKey) {
        return ResponseEntity.ok(documentFacade.listVersions(documentKey));
    }

    private FileUploadResponse toUploadResponse(FileMetadata metadata, HttpServletRequest request) {
        return FileUploadResponse.builder()
                .documentKey(metadata.getDocumentKey())
                .fileName(metadata.getOriginalFilename())
                .size(metadata.getSize())
                .uploadedAt(metadata.getUploadedAt())
                .downloadUrl(buildDownloadUrl(request, metadata.getDocumentKey()))
                .build();
    }

    private FileInfoResponse toInfoResponse(FileMetadata metadata, HttpServletRequest request) {
        return FileInfoResponse.builder()
                .documentKey(metadata.getDocumentKey())
                .fileName(metadata.getOriginalFilename())
                .size(metadata.getSize())
                .uploadedAt(metadata.getUploadedAt())
                .downloadUrl(buildDownloadUrl(request, metadata.getDocumentKey()))
                .build();
    }

    private String buildDownloadUrl(HttpServletRequest request, String documentKey) {
        return ServletUriComponentsBuilder.fromContextPath(request)
                .path("/files/")
                .path(documentKey)
                .path("/content")
                .toUriString();
    }
}
