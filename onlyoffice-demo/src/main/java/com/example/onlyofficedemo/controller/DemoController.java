package com.example.onlyofficedemo.controller;

import com.example.onlyoffice.dto.DocumentInfo;
import com.example.onlyoffice.dto.EditConfigRequest;
import com.example.onlyoffice.dto.EditConfigResponse;
import com.example.onlyoffice.dto.UserInfo;
import com.example.onlyoffice.service.OnlyOfficeService;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Demo 模块：无需额外 DTO，直接展示 starter 的最小调用。
 */
@RestController
@RequestMapping("/demo")
@RequiredArgsConstructor
public class DemoController {

    private final OnlyOfficeService onlyOfficeService;

    /**
     * 返回最小可运行的配置对象，方便第三方直接复制调试。
     */
    @GetMapping("/config")
    public ResponseEntity<Map<String, Object>> demoConfig() {
        EditConfigRequest request = EditConfigRequest.builder()
                .document(DocumentInfo.builder()
                        .key("demo-doc-001")
                        .title("示例文档")
                        .fileType("docx")
                        .url("http://localhost:8080/example.docx")
                        .build())
                .user(UserInfo.builder()
                        .id("demo-user")
                        .name("Demo 用户")
                        .canEdit(true)
                        .canDownload(true)
                        .build())
                .metadata(Map.of("compactToolbar", true))
                .build();
        EditConfigResponse response = onlyOfficeService.createEditorConfig(request);
        return ResponseEntity.ok(response.getConfig().toPayloadMap());
    }
}
