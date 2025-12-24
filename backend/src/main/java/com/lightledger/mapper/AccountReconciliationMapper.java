package com.lightledger.mapper;

import com.lightledger.entity.AccountReconciliation;
import com.mybatisflex.core.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface AccountReconciliationMapper extends BaseMapper<AccountReconciliation> {
    
    /**
     * 获取指定科目的最后一次对账记录（用于获取期初余额）
     * 
     * @param accountId 科目ID
     * @return 最后一次对账记录
     */
    @Select("SELECT * FROM account_reconciliations " +
            "WHERE account_id = #{accountId} AND status = 'confirmed' " +
            "ORDER BY reconcile_date DESC LIMIT 1")
    AccountReconciliation selectLastReconciliationByAccountId(@Param("accountId") Long accountId);
}

