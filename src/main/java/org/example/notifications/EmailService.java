package org.example.notifications;

public class EmailService implements NotificationServices{
    @Override
    public void sendNotification(){
        System.out.println("Email sent Successfully.");
    }
}
