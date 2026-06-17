package org.example.Factory.PaymentGateway;

public interface Payment {

    void pay(double amount);
}

// UPI Payment
class UPIPayment implements Payment{

    @Override
    public  void pay(double amount){
        System.out.println("Paid via UPI: " + amount);
    }
}

// Card payment

class CardPayment implements Payment{

    @Override
    public void pay(double amount){
        System.out.println("Paid via Card: "+ amount);
    }
}

// Factory
class PaymentFactory{
    public static Payment getPayment(String type){
        if(type.equalsIgnoreCase("UPI")){
            return new UPIPayment();
        }
        if(type.equalsIgnoreCase("CARD")){
            return new CardPayment();
        }
        throw new IllegalArgumentException("Invalid payment");
    }
}

class Main{
    static void main(String[]args) {
        Payment payment = PaymentFactory.getPayment("UPI");
        payment.pay(100);
    }
}


