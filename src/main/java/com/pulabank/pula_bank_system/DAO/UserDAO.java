package com.pulabank.pula_bank_system.DAO;

import com.pulabank.pula_bank_system.domain.GeneralUser;
import com.pulabank.pula_bank_system.interfaces.ModifiableRepository;

import java.util.List;

public class UserDAO<T, ID> implements ModifiableRepository<T,ID> {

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

    public GeneralUser findByUsername(String username){
        return null;
    }

    public void updateLoginState(GeneralUser user){

    }
}
