//javac -cp "lib/*" FlightBookingSystem.java
//java -cp ".;lib/*"  FlightBookingSystem
import java.sql.*;
import java.util.*;
public class FlightBookingSystem{
    private static final String DB_URL  = "jdbc:oracle:thin:@localhost:1521:xe";
    private static final String DB_USER = "user_name";
    private static final String DB_PASS = "password";
    private Connection conn;
    static Scanner sc = new Scanner(System.in);
    public FlightBookingSystem() {
        connectDB();
    }
    private void connectDB() {
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
            System.out.println("Database connected successfully!");
        } catch (Exception e) {
            System.out.println("connection failed\n"+e);
        }
    }
    private void createTables() {
        if(conn == null) return;
        String[] createStatements = {
            // 1. FLIGHTS TABLE
            "CREATE TABLE FLIGHTS (" +
            "  flight_id  VARCHAR2(20) primary key NOT NULL," +
            "  airline        VARCHAR2(100) NOT NULL," +
            "  origin         VARCHAR2(100) NOT NULL," +
            "  destination    VARCHAR2(100) NOT NULL," +
            "  departure_date DATE NOT NULL," +
            "  price          NUMBER(6) NOT NULL," +
            "  status         VARCHAR2(20) DEFAULT 'SCHEDULED'" +
            ")",

            // insert for FLIGHTS
            "INSERT INTO FLIGHTS (flight_id, airline, origin, destination,departure_date,price)"+
            "VALUES ('AI-101', 'Air India', 'Delhi', 'Mumbai', SYSDATE ,4500.00)",
            "INSERT INTO FLIGHTS (flight_id, airline, origin, destination,departure_date,price)"+
            "VALUES ('6E-202', 'SpiceJet', 'Hyderabad', 'Kolkata',SYSDATE, 5100.00)",
            "INSERT INTO FLIGHTS (flight_id, airline, origin, destination,departure_date,price)"+
            "VALUES ('SG-303', 'IndiGo', 'Bangalore', 'Chennai', SYSDATE, 2200.00)",
            "INSERT INTO FLIGHTS (flight_id, airline, origin, destination,departure_date,price)"+
            "VALUES ('hG-303', 'IndiGo', 'Bangalore', 'Chennai', SYSDATE, 2200.00)",
            "commit",

            // 2. PASSENGERS TABLE
            "CREATE TABLE PASSENGERS (" +
            "  passenger_id   NUMBER PRIMARY KEY," +
            "  full_name      VARCHAR2(100) NOT NULL," +
            "  phone          varchar2(15) NOT NULL," +
            "  gender         VARCHAR2(10)" +
            ")",

            // Sequence for PASSENGERS
            "CREATE SEQUENCE passengers_seq START WITH 1 INCREMENT BY 1 NOCACHE",
            "commit",

             // 3. BOOKINGS TABLE
            "CREATE TABLE BOOKINGS (" +
            "  booking_id     NUMBER PRIMARY KEY," +
            "  ticket_number  VARCHAR2(20) UNIQUE NOT NULL," +
            "  passenger_id   NUMBER NOT NULL," +
            "  flight_id  VARCHAR2(20) NOT NULL," +
            "  booking_date   DATE ," +
            "  booking_status VARCHAR2(20) DEFAULT 'CONFIRMED'," +
            "  FOREIGN KEY (passenger_id) REFERENCES PASSENGERS(passenger_id)," +
            "  FOREIGN KEY (flight_id) REFERENCES FLIGHTS(flight_id)" +
            ")",

            // Sequence for BOOKINGS
            "CREATE SEQUENCE bookings_seq START WITH 1000 INCREMENT BY 1 nocache",
            "CREATE SEQUENCE ticket_seq START WITH 10000 INCREMENT BY 1 nocache",
            "commit",

            // 4. CANCELLATIONS TABLE
            "CREATE TABLE CANCELLATIONS (" +
            "  cancellation_id     NUMBER PRIMARY KEY," +
            "  ticket_number          VARCHAR2(20) UNIQUE NOT NULL," +
            "  cancellation_date   DATE DEFAULT SYSDATE," +
            "  refund_status       VARCHAR2(20) DEFAULT 'PENDING'," +
            "  FOREIGN KEY (ticket_number) REFERENCES BOOKINGS(ticket_number)" +
            ")",

            // Sequence for CANCELLATIONS
            "CREATE SEQUENCE cancellations_seq START WITH 10000 INCREMENT BY 1 NOCACHE",
            "commit",
        };

        Statement stmt = null;
        try {
            stmt = conn.createStatement();
            
            for (String sql : createStatements) {
                try {
                    stmt.execute(sql);
                    System.out.println("Executed: ");
                } catch (Exception e) {
                    System.out.print(e);
                }
            } 
            System.out.println("All tables and sequences ready!"); 
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { if (stmt != null) stmt.close(); } catch (Exception e) {}
        }
    }
    private void book()
    {
        System.out.print("Enter origin:");
        String origin=sc.nextLine().trim();
        System.out.print("Enter destination:");
        String destination=sc.nextLine().trim();
        try {
            String query ="SELECT flight_id, airline, origin,destination,departure_date ,price ,status " +
                            "FROM flights where UPPER(origin) = UPPER(?) and UPPER(destination) = UPPER(?)";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, origin);
            stmt.setString(2, destination);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                    String flight_id = rs.getString("flight_id");
                    String airline =rs.getString("airline");
                    String departure_date=rs.getString("departure_date");
                    int price=rs.getInt("price"); 
                    String status=rs.getString("status");
                    System.out.println(flight_id+" "+airline+" "+origin+" "+destination+" "+departure_date+" "+" "+price+" "+status)  ;
                }
            } catch (Exception e) {
            System.out.println(e);
        }
        System.out.println("Do you want to book? y / n");
        char ch=sc.next().charAt(0);
        sc.nextLine();
        if(ch=='y')
        {
            System.out.println("Booking flight:");
            System.out.print("Enter name:");
            String name = sc.nextLine().trim();

            System.out.print("Enter phone no:");
            String phone = sc.nextLine().trim();

            System.out.println("Enter gender:");
            String gender = sc.nextLine().trim();

            System.out.println("Enter flight id:");
            String flight_id = sc.nextLine().trim();

        try {
            // Generate passenger id
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(
            "SELECT passengers_seq.NEXTVAL FROM dual"
            );

            int passenger_id = 0;

            if(rs.next()) {
            passenger_id = rs.getInt(1);
            }

            // Insert into PASSENGERS
            PreparedStatement pst1 = conn.prepareStatement(
            "INSERT INTO PASSENGERS " +
            "(passenger_id, full_name, phone, gender) " +
            "VALUES (?, ?, ?, ?)"
            );

            pst1.setInt(1, passenger_id);
            pst1.setString(2, name);
            pst1.setString(3, phone);
            pst1.setString(4, gender);

            pst1.executeUpdate();

            // Insert into BOOKINGS
            PreparedStatement pst2 = conn.prepareStatement(
            "INSERT INTO BOOKINGS " +
            "(BOOKING_ID, TICKET_NUMBER, passenger_id, FLIGHT_ID, BOOKING_DATE) " +
            "VALUES (bookings_seq.NEXTVAL, ticket_seq.NEXTVAL, ?, ?, SYSDATE)"
            );

            pst2.setInt(1, passenger_id);
            pst2.setString(2, flight_id);

            pst2.executeUpdate();

            conn.commit();

            System.out.println("Booking successful!");

        } catch(Exception e) {
                System.out.println(e);
            }
        }
    }
    public void searchBookings(){
        System.out.print("1.ALL passengers 2.by ticket_no 3.by full_name :");
        int ch=sc.nextInt();
        sc.nextLine();
        switch (ch) {
            case 1:
                try {
                    Statement stmt = conn.createStatement();
                    ResultSet rs = stmt.executeQuery(
                        "SELECT passenger_id, full_name, phone, gender " +
                        "FROM PASSENGERS ORDER BY passenger_id ");
                    while (rs.next()) {
                        int passenger_id = rs.getInt(1);
                            String fullname =rs.getString(2);
                            String phno=rs.getString(3);
                            String gender=rs.getString(4); 
                            System.out.println(passenger_id+" "+fullname+" "+phno+" "+gender)  ;
                        }
                    } catch (Exception e) {
                    System.out.println(e);
                    }
                    break;
            case 2:
                System.out.print("Enter ticket no:");
                String ticket_number = sc.nextLine().trim();
                //String flight_id;
                String flightid="";
                try {
                    PreparedStatement pst = conn.prepareStatement(
                        "SELECT p.passenger_id, p.full_name, p.phone, p.gender, " +
                        "b.flight_id, b.ticket_number " +
                        "FROM BOOKINGS b " +
                        "JOIN PASSENGERS p " +
                        "ON b.passenger_id = p.passenger_id " +
                        "WHERE b.ticket_number = ?"
                    );
                    pst.setString(1, ticket_number);
                    ResultSet rs = pst.executeQuery();
                    boolean found = false;
                    while(rs.next()) {
                        found = true;
                        int passenger_id = rs.getInt("passenger_id");
                        String fullname = rs.getString("full_name");
                        String phone = rs.getString("phone");
                        String gender = rs.getString("gender");
                        String flight_id = rs.getString("flight_id");
                        System.out.println(
                            "Passenger ID : " + passenger_id +
                            "\nName         : " + fullname +
                            "\nPhone        : " + phone +
                            "\nGender       : " + gender +
                            "\nFlight ID    : " + flight_id 
                        );  
                        flightid=flight_id; 
                    }
                    String query ="SELECT airline, origin,destination,departure_date ,status " +
                                    "FROM flights where flight_id= ? ";
                    PreparedStatement st = conn.prepareStatement(query);
                    st.setString(1,flightid);
                    ResultSet rs1 = st.executeQuery();
                    while (rs1.next()) {
                            String airline =rs1.getString("airline");
                            String origin=rs1.getString("origin");
                            String destination=rs1.getString("destination");
                            String departure_date=rs1.getString("departure_date");
                            String status=rs1.getString("status");
                            System.out.println(
                                    "Airline        : " + airline +
                                    "\norigin         : " + origin +
                                    "\ndestination    : " + destination +
                                    "\ndeparture_date : " + departure_date +
                                    "\nstatus         : " + status
                            );
                        }
                    if(!found) {
                        System.out.println("No booking found");
                    }
                    rs.close();
                    pst.close();
                } catch(Exception e) {
                    System.out.println(e);
                }
                break;
            case 3:
                System.out.print("Enter passenger full_name: ");
                String name = sc.nextLine().trim();
                try {
                    String flight_id="";
                    PreparedStatement pst = conn.prepareStatement(
                        "SELECT p.passenger_id, p.full_name, p.phone, p.gender, " +
                        "b.flight_id, b.ticket_number " +
                        "FROM PASSENGERS p " +
                        "JOIN BOOKINGS b " +
                        "ON p.passenger_id = b.passenger_id " +
                        "WHERE UPPER(p.full_name) = UPPER(?)"
                    );
                    pst.setString(1, name);
                    ResultSet rs = pst.executeQuery();
                    boolean found = false;
                    while(rs.next()) {
                        found = true;
                        int passenger_id = rs.getInt("passenger_id");
                        String fullname = rs.getString("full_name");
                        String phone = rs.getString("phone");
                        String gender = rs.getString("gender");
                        flight_id = rs.getString("flight_id");
                        String ticket_number1 = rs.getString("ticket_number");
                        System.out.println(
                            "Passenger ID : " + passenger_id +
                            "\nName         : " + fullname +
                            "\nPhone        : " + phone +
                            "\nGender       : " + gender +
                            "\nFlight ID    : " + flight_id +
                            "\nTicket No    : " + ticket_number1
                        );
                         String query ="SELECT airline, origin,destination,departure_date ,status " +
                                    "FROM flights where flight_id= ? ";
                    PreparedStatement st = conn.prepareStatement(query);
                    st.setString(1,flight_id);
                    ResultSet rs1 = st.executeQuery();
                    while (rs1.next()) {
                            String airline =rs1.getString("airline");
                            String origin=rs1.getString("origin");
                            String destination=rs1.getString("destination");
                            String departure_date=rs1.getString("departure_date");
                            String status=rs1.getString("status");
                            System.out.println(
                                    "Airline        : " + airline +
                                    "\norigin         : " + origin +
                                    "\ndestination    : " + destination +
                                    "\ndeparture_date : " + departure_date +
                                    "\nstatus         : " + status
                            );
                        }
                    }
                    if(!found) {
                        System.out.println("No passenger found");
                    }
                    rs.close();
                    pst.close();
                } catch(Exception e) {
                    System.out.println(e);
                }
                break;
            default:
                break;
        }
        
    }
    public void cancel()
    {
        System.out.print("Enter the ticket_no:");
        String ticket_no=sc.nextLine().trim();
        try {
            PreparedStatement pst = conn.prepareStatement(
            "INSERT INTO CANCELLATIONS(cancellation_id, ticket_number , cancellation_date )" +
            "VALUES (cancellations_seq.NEXTVAL , ? , SYSDATE )" 
        );
        pst.setString(1, ticket_no);
            PreparedStatement pst1 = conn.prepareStatement(
                "update bookings "+
                "SET BOOKING_STATUS = 'Cancelled' " +
                "where TICKET_NUMBER = ? "
            );
        pst1.setString(1, ticket_no);
        pst.executeUpdate();
        pst1.executeUpdate();
        } catch (Exception e) {
            System.out.print(e);
        }
    }
    public static void main(String args[])
    {
        //Scanner sc= new Scanner(System.in);
        FlightBookingSystem fb= new FlightBookingSystem();
        char chh;
        do{
        System.out.println("choose the choice:");
        System.out.println("1.create tables 2.book 3.search booking 4.cancel");
        int ch=sc.nextInt();
        sc.nextLine();
        switch (ch) {
            case 1: fb.createTables();
                    break;
            case 2:
                fb.book();
                break;
            case 3: fb.searchBookings();
                    break;
            case 4: fb.cancel();
                    break;
            default:
                System.out.println("Invalid choice");
                break;
        }
        System.out.println("do you want to continue :y or n");
        chh=sc.next().toLowerCase().charAt(0);
        sc.nextLine();
    }while(chh =='y');
    sc.close();
}
}