package com.pulabank.pula_bank_system.Controllers;

import com.pulabank.pula_bank_system.DAO.AuditLogDAO;
import com.pulabank.pula_bank_system.DAO.UserDAO;
import com.pulabank.pula_bank_system.domain.AuditLogEntry;
import com.pulabank.pula_bank_system.domain.Customer;
import com.pulabank.pula_bank_system.domain.Staff;

import java.util.List;

public class AdminDashboardController extends DashboardController{
    private UserDAO userDAO;
    private AuditLogDAO auditLogDAO;

    public void unlockUser(String userId){

    }

    public boolean deleteCustomer(Customer customer){

    }

    public List<AuditLogEntry> getAuditLog(){

    }

    public void createStaffUser(Staff staff){

    }

    public void payInterest(){

    }
}
