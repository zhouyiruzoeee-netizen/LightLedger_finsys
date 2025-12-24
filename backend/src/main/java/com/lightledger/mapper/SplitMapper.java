package com.lightledger.mapper;

import com.lightledger.entity.Split;
import com.mybatisflex.core.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SplitMapper extends BaseMapper<Split> {
    
    /**
     * 根据科目ID查询分录（不包含 account_code 和 account_name 字段）
     * 
     * @param accountId 科目ID
     * @return 分录列表
     */
    @Select("SELECT " +
            "  id, " +
            "  transaction_id, " +
            "  account_id, " +
            "  description, " +
            "  amount, " +
            "  debit, " +
            "  credit, " +
            "  tax_rate, " +
            "  department, " +
            "  created_at, " +
            "  created_by " +
            "FROM splits " +
            "WHERE account_id = #{accountId}")
    List<Split> selectListByAccountId(@Param("accountId") Long accountId);
    
    /**
     * 根据交易ID查询分录（不包含 account_code 和 account_name 字段）
     * 
     * @param transactionId 交易ID
     * @return 分录列表
     */
    @Select("SELECT " +
            "  id, " +
            "  transaction_id, " +
            "  account_id, " +
            "  description, " +
            "  amount, " +
            "  debit, " +
            "  credit, " +
            "  tax_rate, " +
            "  department, " +
            "  created_at, " +
            "  created_by " +
            "FROM splits " +
            "WHERE transaction_id = #{transactionId}")
    List<Split> selectListByTransactionId(@Param("transactionId") Long transactionId);
}





