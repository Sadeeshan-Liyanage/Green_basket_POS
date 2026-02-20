package edu.ijse.mvc.fx.grocessoryshopmanagementsystem.model;

import edu.ijse.mvc.fx.grocessoryshopmanagementsystem.db.DBConnection;
import edu.ijse.mvc.fx.grocessoryshopmanagementsystem.tm.ItemTM;
import javafx.collections.ObservableList;

import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class OrderModel {

    public boolean placeOrder(int orderId, int customerId, int userId, String date, ObservableList<ItemTM> cartList) throws SQLException, ClassNotFoundException {
        Connection connection = null;
        try {
            connection = DBConnection.getInstance().getConnection();
            connection.setAutoCommit(false);


            String orderSql = "INSERT INTO Orders (orderDate, customerId, userId) VALUES (?, ?, ?)";


            PreparedStatement stm1 = connection.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS);
            stm1.setString(1, date);
            stm1.setInt(2, customerId);
            stm1.setInt(3, userId);

            if (stm1.executeUpdate() > 0) {

                ResultSet generatedKeys = stm1.getGeneratedKeys();
                int newOrderId = 0;
                if (generatedKeys.next()) {
                    newOrderId = generatedKeys.getInt(1);
                }


                String detailsSql = "INSERT INTO Order_Item VALUES (?, ?, ?, ?)";
                PreparedStatement stm2 = connection.prepareStatement(detailsSql);

                for (ItemTM item : cartList) {
                    stm2.setInt(1, newOrderId);
                    stm2.setInt(2, item.getItemId());
                    stm2.setInt(3, item.getQuantity());
                    stm2.setDouble(4, item.getUnitPrice());

                    if (stm2.executeUpdate() <= 0) {
                        connection.rollback();
                        return false;
                    }


                    String updateStockSql = "UPDATE Item SET quantity = quantity - ? WHERE itemId = ?";
                    PreparedStatement stm3 = connection.prepareStatement(updateStockSql);
                    stm3.setInt(1, item.getQuantity());
                    stm3.setInt(2, item.getItemId());
                    stm3.executeUpdate();
                }

                connection.commit();
                return true;
            }

            connection.rollback();
            return false;

        } catch (SQLException e) {
            if (connection != null) connection.rollback();
            throw e;
        } finally {
            if (connection != null) connection.setAutoCommit(true);
        }
    }



    public String getNextOrderId() throws Exception {
        Connection conn = DBConnection.getInstance().getConnection();

        ResultSet rst = conn.prepareStatement("SELECT order_Id FROM Orders ORDER BY order_Id DESC LIMIT 1").executeQuery();
        if (rst.next()) {
            return String.valueOf(rst.getInt(1) + 1);
        }
        return "1";
    }


    public String getCustomerIdByName(String name) throws Exception {
        Connection conn = DBConnection.getInstance().getConnection();

        String sql = "SELECT customer_id FROM Customer WHERE customerName = ? LIMIT 1";
        PreparedStatement pstm = conn.prepareStatement(sql);
        pstm.setString(1, name);
        ResultSet rst = pstm.executeQuery();

        if (rst.next()) {
            return String.valueOf(rst.getInt(1));
        }
        return null;
    }

    public String[] getItemDetails(String itemId) throws Exception {
        Connection conn = DBConnection.getInstance().getConnection();

        String sql = "SELECT itemName, unitPrice FROM Item WHERE itemId = ?";
        PreparedStatement pstm = conn.prepareStatement(sql);
        pstm.setString(1, itemId);
        ResultSet rst = pstm.executeQuery();

        if (rst.next()) {
            return new String[]{rst.getString(1), rst.getString(2)};
        }
        return null;
    }

    public Map<String, Integer> getMonthlyOrderCount() {
        Map<String, Integer> chartData = new LinkedHashMap<>();
        String query = "SELECT MONTHNAME(STR_TO_DATE(orderDate, '%Y-%m-%d')) AS month_name, " +
                "COUNT(order_Id) AS order_count " +
                "FROM Orders " +
                "GROUP BY month_name, MONTH(STR_TO_DATE(orderDate, '%Y-%m-%d')) " +
                "ORDER BY MONTH(STR_TO_DATE(orderDate, '%Y-%m-%d'))";

        try {
            Connection conn = DBConnection.getInstance().getConnection();
            PreparedStatement pstm = conn.prepareStatement(query);
            ResultSet rs = pstm.executeQuery();

            while (rs.next()) {
                chartData.put(rs.getString("month_name"), rs.getInt("order_count"));
            }
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
        }
        return chartData;
    }

}