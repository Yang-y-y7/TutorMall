package com.example.tutormall.module.system.export.mapper;

import com.example.tutormall.module.system.export.vo.OrderExportVO;
import com.example.tutormall.module.system.export.vo.RefundExportVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 导出专用查询：一次 JOIN 拿齐展示字段，避免逐行回查
 */
@Mapper
public interface AdminExportMapper {

    List<OrderExportVO> selectOrders(@Param("status") Integer status,
                                     @Param("keyword") String keyword,
                                     @Param("limit") int limit);

    List<RefundExportVO> selectRefunds(@Param("status") Integer status,
                                       @Param("limit") int limit);
}
