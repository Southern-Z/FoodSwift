package com.njust.foodswift.service;

import com.njust.foodswift.mapper.WalletFlowDao;
import com.njust.foodswift.entity.WalletFlow;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WalletFlowService {

    @Autowired
    private WalletFlowDao walletFlowDao;
    public List<WalletFlow> getById(int id, String type) {
        return walletFlowDao.getById(id, type);
    }
    public List<WalletFlow> selectAll() {
        return walletFlowDao.selectAll();
    }
    public void insertWalletFlow(WalletFlow walletFlow) {
        walletFlowDao.insertWalletFlow(walletFlow);
    }
}
