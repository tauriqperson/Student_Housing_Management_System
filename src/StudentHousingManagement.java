import java.sql.*;
import java.util.Scanner;

/*This Java application manages a student accommodation database system.
   It allows administrators to view student information, building details, and available rooms,
   as well as create new rental contracts between students and rooms.
*/

public class StudentHousingManagement {

    //removed the actual username and password for security reasons
    //Database connection details
    private static final String DB_URL = "jdbc:mysql://localhost:3306/student_accommodation";
    private static final String DB_USER = "username to database";
    private static final String DB_PASSWORD = "password";


    public static void main(String[] args) {

        //establish connection to the database
        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)){
            System.out.println("Connected to the student accommodation system database successfully");

            //Initialize scanner for user input
            Scanner scanner = new Scanner(System.in);
            boolean running = true;

            //Main program loop
            while (running){
                displayMenu();
                int choice = scanner.nextInt();
                scanner.nextLine();

                //Process user selection
                switch (choice){
                    case 1:
                        viewAllStudents(connection);
                        break;
                    case 2:
                        viewAllBuidlings(connection);
                        break;
                    case 3:
                        viewAvailableRooms(connection, scanner);
                        break;
                    case 4:
                        addNewContract(connection, scanner);
                        break;
                    case 5:
                        running = false;
                        System.out.println("Exiting the system. Goodbye!");
                        break;
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            }
        }catch (SQLException e){
            System.err.println("Database connection error: " + e.getMessage());
        }
    }

    //Display user main menu options
    private static void displayMenu(){
        System.out.println("\nStudent Housing MAnagement System");
        System.out.println("1 - View all students");
        System.out.println("2 - View all buildings");
        System.out.println("3 - View available rooms");
        System.out.println("4 - Add new contract");
        System.out.println("5 - Exit");
        System.out.print("Enter your numbered selection: ");
    }

    //Retrieves and displays all students with their accommodation details
    private static void viewAllStudents(Connection connection) throws SQLException {
       String query = "SELECT s.student_id, s.name, s.email, s.phone, s.course, " +
                      "r.room_number, b.name as building_name " +
                      "FROM students s " +
                      "LEFT JOIN contracts c ON s.student_id = c.student_id " +
                      "LEFT JOIN rooms r ON c.room_id = r.room_id " +
                      "LEFT JOIN buildings b ON r.building_id = b.building_id " +
                      "ORDER BY s.name";

       try (Statement stmt = connection.createStatement();
       ResultSet rs = stmt.executeQuery(query)){

            //Display formatted student information
           System.out.println("\nList of All Students");
           System.out.println("=====================================================================================================================================================");
           System.out.printf("%-8s %-22s %-30s %-18s %-26s %-8s %-28s%n",
                   "ID", "Name", "Email", "Phone", "Course", "Room", "Building");
           System.out.println("=====================================================================================================================================================");


           boolean hasData = false;
           while (rs.next()){
               hasData = true;

               //Print each student's details with formatting
               System.out.printf("%-8d %-22s %-30s %-18s %-26s %-8s %-28s%n",
                       rs.getInt("student_id"),
                       rs.getString("name"),
                       rs.getString("email"),
                       rs.getString("phone") != null ? rs.getString("phone") : "N/A",
                       rs.getString("course") != null ? rs.getString("course") : "N/A",
                       rs.getString("room_number") != null ? rs.getString("room_number") : "N/A",
                       rs.getString("building_name") != null ? rs.getString("building_name") : "N/A");
           }

           if (!hasData){
               System.out.println("No students found in the database");
           }
       }
    }

    //Retrieves and displays all buildings
    private static void viewAllBuidlings(Connection connection) throws SQLException {

        String query = "SELECT building_id, name, address, manager FROM buildings ORDER by name";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)){

            //Displays building information
            System.out.println("\nList of All Buildings");
            System.out.println("============================================================================================================");
            System.out.printf("%-10s %-30s %-40s %-20s%n",
                    "ID", "Building Name", "Address", "Manager");
            System.out.println("============================================================================================================");

            boolean hasData = false;

            while (rs.next()){
                hasData = true;

                //Print each building's information
                System.out.printf("%-10d %-30s %-40s %-20s%n",
                        rs.getInt("building_id"),
                        rs.getString("name"),
                        rs.getString("address"),
                        rs.getString("manager"));
            }

            if(!hasData){
                System.out.println("No buildings found in the database.");
            }

            //Shows additional statistics about buildings
            showBuildingStatistics(connection);
        }
    }

    //Display statistics about rooms in each building
    private static void showBuildingStatistics(Connection connection) throws SQLException{

        String query = "SELECT b.building_id, b.name, " +
                        "Count(r.room_id) as total_rooms, " +
                        "SUM(CASE WHEN r.availability = TRUE THEN 1 ELSE 0 END) as available_rooms, " +
                        "AVG(r.rent) as avg_rent " +
                        "FROM buildings b " +
                        "LEFT JOIN rooms r ON b.building_id = r.building_id " +
                        "GROUP BY b.building_id, b.name " +
                        "ORDER BY b.name";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)){

            //Display building statistics
            System.out.println("\nBuilding Statistics");
            System.out.println("================================================================================");
            System.out.printf("%-28s %-14s %-12s %-12s%n",
                    "Building Name", "Total Rooms", "Available", "Avg Rent");
            System.out.println("================================================================================");


            boolean hasData = false;
            while (rs.next()){
                hasData = true;

                //Print statistics for each building
                System.out.printf("%-33s %-14d %-7d R%-11.2f%n",
                        rs.getString("name"),
                        rs.getInt("total_rooms"),
                        rs.getInt("available_rooms"),
                        rs.getDouble("avg_rent"));
            }

            if(!hasData) {
                System.out.println("No building statistics available");
            }
        }
    }


    //Display availble rooms with optional filtering by building
    private static void viewAvailableRooms(Connection connection, Scanner scanner) throws SQLException {

        //Get building filter from the user
        System.out.print("\nEnter building name to filer: \n\n-Cape Town Heights \n-Johannesburg Suites" +
                "\n-Durban Bay Residences \n-Pretoria Student Village " +
                "\n-Stellenbosch Academy Housing \n\nOr leave blank for all buildings: ");

        String buildingFilter = scanner.nextLine().trim();

        //Build query to find available rooms
        String query = "SELECT r.room_id, r.room_number, b.name as building_name, r.capacity, r.availability, r.rent " +
                        "FROM rooms r " +
                        "JOIN buildings b ON r.building_id = b.building_id " +
                        "WHERE r.availability = TRUE AND r.room_id NOT IN " +
                        "(SELECT room_id FROM contracts WHERE end_date > CURDATE())";

        //Add building filter if provided
        if (!buildingFilter.isEmpty()){
            query += " AND b.name LIKE ?";
        }

        query += " ORDER BY b.name, r.room_number";

        try (PreparedStatement pstmt = connection.prepareStatement(query)){
            if (!buildingFilter.isEmpty()) {
                pstmt.setString(1, "%" + buildingFilter + "%");
            }

            try (ResultSet rs = pstmt.executeQuery()) {

                //Display available rooms
                System.out.println("\nAvailable Rooms: ");
                System.out.println("==============================================================================================================================");
                System.out.printf("%-8s %-6s %-16s %-8s %-9s %-15s%n",
                        "Room ID", "Number", "Building", "Capacity", "Available", "Monthly Rent");
                System.out.println("==============================================================================================================================");

                boolean hasData = false;
                while (rs.next()) {
                    hasData = true;


                    //Shorten building names for a cleaner display
                    String buildingName = rs.getString("building_name");
                    if ("Stellenbosch Academy Housing".equals(buildingName)) {
                        buildingName = "Stellenbosch";
                    } else if ("Pretoria Student Village".equals(buildingName)) {
                        buildingName = "Pretoria";
                    } else if ("Durban Bay Residences".equals(buildingName)) {
                        buildingName = "Durban";
                    }else if ("Cape Town Heights".equals(buildingName)){
                        buildingName = "Cape Town";
                    } else if ("Johannesburg Suites".equals(buildingName)){
                        buildingName = "Johannesburg";
                    }

                    //Print room details
                    System.out.printf("%-8d %-6s %-19s %-8d %-9s R%-14.2f%n",
                            rs.getInt("room_id"),
                            rs.getString("room_number"),
                            buildingName,
                            rs.getInt("capacity"),
                            rs.getBoolean("availability") ? "YES" : "NO",
                            rs.getDouble("rent"));
                }
                if (!hasData){
                    System.out.println("No available rooms found");
                }
            }
        }
    }


    //Add new contract between a student and a room
    private static void addNewContract(Connection connection, Scanner scanner) throws SQLException {

        //Get student ID
        System.out.print("Enter student ID: ");
        int studentId = scanner.nextInt();
        scanner.nextLine();

        if (!studentExists(connection, studentId)){
            System.out.println("Error: Student with ID " + studentId + " does not exist.");
            return;
        }

        //Get room ID
        System.out.print("Enter room ID: ");
        int roomId = scanner.nextInt();
        scanner.nextLine();

        if (!roomAvailable(connection, roomId)) {
            System.out.println("Error: Room with ID " + roomId + " is not available or does not exist");
            return;
        }

        //Get contract start and end dates
        System.out.print("Enter start date (YYYY-MM-DD): ");
        String startDate = scanner.nextLine();
        System.out.print("Enter end date (YYYY-MM-DD): ");
        String endDate = scanner.nextLine();

        //Get room rent
        double monthlyRent = getRoomRent(connection, roomId);


        //Insert new contract into database
        String insertQuery = "INSERT INTO contracts (student_id, room_id, start_date, end_date, monthly_rent) " +
                            "VALUES (?, ?, ?, ?, ?)";


        try (PreparedStatement pstmt = connection.prepareStatement(insertQuery)){
            pstmt.setInt(1, studentId);
            pstmt.setInt(2, roomId);
            pstmt.setString(3, startDate);
            pstmt.setString(4, endDate);
            pstmt.setDouble(5, monthlyRent);

            int rowsAffected = pstmt.executeUpdate();
            if(rowsAffected > 0){
                //Update room availability status
                updateRoomAvailability(connection, roomId, false);
                System.out.println("Contract added successfully!");
            }else {
                System.out.println("Failed to add contract :(");
            }
        }
    }

    //Check if a students exists in the database
    private static boolean studentExists (Connection connection, int studentId) throws SQLException {
        String query = "SELECT 1 FROM students WHERE student_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(query)){
            pstmt.setInt(1, studentId);
            try (ResultSet rs = pstmt.executeQuery()){
                return rs.next();
            }
        }
    }

    //Check if a room is available
    private static boolean roomAvailable (Connection connection, int roomId) throws SQLException{

        String query = "SELECT 1 FROM rooms WHERE room_id = ? AND availability = TRUE AND room_id NOT IN " +
                        "(SELECT room_id FROM contracts WHERE end_date > CURDATE())";


        try (PreparedStatement pstmt = connection.prepareStatement(query)){
            pstmt.setInt(1, roomId);
            try(ResultSet rs = pstmt.executeQuery()){
                return rs.next();
            }
        }
    }

    //get the rent amount for a room
    private static double getRoomRent(Connection connection, int roomId) throws SQLException {
        String query = "SELECT rent FROM rooms WHERE room_id = ?";

        try(PreparedStatement pstmt = connection.prepareStatement(query)){
            pstmt.setInt(1, roomId);
            try(ResultSet rs = pstmt.executeQuery()){
                if(rs.next()){
                    return rs.getDouble("rent");
                }
            }
        }
        throw new SQLException("Room not found");
    }

    //Update the availability status of a room
    private static void updateRoomAvailability(Connection connection, int roomId, boolean available) throws SQLException{

        String query = "UPDATE rooms SET availability = ? WHERE room_id = ?";

        try(PreparedStatement pstmt = connection.prepareStatement(query)){
            pstmt.setBoolean(1, available);
            pstmt.setInt(2, roomId);
            pstmt.executeUpdate();
        }
    }
    //available room IDs = 3, 4, 7, 9, 10, 11, 13, 14, 15, 17, 18, 19
    //available students IDs = 4, 6, 9, 12, 15
}
