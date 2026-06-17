package model;

public class Transaction {

    private double amount;
    private boolean failed;

    public Transaction(double amount, boolean failed){
        this.amount = amount;
        this.failed = failed;
    }

    public double getAmount() {
        return amount;
    }

    public boolean isFailed() {
        return failed;
    }
}
