package com.example.tutormall.module.system.export.service.impl;

import com.alibaba.excel.EasyExcel;
import com.example.tutormall.common.enums.OrderStatusEnum;
import com.example.tutormall.common.enums.RefundStatusEnum;
import com.example.tutormall.module.system.export.mapper.AdminExportMapper;
import com.example.tutormall.module.system.export.service.ExportService;
import com.example.tutormall.module.system.export.vo.OrderExportVO;
import com.example.tutormall.module.system.export.vo.RefundExportVO;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

/**
 * Excel 导出实现
 * <p>用 EasyExcel 边查边写，内存里只保留单次查询的列表；
 * 同时设置上限，避免一次导出把数据库和内存都拖垮。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExportServiceImpl implements ExportService {

    /** 单次导出上限 */
    private static final int MAX_ROWS = 10000;

    private final AdminExportMapper adminExportMapper;

    @Override
    public void exportOrders(HttpServletResponse response, Integer status, String keyword) throws IOException {
        List<OrderExportVO> rows = adminExportMapper.selectOrders(status, keyword, MAX_ROWS);
        rows.forEach(row -> row.setStatusDesc(OrderStatusEnum.descOf(row.getStatus())));

        String fileName = "订单列表_" + LocalDate.now();
        prepare(response, fileName);
        EasyExcel.write(response.getOutputStream(), OrderExportVO.class)
                .sheet("订单列表")
                .doWrite(rows);
        log.info("导出订单 {} 条", rows.size());
    }

    @Override
    public void exportRefunds(HttpServletResponse response, Integer status) throws IOException {
        List<RefundExportVO> rows = adminExportMapper.selectRefunds(status, MAX_ROWS);
        rows.forEach(row -> {
            row.setStatusDesc(RefundStatusEnum.descOf(row.getStatus()));
            row.setRefundTypeDesc(refundTypeDesc(row.getRefundType()));
        });

        String fileName = "退款单_" + LocalDate.now();
        prepare(response, fileName);
        EasyExcel.write(response.getOutputStream(), RefundExportVO.class)
                .sheet("退款单")
                .doWrite(rows);
        log.info("导出退款单 {} 条", rows.size());
    }

    private void prepare(HttpServletResponse response, String fileName) {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("UTF-8");
        String encoded;
        try {
            encoded = URLEncoder.encode(fileName, StandardCharsets.UTF_8.name()).replace("+", "%20");
        } catch (UnsupportedEncodingException e) {
            encoded = "export";
        }
        response.setHeader("Content-Disposition", "attachment;filename*=UTF-8''" + encoded + ".xlsx");
        response.setHeader("Access-Control-Expose-Headers", "Content-Disposition");
    }

    private String refundTypeDesc(Integer type) {
        if (type == null) {
            return "";
        }
        return switch (type) {
            case 1 -> "家长取消";
            case 2 -> "老师拒单";
            case 3 -> "老师取消";
            case 4 -> "课后争议";
            case 5 -> "管理员强制";
            default -> "";
        };
    }
}
