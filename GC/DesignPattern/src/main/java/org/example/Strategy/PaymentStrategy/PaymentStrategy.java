package org.example.Strategy.PaymentStrategy;

public interface PaymentStrategy {

    void pay(int amount);
}


// UPI strategy

class UpiPayment implements PaymentStrategy{

    @Override
    public void pay(int amount){
        System.out.println("Paid "+ amount + " using UPI");
    }
}
// Card strategy

class CardPayment implements  PaymentStrategy{
    @Override
    public void pay(int amount) {
        System.out.println("Paid "+ amount + " using Card");
    }
}

// Paypal Strategy

class PaypalPayment implements  PaymentStrategy{
    @Override
    public void pay(int amount) {
        System.out.println("Paid "+ amount + " using Paypal");
    }
}

// Context class

class PaymentService{

    private PaymentStrategy paymentStrategy;

    public PaymentService(PaymentStrategy paymentStrategy){
        this.paymentStrategy = paymentStrategy;
    }
    public  void makePayment(int amount) {
        paymentStrategy.pay(amount);
    }
}

// Main classs

class Main{
    static void main(String[]args) {
        PaymentService service1 = new PaymentService(new UpiPayment());
        service1.makePayment(500);

        PaymentService service2 = new PaymentService(new CardPayment());
        service2.makePayment(1000);

        PaymentService service3 = new PaymentService(new PaypalPayment());
        service3.makePayment(2000);
    }
}