package com.pulabank.pula_bank_system.domain;

import com.pulabank.pula_bank_system.enums.Branch;
import com.pulabank.pula_bank_system.enums.Role;

public class Staff extends GeneralUser {
    private String employeeId;
    private String staffName;
    private String staffSurname;
    private Branch branch;

    public Staff(String username, String passwordHash, Role role, boolean locked, String employeeId, String staffName, String staffSurname, Branch branch) {
        super(username, passwordHash, role, locked);
        this.employeeId = employeeId;
        this.staffName = staffName;
        this.staffSurname = staffSurname;
        this.branch = branch;
    }


    //TODO UPDATE FIX TO OTHER CLASS
    public Staff(String username, String passwordHash, Role role, boolean locked, String staffName, String staffSurname, Branch branch) {
        this(username, passwordHash, role, locked, null, staffName, staffSurname, branch);
    }

    @Override
    public String getDisplayName() { return staffName + " " + staffSurname; }

    public String getEmployeeId() {
        return employeeId;
    }
    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }
    public String getStaffName() {
        return staffName;
    }
    public void setStaffName(String staffName) {
        this.staffName = staffName;
    }
    public String getStaffSurname() {
        return staffSurname;
    }
    public void setStaffSurname(String staffSurname) {
        this.staffSurname = staffSurname;
    }
    public Branch getBranch() {
        return branch;
    }

    public void setBranch(Branch branch) {
        this.branch = branch;
    }
}
