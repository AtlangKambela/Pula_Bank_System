package com.pulabank.pula_bank_system.interfaces;

import java.util.List;

public interface Repository <T, ID> {
    public void save(T entity);
    public T findById(ID id);
    public List<T> findAll();
}
