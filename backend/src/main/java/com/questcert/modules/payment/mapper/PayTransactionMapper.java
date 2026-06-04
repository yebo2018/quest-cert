package com.questcert.modules.payment.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.questcert.modules.payment.entity.PayTransaction;
import org.apache.ibatis.annotations.Mapper;
@Mapper
public interface PayTransactionMapper extends BaseMapper<PayTransaction> {}
