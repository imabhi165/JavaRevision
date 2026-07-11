# Low-Level Design (LLD) Case Study: Dependency Injection & Loose Coupling

*From the desk of a Senior Java Software Engineer*

When we design enterprise-grade systems, we aren't just writing code that "works." We are designing code that **survives**. In production, requirements change constantly. The database will change, notification vendors will go bankrupt, and new business rules will be introduced. 

If your classes are tightly bound to each other, a change in one class will trigger a domino effect of bugs and compilation errors across your entire codebase. 

This guide walks through the **Low-Level Design (LLD)** principles of **Loose Coupling**, **Interfaces**, and **Dependency Injection (DI)** using a story-driven approach.

---

## 1. The Core Problem: Tight Coupling & "Concrete" Dependencies

In software design, if Class A directly instantiates Class B using the `new` keyword, Class A has a **hard dependency** on Class B. This is called **Tight Coupling**.

### 💡 The Story of the Hardwired Appliances
Imagine you hire an electrician to install a new television in your living room. Instead of putting a plug on the TV cord and installing a wall socket, the electrician runs the copper wire from the TV **directly into the house's main circuit board behind the wall**. 

The TV works perfectly. But now, look at the architectural nightmare you have created:
1. **Zero Flexibility**: If you want to move the TV to another wall, you can't.
2. **Maintenance Nightmare**: If the TV breaks, you can't just unplug it and take it to the repair shop. You have to shut off power to the entire house, break the drywall, and cut the wires.
3. **No Upgradability**: If you buy a new OLED TV, you have to hire the electrician again to wire it directly into the wall.

In Java, writing this is the equivalent of hardwiring your TV to the wall:
```java
public class OrderService {
    // HARDWIRED! We are cemented to SmsServices.
    SmsServices notification = new SmsServices(); 
}
```

---

## 2. The Solution: Interfaces (The Universal Wall Socket)

To solve the hardwiring problem, the electrical industry introduced a contract: **The Wall Socket**. 

The wall socket is an **Interface**. It defines a specification (e.g., 230V, two round pins) but it does not supply the appliance itself. It is a contract that says: *"If you provide a plug that fits this shape, I will provide you with electricity."*

Now:
* The **House Power Grid** (High-Level System) doesn't care what you plug in.
* The **Appliance** (Low-Level Detail) doesn't care how the electricity was generated (solar, wind, coal).
* They are **decoupled** using the wall socket contract.

```
[House Grid] ---> [ Wall Socket (Interface) ] <--- [ TV / Fridge / Charger (Implementations) ]
```

