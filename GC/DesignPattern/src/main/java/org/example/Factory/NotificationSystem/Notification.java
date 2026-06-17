package org.example.Factory.NotificationSystem;

public interface Notification {

    void send();
}

// Email notification
class EmailNotification implements Notification{

    @Override
    public void send(){
        System.out.println("Sending Email");
    }
}

// SMS notification

class SmsNotification implements Notification{
    @Override
    public void send() {
        System.out.println("Sending SMS");
    }
}

// Factory

class NotificationFactory{
    public static Notification getNotification(String type){
        if(type.equalsIgnoreCase("EMAIL")){
            return new EmailNotification();
        }
        if(type.equalsIgnoreCase("SMS")){
            return new SmsNotification();
        }

        throw new IllegalArgumentException(
                "Invalid type"
        );
    }
}

class Main{
    static void main() {

        Notification notice = NotificationFactory.getNotification("EMAIL");
        notice.send();
    }
}
