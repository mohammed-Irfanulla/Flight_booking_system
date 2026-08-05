# ✈️ Flight Booking System

A console-based **Flight Booking System** built in Java that connects to an **Oracle Database (XE)** using JDBC. It allows users to create tables, search flights, book tickets, view bookings, and cancel reservations — all through an interactive menu.

---

## 📋 Features

- 🗄️ **Auto Table Setup** — Creates all required DB tables and sequences with one menu option
- 🔍 **Flight Search** — Search available flights by origin and destination
- 🎫 **Book a Ticket** — Register a passenger and book a flight in one flow
- 📂 **Search Bookings** — Look up bookings by all passengers, ticket number, or passenger name
- ❌ **Cancel Booking** — Cancel a ticket and log it in the cancellations table

---

## 🛠️ Tech Stack

| Component     | Details                        |
|---------------|--------------------------------|
| Language      | Java (JDK 8+)                  |
| Database      | Oracle Database XE             |
| DB Driver     | Oracle JDBC (`ojdbc8.jar`)     |
| Interface     | Console / Terminal             |

---

## 🗃️ Database Schema

```
FLIGHTS          — Stores flight details (ID, airline, origin, destination, price, status)
PASSENGERS       — Stores passenger info (ID via sequence, name, phone, gender)
BOOKINGS         — Links passengers to flights with a unique ticket number
CANCELLATIONS    — Tracks cancelled tickets and refund status
```

**Sequences used:** `passengers_seq`, `bookings_seq`, `ticket_seq`, `cancellations_seq`

---

## ⚙️ Prerequisites

- Java JDK 8 or above installed
- Oracle Database XE installed and running
- Oracle JDBC driver (`ojdbc8.jar`) — download from [Oracle's website](https://www.oracle.com/database/technologies/appdev/jdbc-downloads.html)
- A `lib/` folder in the project root containing `ojdbc8.jar`

---

## 🚀 Setup & Run

### 1. Clone the repository
```bash
git clone https://github.com/mohammed-Irfanulla/flight-booking-system.git
cd flight-booking-system
```

### 2. Add the JDBC driver
Place `ojdbc8.jar` inside a `lib/` folder:
```
flight-booking-system/
├── FlightBookingSystem2.java
├── lib/
│   └── ojdbc8.jar
└── README.md
```

### 3. Configure your database credentials
Open `FlightBookingSystem2.java` and update these lines with your Oracle DB details:
```java
private static final String DB_URL  = "jdbc:oracle:thin:@localhost:1521:xe";
private static final String DB_USER = "your_username";
private static final String DB_PASS = "your_password";
```

### 4. Compile
```bash
javac -cp "lib/*" FlightBookingSystem2.java
```

### 5. Run
```bash
# On Windows
java -cp ".;lib/*" FlightBookingSystem2

# On Linux / macOS
java -cp ".:lib/*" FlightBookingSystem2
```

---

## 📖 How to Use

```
choose the choice:
1. Create Tables
2. Book a Flight
3. Search Booking
4. Cancel Booking
```

**First run:** Always select **option 1** to create the database tables and insert sample flight data.

After that, you can book flights, search by ticket number or passenger name, and cancel bookings.

---

## 📁 Project Structure

```
flight-booking-system/
├── FlightBookingSystem2.java   # Main source file
├── lib/
│   └── ojdbc8.jar              # Oracle JDBC driver (not committed to Git)
├── .gitignore                  # Excludes sensitive and compiled files
└── README.md                   # Project documentation
```

---

## ⚠️ Important Security Note

**Never commit database credentials to GitHub.**
Before pushing, replace hardcoded credentials with environment variables or a config file, and add that config file to `.gitignore`.

---

## 🔮 Possible Future Improvements

- [ ] Add seat availability tracking
- [ ] Implement a refund processing system
- [ ] Add admin and user login roles
- [ ] Build a GUI using JavaFX or Swing
- [ ] Export booking reports to PDF

---

## 👤 Author

**Your Name**
- GitHub: [@mohammed-Irfanulla](https://github.com/mohammed-Irfanulla)

---

## 📄 License

This project is open source and available under the [MIT License](LICENSE).
