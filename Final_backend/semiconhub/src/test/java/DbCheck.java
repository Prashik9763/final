import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class DbCheck {
    public static void main(String[] args) {
        try {
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/semiconductor_supply_chain", "root", "123456789@");
            Statement stmt = conn.createStatement();
            
            System.out.println("--- TRIGGERS ---");
            ResultSet rs = stmt.executeQuery("SHOW TRIGGERS LIKE 'users'");
            while (rs.next()) {
                System.out.println(rs.getString("Trigger") + " | " + rs.getString("Event") + " | " + rs.getString("Statement"));
            }
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
