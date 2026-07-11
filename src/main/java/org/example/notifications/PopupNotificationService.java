package org.example.notifications;

public class PopupNotificationService implements NotificationServices{
   @Override
    public void sendNotification(){
        System.out.println("Pop Notification Sent...");
    }
}
