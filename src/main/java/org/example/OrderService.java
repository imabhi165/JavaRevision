package org.example;

import org.example.notifications.EmailService;
import org.example.notifications.NotificationServices;
import org.example.notifications.PopupNotificationService;
import org.example.notifications.SmsServices;

public class OrderService {
    //Below Implementation are not following open-close Principle.
//    NotificationServices notification = new SmsServices();
//    NotificationServices notification = new PopupNotificationService();
     NotificationServices notification;

    public OrderService(NotificationServices notification){
        this.notification = notification;
    }
    public void placeOrder() {
        System.out.println("Order Placed...");
        notification.sendNotification();
    }
}
