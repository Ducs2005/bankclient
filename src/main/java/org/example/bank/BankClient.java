package org.example.bank;

import java.rmi.Naming;

public class BankClient {
    public static BankInterface connect() {
        try {
            return (BankInterface)
                    Naming.lookup("rmi://10.50.138.100/BankService");
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
