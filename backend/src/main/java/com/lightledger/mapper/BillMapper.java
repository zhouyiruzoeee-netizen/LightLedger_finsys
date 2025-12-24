package com.lightledger.mapper;

import com.lightledger.entity.Bill;
import com.mybatisflex.core.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface BillMapper extends BaseMapper<Bill> {
    
    /**
     * 查询账单列表（带供应商名称）
     * 使用 LEFT JOIN vendors 表获取供应商名称
     * 
     * @param keyword 关键词（账单号）
     * @param status 状态
     * @param offset 偏移量
     * @param limit 限制数量
     * @return 账单列表
     */
    List<Bill> selectListWithVendorName(
            @Param("keyword") String keyword,
            @Param("status") String status,
            @Param("offset") Integer offset,
            @Param("limit") Integer limit
    );
    
    /**
     * 统计账单数量（用于分页）
     * 
     * @param keyword 关键词（账单号）
     * @param status 状态
     * @return 总数
     */
    Long countByQuery(
            @Param("keyword") String keyword,
            @Param("status") String status
    );
    
    /**
     * 根据ID查询账单（带供应商名称）
     * 
     * @param id 账单ID
     * @return 账单
     */
    @Select("SELECT " +
            "  b.id, " +
            "  b.bill_no, " +
            "  b.vendor_id, " +
            "  b.due_date, " +
            "  b.total_amount, " +
            "  b.paid_amount, " +
            "  b.unpaid_amount, " +
            "  b.status, " +
            "  b.created_at, " +
            "  b.created_by, " +
            "  b.updated_at, " +
            "  b.updated_by, " +
            "  v.name AS vendor_name " +
            "FROM bills b " +
            "LEFT JOIN vendors v ON v.id = b.vendor_id " +
            "WHERE b.id = #{id}")
    Bill selectByIdWithVendorName(@Param("id") Long id);
}

