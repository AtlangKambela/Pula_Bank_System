package com.pulabank.pula_bank_system.interfaces;

import com.pulabank.pula_bank_system.domain.Account;

public interface ModifiableRepository<T, ID> extends Repository<T, ID> {
    public void update(T entity);
    public void delete(ID id);
}
