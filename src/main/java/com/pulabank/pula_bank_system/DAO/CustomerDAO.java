package com.pulabank.pula_bank_system.DAO;

import com.pulabank.pula_bank_system.domain.Customer;
import com.pulabank.pula_bank_system.interfaces.ModifiableRepository;

import java.util.List;

public class CustomerDAO<T,ID> implements ModifiableRepository<T,ID> {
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

    public List<Customer> search(String criteria){

    }
}
