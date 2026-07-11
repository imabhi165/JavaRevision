package org.example;

import org.example.notifications.NotificationServices;
import org.example.notifications.PopupNotificationService;

public class Main {
    public static void main(String[] args) {
        NotificationServices notification = new PopupNotificationService();
        OrderService order = new OrderService(notification);
        order.placeOrder();
    }
}