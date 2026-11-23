# Emergency SOS and Contact Alert System

## 1. Project Overview

The Emergency SOS and Contact Alert System is a Java-based desktop application designed to help users manage emergency contacts and generate SOS alerts.

Users can register, log in, save emergency contacts, generate emergency alerts, and view their previous alert history.

The application uses Java Swing for its graphical user interface and MySQL for storing information.

## 2. Technologies Used

- Java
- Java Swing
- MySQL
- JDBC
- VS Code
- MySQL Connector/J

## 3. Main Features

### User Registration
- Create a new account.
- Enter name, email and password.
- Passwords are stored as SHA-256 hashes.

### User Login
- Login using registered email and password.
- Validate user credentials using MySQL.

### Dashboard
- Display a welcome message.
- Access emergency features.
- View emergency helpline numbers.

### Manage Emergency Contacts
- Add emergency contacts.
- View saved contacts.
- Delete contacts.

### SOS Alert
- Generate an SOS alert.
- Enter an emergency location manually.
- Save the alert in the database.

### Alert History
- View previously generated alerts.
- Display alert message, location, status and date/time.

## 4. Database Structure

Database Name: `emergency_sos`

Tables:

1. `users`
2. `emergency_contacts`
3. `sos_alerts`

## 5. Project Folder Structure

```text
EmergencySOS/
│
├── src/
│   ├── Main.java
│   ├── DBConnection.java
│   ├── User.java
│   ├── LoginFrame.java
│   ├── RegisterFrame.java
│   ├── Dashboard.java
│   ├── Contact.java
│   ├── ContactManager.java
│   ├── SOSAlert.java
│   ├── SOSManager.java
│   └── AlertHistory.java
│
├── lib/
│   └── mysql-connector-j.jar
│
├── database/
│   └── emergency_sos.sql
│
├── assets/
│
└── README.md
```

## 6. How to Run the Project

1. Install Java JDK.
2. Install MySQL and MySQL Workbench.
3. Create the database using `emergency_sos.sql`.
4. Add the MySQL Connector/J JAR file inside the `lib` folder.
5. Open the project folder in VS Code.
6. Update the MySQL password in `DBConnection.java`.
7. Open the terminal in the project folder.

Compile:

```powershell
javac -cp ".;lib/*" src/*.java
```

Run:

```powershell
java -cp ".;lib/*;src" Main
```

## 7. Important Note

This project currently generates and stores SOS alerts in the local MySQL database. It does not send actual SMS messages, automatically detect GPS location, or contact emergency services.

## 8. Conclusion

The Emergency SOS and Contact Alert System demonstrates the practical use of Java programming, object-oriented concepts, exception handling, collections, multithreading, JDBC and database management.