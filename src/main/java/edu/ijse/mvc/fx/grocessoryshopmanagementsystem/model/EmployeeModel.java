package edu.ijse.mvc.fx.grocessoryshopmanagementsystem.model;

import edu.ijse.mvc.fx.grocessoryshopmanagementsystem.db.DBConnection;
import edu.ijse.mvc.fx.grocessoryshopmanagementsystem.dto.EmployeeDTO;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmployeeModel {

    public String saveEmployee(EmployeeDTO employee) throws Exception {
        Connection conn = DBConnection.getInstance().getConnection();

        String sql = "INSERT INTO Employee (emp_Name, emp_Address, emp_salary) VALUES (?, ?, ?)";
        PreparedStatement pstm = conn.prepareStatement(sql);
        pstm.setString(1, employee.getEmp_Name());
        pstm.setString(2, employee.getEmp_Address());
        pstm.setDouble(3, employee.getEmp_salary());

        return pstm.executeUpdate() > 0 ? "Employee Saved Successfully!" : "Save Failed!";
    }

    public String updateEmployee(EmployeeDTO employee) throws Exception {
        Connection conn = DBConnection.getInstance().getConnection();
        String sql = "UPDATE Employee SET emp_Name=?, emp_Address=?, emp_salary=? WHERE emp_id=?";
        PreparedStatement pstm = conn.prepareStatement(sql);
        pstm.setString(1, employee.getEmp_Name());
        pstm.setString(2, employee.getEmp_Address());
        pstm.setDouble(3, employee.getEmp_salary());
        pstm.setInt(4, employee.getEmp_id());

        return pstm.executeUpdate() > 0 ? "Employee Updated Successfully!" : "Update Failed!";
    }

    public String deleteEmployee(int employeeId) throws Exception {
        Connection conn = DBConnection.getInstance().getConnection();
        String sql = "DELETE FROM Employee WHERE emp_id=?";
        PreparedStatement pstm = conn.prepareStatement(sql);
        pstm.setInt(1, employeeId);

        return pstm.executeUpdate() > 0 ? "Employee Deleted Successfully!" : "Delete Failed!";
    }

    public EmployeeDTO getEmployee(int employeeId) throws Exception {
        Connection conn = DBConnection.getInstance().getConnection();
        String sql = "SELECT * FROM Employee WHERE emp_id=?";
        PreparedStatement pstm = conn.prepareStatement(sql);
        pstm.setInt(1, employeeId);
        ResultSet rst = pstm.executeQuery();

        if (rst.next()) {
            return new EmployeeDTO(rst.getInt(1), rst.getString(2), rst.getString(3), rst.getDouble(4));
        }
        return null;
    }

    public List<EmployeeDTO> getAllEmployees() throws Exception {
        List<EmployeeDTO> list = new ArrayList<>();
        Connection conn = DBConnection.getInstance().getConnection();
        ResultSet rst = conn.prepareStatement("SELECT * FROM Employee").executeQuery();

        while (rst.next()) {
            list.add(new EmployeeDTO(rst.getInt(1), rst.getString(2), rst.getString(3), rst.getDouble(4)));
        }
        return list;
    }
}