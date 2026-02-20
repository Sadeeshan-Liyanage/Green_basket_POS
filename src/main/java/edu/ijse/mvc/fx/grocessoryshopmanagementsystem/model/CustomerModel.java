package edu.ijse.mvc.fx.grocessoryshopmanagementsystem.model;

import edu.ijse.mvc.fx.grocessoryshopmanagementsystem.db.DBConnection;
import edu.ijse.mvc.fx.grocessoryshopmanagementsystem.dto.CustomerDTO;


import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.view.JasperViewer;

import java.io.InputStream;
import java.sql.*;
import java.util.ArrayList;

public class CustomerModel {

    public String addCustomer(CustomerDTO dto) throws Exception {
        Connection conn = DBConnection.getInstance().getConnection();

        String sql = "INSERT INTO Customer (CustomerName, CustomerNumber, address) VALUES (?, ?, ?)";
        PreparedStatement pstm = conn.prepareStatement(sql);
        pstm.setString(1, dto.getCustomerName());
        pstm.setInt(2, dto.getCustomerNumber());
        pstm.setString(3, dto.getAddress());
        return pstm.executeUpdate() > 0 ? "Customer Saved!" : "Save Failed!";
    }

    public ArrayList<CustomerDTO> getAllCustomer() throws Exception {
        ArrayList<CustomerDTO> list = new ArrayList<>();
        ResultSet rst = DBConnection.getInstance().getConnection().prepareStatement("SELECT * FROM Customer").executeQuery();
        while (rst.next()) {
            list.add(new CustomerDTO(rst.getInt(1), rst.getString(2), rst.getInt(3), rst.getString(4)));
        }
        return list;
    }

    public CustomerDTO searchCustomer(int id) throws Exception {
        PreparedStatement pstm = DBConnection.getInstance().getConnection().prepareStatement("SELECT * FROM Customer WHERE customer_id=?");
        pstm.setInt(1, id);
        ResultSet rst = pstm.executeQuery();
        if (rst.next()) return new CustomerDTO(rst.getInt(1), rst.getString(2), rst.getInt(3), rst.getString(4));
        return null;
    }

    public String updateCustomer(CustomerDTO dto) throws Exception {
        String sql = "UPDATE Customer SET CustomerName=?, CustomerNumber=?, address=? WHERE customer_id=?";
        PreparedStatement pstm = DBConnection.getInstance().getConnection().prepareStatement(sql);
        pstm.setString(1, dto.getCustomerName());
        pstm.setInt(2, dto.getCustomerNumber());
        pstm.setString(3, dto.getAddress());
        pstm.setInt(4, dto.getCustomerId());
        return pstm.executeUpdate() > 0 ? "Updated!" : "Update Failed!";
    }

    public String deleteCustomer(String id) throws Exception {
        PreparedStatement pstm = DBConnection.getInstance().getConnection().prepareStatement("DELETE FROM Customer WHERE customer_id=?");
        pstm.setInt(1, Integer.parseInt(id));
        return pstm.executeUpdate() > 0 ? "Deleted!" : "Delete Failed!";
    }

    public void printCustomerReports() {
        try {
            Connection conn = DBConnection.getInstance().getConnection();

            InputStream inputStream = getClass().getResourceAsStream("/edu/ijse/mvc/fx/grocessoryshopmanagementsystem/report/allCustomer.jrxml");

            if (inputStream == null) {
                System.err.println("Report file not found!");
                return;
            }


            JasperReport jr = JasperCompileManager.compileReport(inputStream);
            JasperPrint jp = JasperFillManager.fillReport(jr, null, conn);


            JasperViewer viewer = new JasperViewer(jp, false);
            viewer.setTitle("All Customer Report");
            viewer.setVisible(true);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}