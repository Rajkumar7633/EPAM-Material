package org.example.Decorator.NotificationSystem;

interface Notification {
    void send();
}
// Concrete Components
class EmailNotification implements Notification{

    @Override
    public void send(){
        System.out.println("Email Sent");
    }
}

// Decorator
abstract class NotificationDecorator implements Notification{

    protected Notification notification;
    public NotificationDecorator(Notification notification){
        this.notification = notification;
    }
}

// SMS Decorator
class SMSDecorator extends NotificationDecorator{
    public SMSDecorator(Notification notification){
        super(notification);
    }

    @Override
    public void send() {
        notification.send();
        System.out.println("SMS Sent");
    }
}

// Whatapps Decorator

class WhatsAppDecorator extends NotificationDecorator{
    public WhatsAppDecorator(Notification notification){
        super(notification);
    }

    @Override
    public void send() {
        notification.send();
        System.out.println("Whatapps Sent");
    }
}


// Main

class Main{
    static void main(String[]args) {
        Notification notification = new WhatsAppDecorator(new SMSDecorator(new EmailNotification()));
        notification.send();
    }
}