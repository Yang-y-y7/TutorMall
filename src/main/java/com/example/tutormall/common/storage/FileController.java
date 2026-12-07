package com.example.tutormall.common.storage;

import com.example.tutormall.common.result.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 通用文件上传
 */
@Tag(name = "03. 文件上传")
@RestController
@RequestMapping("/api/file")
@RequiredArgsConstructor
public class FileController {

    private final FileStorageService fileStorageService;

    @Operation(summary = "上传文件", description = "支持 jpg / png / webp / pdf，单文件不超过 10MB")
    @PostMapping("/upload")
    public R<FileVO> upload(@RequestParam("file") MultipartFile file,
                            @Parameter(description = "业务类型，如 cert、avatar")
                            @RequestParam(required = false, defaultValue = "common") String bizType) {
        FileStorageService.StoredFile stored = fileStorageService.store(file, bizType);
        return R.ok("上传成功", new FileVO(stored.url(), stored.originalName(), stored.size()));
    }

    /**
     * 上传结果
     */
    public record FileVO(String url, String name, long size) {
    }
}
