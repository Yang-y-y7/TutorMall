package com.example.tutormall.common.storage;

import org.springframework.web.multipart.MultipartFile;

/**
 * 文件存储抽象
 * <p>当前只有本地磁盘实现；后续接入 MinIO 时新增一个实现类即可，业务代码不用改。</p>
 */
public interface FileStorageService {

    StoredFile store(MultipartFile file, String bizType);

    /**
     * 存储结果
     *
     * @param url          可直接访问的相对地址
     * @param originalName 原始文件名
     * @param size         字节数
     * @param contentType  内容类型
     */
    record StoredFile(String url, String originalName, long size, String contentType) {
    }
}
