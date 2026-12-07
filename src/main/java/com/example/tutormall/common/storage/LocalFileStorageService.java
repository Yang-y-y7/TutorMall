package com.example.tutormall.common.storage;

import com.example.tutormall.common.exception.BizException;
import com.example.tutormall.common.result.ResultCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * 本地磁盘存储实现
 */
@Slf4j
@Service
public class LocalFileStorageService implements FileStorageService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp", "pdf");
    private static final long MAX_SIZE_BYTES = 10 * 1024 * 1024L;
    private static final DateTimeFormatter DATE_DIR = DateTimeFormatter.ofPattern("yyyy/MM");

    @Value("${tutor.upload.path:./uploads}")
    private String uploadPath;

    @Value("${tutor.upload.url-prefix:/uploads}")
    private String urlPrefix;

    @Override
    public StoredFile store(MultipartFile file, String bizType) {
        if (file == null || file.isEmpty()) {
            throw new BizException(ResultCode.FILE_EMPTY);
        }
        if (file.getSize() > MAX_SIZE_BYTES) {
            throw new BizException(ResultCode.FILE_TOO_LARGE);
        }

        String originalName = StringUtils.cleanPath(
                Objects.requireNonNullElse(file.getOriginalFilename(), "unknown"));
        String extension = StringUtils.getFilenameExtension(originalName);
        if (!StringUtils.hasText(extension)
                || !ALLOWED_EXTENSIONS.contains(extension.toLowerCase(Locale.ROOT))) {
            throw new BizException(ResultCode.FILE_TYPE_NOT_ALLOWED,
                    "仅支持 jpg / png / webp / pdf 格式");
        }

        String datePath = LocalDate.now().format(DATE_DIR);
        String fileName = UUID.randomUUID().toString().replace("-", "")
                + "." + extension.toLowerCase(Locale.ROOT);

        Path directory = Paths.get(uploadPath, datePath).toAbsolutePath().normalize();
        try {
            Files.createDirectories(directory);
            file.transferTo(directory.resolve(fileName).toFile());
        } catch (IOException e) {
            log.error("文件保存失败，bizType={}，name={}", bizType, originalName, e);
            throw new BizException(ResultCode.FILE_UPLOAD_FAILED);
        }

        String url = urlPrefix + "/" + datePath + "/" + fileName;
        log.info("文件已保存：{}（{} 字节，业务={}）", url, file.getSize(), bizType);
        return new StoredFile(url, originalName, file.getSize(), file.getContentType());
    }
}
