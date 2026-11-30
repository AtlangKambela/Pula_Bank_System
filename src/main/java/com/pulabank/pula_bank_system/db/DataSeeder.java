package com.pulabank.pula_bank_system.db;

import com.pulabank.pula_bank_system.dao.AccountDAO;
import com.pulabank.pula_bank_system.dao.CustomerDAO;
import com.pulabank.pula_bank_system.dao.TransactionDAO;
import com.pulabank.pula_bank_system.dao.UserDAO;
import com.pulabank.pula_bank_system.domain.Account;
import com.pulabank.pula_bank_system.domain.AccountFactory;
import com.pulabank.pula_bank_system.domain.Customer;
import com.pulabank.pula_bank_system.domain.Individual;
import com.pulabank.pula_bank_system.domain.Organisation;
import com.pulabank.pula_bank_system.domain.PasswordHasher;
import com.pulabank.pula_bank_system.domain.Staff;
import com.pulabank.pula_bank_system.domain.Transaction;
import com.pulabank.pula_bank_system.enums.AccountType;
import com.pulabank.pula_bank_system.enums.Branch;
import com.pulabank.pula_bank_system.enums.Role;

import java.time.LocalDate;


// Inserts demo data the first time the app runs (empty database), so there is something to log in with

public final class DataSeeder {
    private DataSeeder() { }

    public static void seedIfEmpty(UserDAO userDAO, CustomerDAO customerDAO, AccountDAO accountDAO, TransactionDAO transactionDAO) {
        if (userDAO.findByUsername("admin") != null) {
            return;
        }
        DatabaseConnection.getInstance().inTransaction(() -> {
            userDAO.save(new Staff("admin", PasswordHasher.hash("Admin@123"), Role.ADMINISTRATOR, false, "Romeo", "Kambela", Branch.GABORONE));
            userDAO.save(new Staff("teller", PasswordHasher.hash("Teller@123"), Role.TELLER, false, "Boitumelo", "Seretse", Branch.MAUN));

            Individual thato = individual(customerDAO, "thato", "Thato@123", "Thato", "Molefe", "123456781", 1998, "Pula Holdings", "Plot 12, Gaborone");
            Individual neo = individual(customerDAO, "neo", "Neo@1234", "Neo", "Kgosi", "123456782", 1995, "Mascom", "Plot 8, Francistown");
            Individual kabo = individual(customerDAO, "kabo", "Kabo@123", "Kabo", "Dube", "123456783", 2001, "", "");
            Individual lesedi = individual(customerDAO, "lesedi", "Lesedi@123", "Lesedi", "Sebina", "123456784", 1990, "Botswana Power", "Plot 3, Palapye");
            Organisation trading = new Organisation("pulatrading", PasswordHasher.hash("Pula@1234"), Role.CUSTOMER, false,
                    "Plot 77, Gaborone", "3951234", "Pula Trading (Pty) Ltd", "BW000123456", LocalDate.of(2015, 3, 12));
            customerDAO.save(trading);

            open(accountDAO, transactionDAO, thato, AccountType.CHEQUE, 4200, Branch.GABORONE, 350, 120);
            open(accountDAO, transactionDAO, thato, AccountType.SAVINGS, 1500, Branch.GABORONE, 200, 0);
            open(accountDAO, transactionDAO, neo, AccountType.INVESTMENT, 5000, Branch.FRANCISTOWN, 1000, 500);
            open(accountDAO, transactionDAO, neo, AccountType.SAVINGS, 800, Branch.FRANCISTOWN, 0, 0);
            open(accountDAO, transactionDAO, kabo, AccountType.SAVINGS, 300, Branch.MAUN, 150, 0);
            open(accountDAO, transactionDAO, lesedi, AccountType.CHEQUE, 2600, Branch.PALAPYE, 900, 300);
            open(accountDAO, transactionDAO, lesedi, AccountType.INVESTMENT, 1200, Branch.PALAPYE, 0, 200);
            open(accountDAO, transactionDAO, trading, AccountType.INVESTMENT, 25000, Branch.GABORONE, 5000, 2500);
            open(accountDAO, transactionDAO, trading, AccountType.SAVINGS, 10000, Branch.GABORONE, 0, 0);
            return null;
        });
    }

    private static Individual individual(CustomerDAO dao, String username, String password, String name, String surname,
                                         String omang, int birthYear, String employer, String employerAddress) {
        Individual i = new Individual(username, PasswordHasher.hash(password), Role.CUSTOMER, false, "Plot " + (birthYear % 90) + ", Botswana",
                "7" + omang.substring(3), name, surname, omang, LocalDate.of(birthYear, 6, 15), employer, employerAddress);
        dao.save(i);
        return i;
    }

    // Opens an account, applies one extra deposit and one withdrawal, then saves everything.
    private static void open(AccountDAO accountDAO, TransactionDAO transactionDAO, Customer owner, AccountType type,
                             double opening, Branch branch, double extraDeposit, double withdrawal) {
        Account account = AccountFactory.create(type, owner, opening, branch);
        account.recordOpeningDeposit();
        if (extraDeposit > 0) {
            account.deposit(extraDeposit, "Salary");
        }
        if (withdrawal > 0 && account instanceof com.pulabank.pula_bank_system.interfaces.Withdrawable w) {
            w.withdraw(withdrawal, "ATM withdrawal");
        }
        accountDAO.save(account);
        for (Transaction t : account.getTransactions()) {
            transactionDAO.save(t);
        }
    }
}
