package com.lightledger.mapper;

import com.lightledger.entity.Invoice;
import com.mybatisflex.core.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface InvoiceMapper extends BaseMapper<Invoice> {
    
    /**
     * 查询发票列表（带客户名称）
     * 使用 LEFT JOIN customers 表获取客户名称
     * 
     * @param keyword 关键词（发票号）
     * @param status 状态
     * @param offset 偏移量
     * @param limit 限制数量
     * @return 发票列表
     */
    List<Invoice> selectListWithCustomerName(
            @Param("keyword") String keyword,
            @Param("status") String status,
            @Param("offset") Integer offset,
            @Param("limit") Integer limit
    );
    
    /**
     * 统计发票数量（用于分页）
     * 
     * @param keyword 关键词（发票号）
     * @param status 状态
     * @return 总数
     */
    Long countByQuery(
            @Param("keyword") String keyword,
            @Param("status") String status
    );
    
    /**
     * 根据ID查询发票（带客户名称）
     * 
     * @param id 发票ID
     * @return 发票
     */
    @Select("SELECT " +
            "  i.id, " +
            "  i.invoice_no, " +
            "  i.customer_id, " +
            "  i.invoice_date, " +
            "  i.due_date, " +
            "  i.total_amount, " +
            "  i.paid_amount, " +
            "  i.unpaid_amount, " +
            "  i.status, " +
            "  i.created_at, " +
            "  i.created_by, " +
            "  i.updated_at, " +
            "  i.updated_by, " +
            "  c.name AS customer_name " +
            "FROM invoices i " +
            "LEFT JOIN customers c ON c.id = i.customer_id " +
            "WHERE i.id = #{id}")
    Invoice selectByIdWithCustomerName(@Param("id") Long id);
    
    /**
     * 根据客户ID查询发票列表（不带客户名称，用于内部计算）
     * 
     * @param customerId 客户ID
     * @return 发票列表
     */
    @Select("SELECT " +
            "  i.id, " +
            "  i.invoice_no, " +
            "  i.customer_id, " +
            "  i.invoice_date, " +
            "  i.due_date, " +
            "  i.total_amount, " +
            "  i.paid_amount, " +
            "  i.unpaid_amount, " +
            "  i.status, " +
            "  i.created_at, " +
            "  i.created_by, " +
            "  i.updated_at, " +
            "  i.updated_by " +
            "FROM invoices i " +
            "WHERE i.customer_id = #{customerId}")
    List<Invoice> selectListByCustomerId(@Param("customerId") Long customerId);
    
    /**
     * 查询所有发票（不带客户名称，用于内部计算）
     * 
     * @return 发票列表
     */
    @Select("SELECT " +
            "  i.id, " +
            "  i.invoice_no, " +
            "  i.customer_id, " +
            "  i.invoice_date, " +
            "  i.due_date, " +
            "  i.total_amount, " +
            "  i.paid_amount, " +
            "  i.unpaid_amount, " +
            "  i.status, " +
            "  i.created_at, " +
            "  i.created_by, " +
            "  i.updated_at, " +
            "  i.updated_by " +
            "FROM invoices i")
    List<Invoice> selectAllWithoutCustomerName();
}




