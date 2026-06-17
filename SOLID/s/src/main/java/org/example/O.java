package org.example;

//O — Open/Closed Principle (OCP)

//
//Software entities should be open for extension but closed for modification
//
//        👉 Means:
//
//        You can add new behavior
//        But you should NOT modify existing code


interface InvoiceStrategy{
    double calculate(double amount);
}
public class O {

    private  double amount;
    private  InvoiceStrategy strategy;

    public O(double amount, InvoiceStrategy strategy){
        this.amount = amount;
        this.strategy = strategy;
    }

    public double calculateTotal(){
        return strategy.calculate(amount);
    }

}

class GSTInvoice implements InvoiceStrategy {
    public double calculate(double amount) {
        return amount + (amount * 0.18);
    }
}

class DiscountInvoice implements InvoiceStrategy {
    public double calculate(double amount) {
        return amount - (amount * 0.10);
    }
}
class FestivalInvoice implements InvoiceStrategy {
    public double calculate(double amount) {
        return amount - (amount * 0.20);
    }
}
//class Invoice {
//
//    private double amount;
//    private String type; // "GST", "DISCOUNT"
//
//    public Invoice(double amount, String type) {
//        this.amount = amount;
//        this.type = type;
//    }
//
//    public double calculateTotal() {
//        if (type.equals("GST")) {
//            return amount + (amount * 0.18);
//        } else if (type.equals("DISCOUNT")) {
//            return amount - (amount * 0.10);
//        }
//        return amount;
//    }
//}