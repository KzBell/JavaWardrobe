package bell;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class FileManager {

    public static void initializeDataBase() {
        String sqlClothes = "CREATE TABLE IF NOT EXISTS clothes ("
                + "id INTEGER, "
                + "type TEXT NOT NULL,"
                + "color TEXT"
                + ");";
        
        String sqlOutfits = "CREATE TABLE IF NOT EXISTS outfits ("
                + "name TEXT NOT NULL, "
                + "shirtID INTEGER,"
                + "pantID INTEGER"
                + ");";
        
        try (Connection conn = Connect.connect();
            Statement stmt = conn.createStatement()){
            
            stmt.execute(sqlClothes);
            stmt.execute(sqlOutfits);
        } catch (SQLException e) {
            System.out.println("Error creating table");
        }

    }

    //Save individual item into wardrobe.db
    public void saveClothingItem(ClothingItem item) {

        String sql = "INSERT INTO clothes(id, type, color) VALUES(?,?,?)";

        try(Connection conn = Connect.connect();
            PreparedStatement pstmt = conn.prepareStatement(sql)){

            pstmt.setInt(1, item.getId());
            pstmt.setString(2, item.getType());
            pstmt.setString(3, item.getColor());
            pstmt.executeUpdate();

        } catch(SQLException e) {
            System.out.println("Error making prepared statement");
        }
    }

    //Save individual outfit into wardrobe.db
    public void saveOutfit(String name, int shirtID, int pantID) {

        String sql = "INSERT INTO outfits(name, shirtID, pantID) VALUES(?,?,?)";

        try(Connection conn = Connect.connect();
            PreparedStatement pstmt = conn.prepareStatement(sql)){

            pstmt.setString(1, name);
            pstmt.setInt(2, shirtID);
            pstmt.setInt(3, pantID);
            pstmt.executeUpdate();

        } catch(SQLException e) {
            System.out.println("Error making prepared statement");
        }
    }

    //Loads all items from the wardrobe.db
    //@return arraylist of the clothing items
    public ArrayList<ClothingItem> loadItems() {
        ArrayList<ClothingItem> items = new ArrayList<>();
        
        String sql = "SELECT * FROM clothes";

        try(Connection conn = Connect.connect();
            Statement stmt = conn.createStatement()){
            ResultSet rs = stmt.executeQuery(sql);

            while(rs.next()){
                items.add(new ClothingItem(rs.getString("type"), rs.getString("color"), rs.getInt("id")));
            }

            rs.close();
        } catch(SQLException e){
            System.out.println("Error loading from database");
        }

        return items;
    }

    //Loads all items from wardrobe.db
    public ClothingItem loadItemID(int id) {
        ClothingItem item = null;
        
        String sql = "SELECT * FROM clothes WHERE id = ?";

        try(Connection conn = Connect.connect();
            PreparedStatement pstmt = conn.prepareStatement(sql)){
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            while(rs.next()){
                item = new ClothingItem(rs.getString("type"), rs.getString("color"), rs.getInt("id"));
            }

            rs.close();
        } catch(SQLException e){
            System.out.println("Error loading from database");
        }

        return item;
    }

    public ArrayList<Outfit> loadOutfits() {
        ArrayList<Outfit> outfits = new ArrayList<>();
        
        String sql = "SELECT * FROM outfits";

        try(Connection conn = Connect.connect();
            Statement stmt = conn.createStatement()){
            ResultSet rs = stmt.executeQuery(sql);

            while(rs.next()){
                outfits.add(new Outfit(rs.getString("name"), rs.getInt("shirtID"), rs.getInt("pantID")));
            }

            rs.close();
        } catch(SQLException e){
            System.out.println("Error loading from database");
        }

        return outfits;
    }


    //clear indivdual item based on ID
    public void clearItem(int id){
        String sql = "DELETE FROM clothes WHERE id = ?";

       try(Connection conn = Connect.connect();
            PreparedStatement pstmt = conn.prepareStatement(sql)){

            pstmt.setInt(1, id);

            pstmt.executeUpdate();
       } catch (SQLException e) {
            System.out.println("Error deleting from database");
       }
    }

    //clear indivdual item based on Name
    public void clearOutfit(String name){
        String sql = "DELETE FROM outfits WHERE name = ?";

       try(Connection conn = Connect.connect();
            PreparedStatement pstmt = conn.prepareStatement(sql)){

            pstmt.setString(1, name);

            pstmt.executeUpdate();
       } catch (SQLException e) {
            System.out.println("Error deleting from database");
       }
    }
    
    //Clears whole file
    public void clearFile() {
       String sql = "DELETE FROM clothes";

       try(Connection conn = Connect.connect();
            Statement stmt = conn.createStatement()){

            stmt.executeUpdate(sql);
       } catch (SQLException e) {
            System.out.println("Error deleting from database");
       }
    }
}
