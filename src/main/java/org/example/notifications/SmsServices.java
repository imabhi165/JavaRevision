package org.example.notifications;

public class SmsServices implements NotificationServices{
    @Override
    public void sendNotification(){
        System.out.println("Sms Successfully Sent...");
    }
}
