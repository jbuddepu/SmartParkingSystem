========================================================
  Smart Parking Slot Booking System - Setup Guide
========================================================

PROJECT STRUCTURE
-----------------
SmartParkingSystem/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/parking/
│       │       ├── DBConnection.java
│       │       ├── LoginServlet.java
│       │       ├── RegisterServlet.java
│       │       ├── SetRoleServlet.java
│       │       ├── BookingServlet.java
│       │       └── CancelBookingServlet.java
│       └── webapp/
│           ├── index.jsp
│           ├── login.jsp
│           ├── register.jsp
│           ├── role.jsp
│           ├── dashboard.jsp
│           ├── viewBooking.jsp
│           └── WEB-INF/
│               └── web.xml
└── parking_db.sql


STEP 1: DATABASE SETUP
-----------------------
1. Open MySQL Workbench or MySQL command line
2. Run the file: parking_db.sql
   This will create the database "parking_db" and the required tables.

Command:
  mysql -u root -p < parking_db.sql


STEP 2: CONFIGURE DB PASSWORD
-------------------------------
Open: src/main/java/com/parking/DBConnection.java

Change these lines to match your MySQL setup:
  private static final String USER = "root";
  private static final String PASSWORD = "root";   <-- change this


STEP 3: ADD MySQL JDBC DRIVER
------------------------------
Download: mysql-connector-j-8.x.x.jar
Place it in:  WebContent/WEB-INF/lib/
  OR in your project's lib folder depending on IDE.

Download from: https://dev.mysql.com/downloads/connector/j/


STEP 4: DEPLOY ON APACHE TOMCAT
---------------------------------
Option A - Using Eclipse:
  1. Import project as Dynamic Web Project
  2. Add MySQL JDBC jar to WEB-INF/lib/
  3. Right-click project → Run As → Run on Server
  4. Select Apache Tomcat (version 9 or 10)

Option B - Manual WAR deployment:
  1. Build WAR file
  2. Copy to Tomcat's webapps/ folder
  3. Start Tomcat


STEP 5: ACCESS THE APPLICATION
--------------------------------
Open browser and go to:
  http://localhost:8080/SmartParkingSystem/


PARKING RULES SUMMARY
-----------------------
Location              | Role     | Vehicle | Max Slots
----------------------|----------|---------|----------
ICT Back Side         | Teacher  | Cars    | 5
Gitam Bhavan          | Student  | Bikes   | 20
Mother Teresa Park    | Student  | Bikes   | 20

Total physical slots per location: 25


PAGE FLOW
----------
login.jsp
  → LoginServlet → role.jsp
  → SetRoleServlet → dashboard.jsp
  → BookingServlet → dashboard.jsp
  → viewBooking.jsp
  → CancelBookingServlet → viewBooking.jsp

register.jsp → RegisterServlet → login.jsp


NOTES
------
- No advanced Java concepts used
- No Bootstrap or external CSS frameworks
- Basic HTML and inline CSS only
- Simple JDBC queries used throughout
- Session used to track logged-in user and role
========================================================
