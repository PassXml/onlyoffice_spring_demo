package com.example.demo.controller;

import com.example.demo.dto.CallbackRequest;
import com.example.demo.dto.CompareRequest;
import com.example.demo.dto.CompareResponse;
import com.example.demo.dto.DocumentConfigRequest;
import com.example.demo.dto.DocumentConfigResponse;
import com.example.demo.dto.DocumentUsageSummaryResponse;
import com.example.demo.dto.DocumentVersionResponse;
import com.example.demo.service.DocumentFacade;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 对外暴露的 REST 接口，串联业务请求与 Facade：
 * <ul>
 *     <li>`/config`：根据业务参数生成编辑配置</li>
 *     <li>`/callback`：接收 Document Server 回调并执行校验</li>
 *     <li>`/{key}/versions`：查询历史版本列表</li>
 * </ul>
 */
@RestController
@RequestMapping("/documents")
@RequiredArgsConstructor
public class DocumentController {

    private static final Logger log = LoggerFactory.getLogger(DocumentController.class);

    private final DocumentFacade documentFacade;

    /**
     * 生成编辑配置，供前端初始化 OnlyOffice 编辑器。
     */
    @PostMapping("/config")
    public ResponseEntity<DocumentConfigResponse> createConfig(@RequestBody DocumentConfigRequest request) {
        log.info("生成编辑配置 documentKey={}", request.getDocumentKey());
        return ResponseEntity.ok(documentFacade.createConfig(request));
    }

    /**
     * 接收 Document Server 回调并依据校验结果返回 200/403。
     */
    @PostMapping("/callback")
    public ResponseEntity<Void> handleCallback(@RequestBody CallbackRequest request) {
        boolean ok = documentFacade.handleCallback(request);
        log.info("接收回调 documentKey={} status={} success={}", request.getKey(), request.getStatus(), ok);
        return ok ? ResponseEntity.ok().build() : ResponseEntity.status(403).build();
    }

    /**
     * 查询指定文档的历史版本列表，用于页面展示或回滚。
     */
    @GetMapping("/{documentKey}/versions")
    public ResponseEntity<List<DocumentVersionResponse>> listVersions(@PathVariable String documentKey) {
        log.info("查询历史版本 documentKey={}", documentKey);
        return ResponseEntity.ok(documentFacade.listVersions(documentKey));
    }

    /**
     * 拉取当前在线编辑用户统计，用于运维监控或负载均衡。
     */
    @GetMapping("/active-users")
    public ResponseEntity<DocumentUsageSummaryResponse> activeUsers() {
        log.debug("拉取在线编辑统计");
        return ResponseEntity.ok(documentFacade.listActiveUsers());
    }

    /**
     * 生成 OnlyOffice Compare 配置，便于对比两个历史版本。
     */
    @PostMapping("/{documentKey}/compare")
    public ResponseEntity<CompareResponse> compare(@PathVariable String documentKey,
                                                   @RequestBody CompareRequest request) {
        log.info("生成历史比对配置 documentKey={} baseVersion={} targetVersion={} user={}",
                documentKey, request.getBaseVersionId(), request.getTargetVersionId(), request.getUserId());
        return ResponseEntity.ok(documentFacade.createCompareConfig(documentKey, request));
    }
}
