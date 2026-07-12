# Gym Slot Booking System

A modern, responsive, and secure full-stack web application for scheduling gym workouts, built with **Spring Boot 3.x**, **Spring Data MongoDB**, **Spring Security**, and **Thymeleaf**.

---

## 🚀 Key Features

* **Secure Authentication & Session Management:** Integrated Spring Security using BCrypt password encoding, session timeouts, and restricted endpoint authorization.
* **Realistic Slot Booking:** Users can select predefined time slots (Morning, Evening, Night) for any date up to 7 days in the future.
* **Smart Validation & Capacity Controls:** 
  * Prevents over-booking: dynamically counts bookings for a slot on a given date against its max capacity.
  * Prevents double-booking: users cannot reserve the same slot on the same day twice.
  * Date bounds validation: bookings for past dates or too far in the future are rejected.
* **Booking Cancellation:** Allows users to cancel scheduled slots to free up gym capacity.
* **Modern UI/UX Design System:** 
  * Beautiful card-based layouts and schedules utilizing CSS Grid/Flexbox.
  * Custom Google Font integration (Inter) and transition animations.
  * Native **Light/Dark Mode** switch that persists theme preferences directly to the user's profile in the database.

---

## 🛠️ Technology Stack

* **Backend:** Java 17, Spring Boot 3.2.0, Spring Data MongoDB, Spring Security
* **Frontend:** Thymeleaf (HTML template engine), CSS3 (Variables, Flexbox, Grid), JavaScript (Client-side date boundaries)
* **Database:** MongoDB (Compatible with cloud-based MongoDB Atlas or local instances)
* **Build Tool:** Maven

---

## 📦 Project Directory Structure

```text
src/main/java/com/gymslot/
├── GymSlotApplication.java      # Main Spring Boot Entry Point
├── config/
│   ├── CustomUserDetailsService.java
│   └── SecurityConfig.java       # Spring Security & BCrypt Configurations
├── controller/
│   ├── MainController.java       # Auth Pages Controller
│   └── SlotController.java       # Booking & Theme Action Controller
├── dto/
│   └── UserRegistrationDto.java  # Registration Request Validation DTO
├── model/
│   ├── User.java                 # MongoDB User Document
│   ├── Slot.java                 # MongoDB Time Slot Document
│   └── Booking.java              # MongoDB Booking Transaction Document
├── repository/
│   ├── UserRepository.java
│   ├── SlotRepository.java
│   └── BookingRepository.java    # MongoRepository Interfaces
└── service/
    ├── UserService.java
    ├── SlotService.java
    └── BookingService.java       # Core Business Logic & Validations
```

---

## ⚙️ How to Configure & Run Locally

### 1. Prerequisites
* **Java 17 Development Kit (JDK)** installed.
* **Maven** (or an IDE like IntelliJ IDEA/Eclipse with Maven integration).
* A **MongoDB** instance (either local or a cloud cluster on MongoDB Atlas).

### 2. Set Up Your Database Connection
This application secures database credentials by using an environment variable placeholder (`${MONGODB_URI}`). 

You can run the application with your cloud connection string in one of two ways:

#### A. Running in IntelliJ IDEA:
1. Go to **Run -> Edit Configurations...**
2. Select your application class (`GymSlotApplication`).
3. Add a new **Environment Variable** named `MONGODB_URI` and paste your connection string:
   ```text
   MONGODB_URI=mongodb+srv://<username>:<password>@cluster0.weqzpjy.mongodb.net/gymdb?appName=Cluster0
   ```
4. Click **Apply** -> **OK** and click Run.

#### B. Running from Command Line:
Set the variable in your terminal session before launching:
```bash
# On Windows CMD
set MONGODB_URI=mongodb+srv://<username>:<password>@cluster0.weqzpjy.mongodb.net/gymdb?appName=Cluster0
mvn spring-boot:run

# On Windows PowerShell
$env:MONGODB_URI="mongodb+srv://<username>:<password>@cluster0.weqzpjy.mongodb.net/gymdb?appName=Cluster0"
mvn spring-boot:run
```

### 3. Open in Browser
Once the console log shows that Tomcat has started, open your browser and navigate to:
```text
http://localhost:8080
```
On the first run, the system will automatically seed default time slots (`Morning`, `Evening`, `Night`) into your MongoDB collection.
