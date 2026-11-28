package com.pulabank.pula_bank_system.DAO;

import com.pulabank.pula_bank_system.domain.Account;
import com.pulabank.pula_bank_system.interfaces.ModifiableRepository;

import java.util.List;

public class AccountDAO<T, ID> implements ModifiableRepository<T, ID> {
    @Override
    public void update(T entity) {

    }

    @Override
    public void delete(ID id) {

    }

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

    public List<Account> findByCustomer(String customerId){
        return null;
    }

    public Account findByAccountNumber(String Num){
        return null;
    }

    public List<Account> getAllAccounts(){
        return null;
    }
}
