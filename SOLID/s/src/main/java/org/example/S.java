package org.example;

//A class should have only one reason to change
//👉 Means: one class = one responsibility

public class S {

    private double amount;
    public S(double amount){
        this.amount= amount;
    }

    public double calculateTotal(){
        return amount + (amount * 0.18);
    }

}

// Only printing

class InvoicePrinter{
    public  void print(S invoice){
        System.out.println("Invoice: "+ invoice.calculateTotal());
    }
}

// InvoiceRepository (Only DB)
class InvoiceRepository{
    public  void save(S invoice){
        System.out.println("Saving invoice to DB....");
    }
}

// So Each class has only one job only



// Bad Example

//class Invoice {
//
//    private double amount;
//
//    public Invoice(double amount) {
//        this.amount = amount;
//    }
//
//    public double calculateTotal() {
//        return amount + (amount * 0.18);
//    }
//
//    public void printInvoice() {
//        System.out.println("Invoice: " + calculateTotal());
//    }
//
//    public void saveToDatabase() {
//        System.out.println("Saving to DB...");
//    }
//}