package edu.ijse.mvc.fx.grocessoryshopmanagementsystem.model;

import edu.ijse.mvc.fx.grocessoryshopmanagementsystem.db.DBConnection;
import edu.ijse.mvc.fx.grocessoryshopmanagementsystem.dto.ItemDTO;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;

public class ItemModel {

    public String saveItem(ItemDTO item) throws Exception {
        Connection conn = DBConnection.getInstance().getConnection();

        String sql = "INSERT INTO Item (itemName, category, unitPrice, quantity, expiryDate, supplier_Id) VALUES (?,?,?,?,?,?)";
        PreparedStatement pstm = conn.prepareStatement(sql);

        pstm.setString(1, item.getItemName());
        pstm.setString(2, item.getCategory());
        pstm.setDouble(3, item.getUnitPrice());
        pstm.setInt(4, item.getQuantity());
        pstm.setString(5, item.getExpiryDate());
        pstm.setInt(6, item.getSupplier_Id());

        return pstm.executeUpdate() > 0 ? "Item Saved Successfully!" : "Save Failed!";
    }

    public String updateItem(ItemDTO item) throws Exception {
        Connection conn = DBConnection.getInstance().getConnection();
        String sql = "UPDATE Item SET itemName=?, category=?, unitPrice=?, quantity=?, expiryDate=?, supplier_Id=? WHERE itemId=?";
        PreparedStatement pstm = conn.prepareStatement(sql);

        pstm.setString(1, item.getItemName());
        pstm.setString(2, item.getCategory());
        pstm.setDouble(3, item.getUnitPrice());
        pstm.setInt(4, item.getQuantity());
        pstm.setString(5, item.getExpiryDate());
        pstm.setInt(6, item.getSupplier_Id());
        pstm.setInt(7, item.getItemId());

        return pstm.executeUpdate() > 0 ? "Item Updated Successfully!" : "Update Failed!";
    }

    public String deleteItem(int itemId) throws Exception {
        Connection conn = DBConnection.getInstance().getConnection();
        PreparedStatement pstm = conn.prepareStatement("DELETE FROM Item WHERE itemId=?");
        pstm.setInt(1, itemId);
        return pstm.executeUpdate() > 0 ? "Item Deleted!" : "Delete Failed!";
    }

    public ItemDTO getItem(int itemId) throws Exception {
        Connection conn = DBConnection.getInstance().getConnection();
        PreparedStatement pstm = conn.prepareStatement("SELECT * FROM Item WHERE itemId=?");
        pstm.setInt(1, itemId);
        ResultSet rst = pstm.executeQuery();
        if (rst.next()) {
            return new ItemDTO(rst.getInt(1), rst.getString(2), rst.getString(3), rst.getDouble(4), rst.getInt(5), rst.getString(6), rst.getInt(7));
        }
        return null;
    }

    public ArrayList<ItemDTO> getAllItems() throws Exception {
        Connection conn = DBConnection.getInstance().getConnection();
        Statement stm = conn.createStatement();
        ResultSet rst = stm.executeQuery("SELECT * FROM Item");
        ArrayList<ItemDTO> items = new ArrayList<>();
        while (rst.next()) {
            items.add(new ItemDTO(rst.getInt(1), rst.getString(2), rst.getString(3), rst.getDouble(4), rst.getInt(5), rst.getString(6), rst.getInt(7)));
        }
        return items;
    }

    public int getTotalItemCount() throws SQLException, ClassNotFoundException {
        String query = "SELECT COUNT(*) FROM Item";

        Connection conn = DBConnection.getInstance().getConnection();
        PreparedStatement pstm = conn.prepareStatement(query);
        ResultSet rs = pstm.executeQuery();

        if (rs.next()) {
            return rs.getInt(1);
        }
        return 0;
    }

    public int getLowStockCount() throws SQLException, ClassNotFoundException {
        String query = "SELECT COUNT(*) FROM Item WHERE quantity < 10";
        Connection conn = DBConnection.getInstance().getConnection();
        PreparedStatement pstm = conn.prepareStatement(query);
        ResultSet rs = pstm.executeQuery();

        if (rs.next()) {
            return rs.getInt(1);
        }
        return 0;
    }


    public int getExpiredItemCount() throws SQLException, ClassNotFoundException {
        String query = "SELECT COUNT(*) FROM Item WHERE expiryDate <= CURDATE()";

        Connection conn = DBConnection.getInstance().getConnection();
        PreparedStatement pstm = conn.prepareStatement(query);
        ResultSet rs = pstm.executeQuery();

        if (rs.next()) {
            return rs.getInt(1);
        }
        return 0;
    }

    public ArrayList<ItemDTO> getLowStockItems() throws SQLException, ClassNotFoundException {
        ArrayList<ItemDTO> lowStockList = new ArrayList<>();
        String query = "SELECT * FROM Item WHERE quantity < 10 ORDER BY quantity ASC LIMIT 4";

        Connection conn = DBConnection.getInstance().getConnection();
        PreparedStatement pstm = conn.prepareStatement(query);
        ResultSet rs = pstm.executeQuery();

        while (rs.next()) {
            ItemDTO item = new ItemDTO(
                    rs.getInt("itemId"),
                    rs.getString("itemName"),
                    rs.getString("category"),
                    rs.getDouble("unitPrice"),
                    rs.getInt("quantity"),
                    rs.getString("expiryDate"),
                    rs.getInt("supplier_Id")
            );
            lowStockList.add(item);
        }
        return lowStockList;
    }
}