In Java, we do the exact same thing by creating an `interface`:
[NotificationServices.java](file:///C:/Users/abhi7/IdeaProjects/CoreDemo/src/main/java/org/example/notifications/NotificationServices.java)
```java
public interface NotificationServices {
    void sendNotification(); // The "wall socket" pin specification
}
```

Any class that wants to send notifications must implement this contract. We have three such "appliances" in our system:
* [EmailService.java](file:///C:/Users/abhi7/IdeaProjects/CoreDemo/src/main/java/org/example/notifications/EmailService.java) (an Email appliance)
* [SmsServices.java](file:///C:/Users/abhi7/IdeaProjects/CoreDemo/src/main/java/org/example/notifications/SmsServices.java) (an SMS appliance)
* [PopupNotificationService.java](file:///C:/Users/abhi7/IdeaProjects/CoreDemo/src/main/java/org/example/notifications/PopupNotificationService.java) (a Popup appliance)

---

## 3. How We "Plug In" the Dependencies (Dependency Injection)

Once we have our interface, we design our client class ([OrderService.java](file:///C:/Users/abhi7/IdeaProjects/CoreDemo/src/main/java/org/example/OrderService.java)) to accept the interface rather than creating the implementations. This is **Dependency Injection**. 

There are two primary ways we "plug in" these dependencies in Java LLD:

### A. Constructor Injection (Mandatory Dependencies)
This is the pattern currently implemented in your codebase. We pass the dependency through the constructor. 

* **Analogy**: A car cannot function without an engine. Therefore, you must "inject" the engine at the moment the car is manufactured (constructed).

```java
public class OrderService {
    private final NotificationServices notification; // Reference to the interface

    // The dependency is injected here
    public OrderService(NotificationServices notification) {
        this.notification = notification;
    }
    
    public void placeOrder() {
        System.out.println("Order Placed...");
        notification.sendNotification(); // Call the interface method
    }
}
```
* **Pros**: The object is immutable, thread-safe, and guaranteed to be in a valid state since it cannot be initialized without its dependency.

---

### B. Setter Injection (Optional / Swap-at-Runtime Dependencies)
Sometimes, you want to change the appliance plugged into the socket *while the system is running*. For this, we use Setter Injection.

* **Analogy**: You have a lamp on your desk. At night you plug it in (set the dependency). During the day, you unplug the lamp and plug in your phone charger.

Here is how we would write it:
```java
public class OrderService {
    private NotificationServices notification; // Not final, can change

    // No-arg constructor
    public OrderService() {}

    // Dependency is injected via setter
    public void setNotification(NotificationServices notification) {
        this.notification = notification;
    }

    public void placeOrder() {
        System.out.println("Order Placed...");
        if (this.notification != null) {
            notification.sendNotification();
        }
    }
}
```
In [Main.java](file:///C:/Users/abhi7/IdeaProjects/CoreDemo/src/main/java/org/example/Main.java), we would use it like this:
```java
OrderService order = new OrderService();

// Step 1: Send SMS for order placement
order.setNotification(new SmsServices());
order.placeOrder();

// Step 2: Swap the notification channel dynamically to Popup
order.setNotification(new PopupNotificationService());
order.placeOrder(); // Sends Popup notification now!
```
* **Pros**: Highly flexible. You can swap implementations at runtime.
* **Cons**: Risk of `NullPointerException` if you call `placeOrder()` before injecting the dependency.

---

## 4. Architectural UML Design View

The complete decoupled design looks like this:

```mermaid
classDiagram
    direction TB
    class NotificationServices {
        <<interface>>
        +sendNotification()
    }
    class EmailService {
        +sendNotification()
    }
    class SmsServices {
        +sendNotification()
    }
    class PopupNotificationService {
        +sendNotification()
    }
    class OrderService {
        -NotificationServices notification
        +OrderService(NotificationServices)
        +setNotification(NotificationServices)
        +placeOrder()
    }
    class Main {
        +main(String[] args)
    }

    NotificationServices <|.. EmailService : implements (Appliance 1)
    NotificationServices <|.. SmsServices : implements (Appliance 2)
    NotificationServices <|.. PopupNotificationService : implements (Appliance 3)
    OrderService ---> NotificationServices : references contract (Socket)
    Main ..> OrderService : injects dependency
    Main ..> NotificationServices : instantiates concrete service
```

---

## 5. Senior Engineer's LLD Checklist for DI

When you are reviewing code or designing your own systems, look for these two SOLID design rules:

1. **Dependency Inversion Principle (DIP)**: 
   * *Rule*: High-level modules should not depend on low-level modules. Both should depend on abstractions (interfaces).
   * *Code Check*: Look at `OrderService`. Does it import `SmsServices` or `PopupNotificationService`? **No!** It only imports the interface `NotificationServices`. It knows absolutely nothing about the concrete classes.
2. **Open-Closed Principle (OCP)**:
   * *Rule*: Software entities should be open for extension, but closed for modification.
   * *Code Check*: If we want to add a `WhatsAppNotificationService`, do we have to change a single line of code in `OrderService`? **No!** We just create the new class implementing `NotificationServices` and inject it from `Main.java`. `OrderService` is closed for modification but open to WhatsApp extension.
