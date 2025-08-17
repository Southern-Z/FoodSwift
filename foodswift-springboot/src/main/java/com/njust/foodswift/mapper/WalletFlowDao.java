package com.njust.foodswift.mapper;


import com.njust.foodswift.entity.WalletFlow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface WalletFlowDao {
    List<WalletFlow> getById(@Param("id") int id, @Param("userType") String type);
    void insertWalletFlow(WalletFlow walletFlow);
    List<WalletFlow> selectAll();
}
