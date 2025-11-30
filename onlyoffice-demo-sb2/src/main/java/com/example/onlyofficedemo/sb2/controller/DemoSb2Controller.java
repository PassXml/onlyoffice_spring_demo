package com.example.onlyofficedemo.sb2.controller;

import com.example.onlyoffice.sb2.dto.DocumentInfo;
import com.example.onlyoffice.sb2.dto.EditConfigRequest;
import com.example.onlyoffice.sb2.dto.EditConfigResponse;
import com.example.onlyoffice.sb2.dto.UserInfo;
import com.example.onlyoffice.sb2.service.OnlyOfficeService;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Spring Boot 2 示例，向外提供 `/demo-sb2/config` 接口用于验证 Starter。
 */
@RestController
@RequestMapping("/demo-sb2")
@RequiredArgsConstructor
public class DemoSb2Controller {

    private final OnlyOfficeService onlyOfficeService;

    /**
     * 返回最小可运行的配置，方便快速联调。
     */
    @GetMapping("/config")
    public ResponseEntity<Map<String, Object>> config() {
        EditConfigRequest request = EditConfigRequest.builder()
                .document(DocumentInfo.builder()
                        .key("sb2-doc-001")
                        .title("SB2 示例文档")
                        .fileType("docx")
                        .url("http://localhost:8080/sb2.docx")
                        .build())
                .user(UserInfo.builder()
                        .id("sb2-user")
                        .name("SB2用户")
                        .canEdit(true)
                        .canDownload(true)
                        .build())
                .metadata(Map.of("goback", true))
                .build();
        EditConfigResponse response = onlyOfficeService.createEditorConfig(request);
        return ResponseEntity.ok(response.getConfig().toPayloadMap());
    }
}
