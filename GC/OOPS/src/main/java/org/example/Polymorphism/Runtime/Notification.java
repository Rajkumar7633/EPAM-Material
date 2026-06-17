package org.example.Polymorphism.Runtime;


//Runtime polymorphism (also called dynamic dispatch) occurs when a parent class reference holds
//a child class object. Java decides at runtime
public class Notification {

    public void send() {
        System.out.println("Sending generic Notification....");
    }
}

class EmailNotification extends Notification{

    @Override
    public void send(){
        System.out.println("Sending EMAIL with SMTP server...");
    }
}

class SMSNotification extends Notification{
    @Override
    public void send() {
        System.out.println("Sending SMS via Twillo API...");
    }
}
class NotificationService{
    static void main(String[]args) {

        Notification n1  = new EmailNotification();
        Notification n2 = new SMSNotification();

        Notification[] notifications = {n1, n2};

        for(Notification n : notifications){
            n.send();
        }
    }
}