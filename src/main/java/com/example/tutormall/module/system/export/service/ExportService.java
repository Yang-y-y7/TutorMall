package com.example.tutormall.module.system.export.service;

import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Excel 导出服务
 */
public interface ExportService {

    void exportOrders(HttpServletResponse response, Integer status, String keyword) throws IOException;

    void exportRefunds(HttpServletResponse response, Integer status) throws IOException;
}
