package org.example.InstanceVariableVSClassVariable;

public class Bank {

    // Class Variable - Shared by All Bank Objects

    static String bankName = "National Bank";
    static int totalAccount = 0;

    // Instance VARIABLE - unique per objects

    String accountHolder;
    double balance;

    public Bank(String holder, double bal){
        this.accountHolder = holder;
        this.balance = bal;
        totalAccount++;            // every new account increments the shared counter
    }

}

class Main{
    static void main(String[]args) {
        Bank acc1 = new Bank("Alice", 5000);
        Bank acc2 = new Bank("Raj", 7000);

        System.out.println(Bank.totalAccount);
        System.out.println(acc1.balance);
        System.out.println(acc2.balance);
    }
}
