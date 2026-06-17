package org.example;

//🧩 L — Liskov Substitution Principle (LSP)
//📌 Definition
//
//Subclasses should be able to replace their parent class without breaking behavior
//
//👉 Simple:
//If B is a child of A, then
//👉 you should be able to use B wherever A is used without errors
//L= payment
//class L {
//    void pay(double amount) {
//        System.out.println("Processing payment: " + amount);
//    }
//}
//
//class CreditCardPayment extends L {
//    void pay(double amount) {
//        System.out.println("Paid using Credit Card: " + amount);
//    }
//}
//
//class UpiPayment extends L {
//    void pay(double amount) {
//        System.out.println("Paid using UPI: " + amount);
//    }
//}
//
//class FreePayment extends L {
//    void pay(double amount) {
//        throw new UnsupportedOperationException("No payment required");
//    }
//}
//
//🚨 Problem
//Payment payment = new FreePayment();
//payment.pay(100); // 💥 Runtime error
//
//👉 FreePayment breaks expected behavior
//👉 Parent says “pay should work”
//        👉 Child says “I won’t work” ❌
//
//        ➡️ Violation of LSP

interface  L{
    void  pay(double amount);
}

class CreditCardPayment implements  L{
    public void  pay(double amount){
        System.out.println("Paid using Credit Card: "+ amount);
    }
}

class UpiImplement implements  L{
    public  void pay(double amount){
        System.out.println("Paid using UPI: "+ amount);
    }
}

class NoPayment{
    public void skip(){
        System.out.println("No Payment required");
    }
}

//If a subclass cannot fully support parent behavior,
//➡️ it should NOT extend/implement it