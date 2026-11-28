package com.pulabank.pula_bank_system.DAO;

import com.pulabank.pula_bank_system.domain.Transaction;
import com.pulabank.pula_bank_system.interfaces.Repository;

import java.util.List;

public class TransactionDAO<T, ID> implements Repository<T, ID> {

    @Override
    public void save(T entity) {

    }

    @Override
    public T findById(ID id) {
        return null;
    }

    @Override
    public List<T> findAll() {
        return List.of();
    }

    public List<Transaction> findByAccount(String accountNumber){
        return null;
    }
}
