**Student Housing Management System**



**Overview**



This Java application manages a student accommodation database system. It allows administrators to view student information, building details, and available rooms, as well as create new rental contracts between students and rooms.



The relational database schema is built on MySQL and includes five core tables:



* Buildings: Stores property information and manager contact details.
* Students: Holds student details, including course, budget, and waitlist status.
* Rooms: Tracks room numbers, capacity, availability status, and rental price.
* Contracts: Manages the rental agreements, linking students to rooms for specific lease periods.
* Payments: Records all payment transactions, their due dates, and current status.



**Setup Instructions**



1\.  Prerequisites: Ensure both MySQL and the Java JDK are installed on your system.

2\.  Database Setup: Run the provided SQL schema script to create the `student\_accommodation` database and all tables.

3\.  Configuration: Open the `StudentHousingManagement.java` source file. Locate the constants for `DB\_URL`, `DB\_USER`, and `DB\_PASSWORD` and update them with your specific database credentials.

4\.  Compilation: Compile the application from the command line using: `javac StudentHousingManagement.java`

5\.  Execution: Run the compiled application with: `java StudentHousingManagement`



**Application Features**



The system launches a console-based menu with the following options:



1\.  View all students: Displays a comprehensive list of all students. The output shows their personal details and, if applicable, their assigned room and building.

2\.  View all buildings: Lists all property buildings. Additionally, it shows valuable statistics for each, including the total number of rooms, count of available rooms, and the average rent.

3\.  View available rooms: Shows all currently vacant rooms. The user can filter this list by typing a building name or see all available rooms by leaving the filter blank.

4\.  Add new contract: Guides the administrator through the process of creating a new rental agreement between a student and an available room, ensuring data integrity.

5\. Exit: Gracefully terminates the application.



**Tested Queries**



Beyond the core application, three specific complex SQL queries were successfully written and tested:



1\.  Contracts expiring soon: Identifies all contracts scheduled to expire within the next 30 days for proactive renewal management.

2\.  Average rent per building: Calculates the mean rental price for each building, providing crucial data for financial analysis and pricing strategy.

3\.  Waitlist students: Shows all students with an active waitlist status who have not yet been assigned a room, sorted by their designated priority level.



**Challenges and Solutions**

The development process presented several key learning opportunities. Initially, I struggled with the practicalities of database creation and using the DBeaver GUI tool effectively. This was overcome through dedicated online research and following step-by-step YouTube tutorials. A notable technical hurdle was discovering that changes to the database schema required disconnecting and reconnecting the DBeaver client session to refresh the navigator pane and see the updates. Implementing strict foreign key constraints and CHECK rules was essential from the start to enforce data integrity and prevent invalid entries. Ultimately, the application demonstrates robust Create, Read, Update, and Delete (CRUD) operations alongside more advanced SQL querying.

