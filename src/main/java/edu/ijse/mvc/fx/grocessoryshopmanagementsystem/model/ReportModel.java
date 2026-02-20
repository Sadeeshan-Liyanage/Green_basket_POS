package edu.ijse.mvc.fx.grocessoryshopmanagementsystem.model;

import edu.ijse.mvc.fx.grocessoryshopmanagementsystem.db.DBConnection;
import edu.ijse.mvc.fx.grocessoryshopmanagementsystem.dto.ReportDTO;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReportModel {


    public boolean saveReport(ReportDTO dto) throws Exception {
        Connection conn = DBConnection.getInstance().getConnection();


        String sql = "INSERT INTO Report (reportType, generatedDate, orderId, userId) VALUES (?, CURDATE(), ?, ?)";

        PreparedStatement pstm = conn.prepareStatement(sql);
        pstm.setString(1, dto.getReportType());


        if (dto.getOrderId() == 0) {
            pstm.setNull(2, java.sql.Types.INTEGER);
        } else {
            pstm.setInt(2, dto.getOrderId());
        }


        if (dto.getUserId() == 0) {
            pstm.setNull(3, java.sql.Types.INTEGER);
        } else {
            pstm.setInt(3, dto.getUserId());
        }

        return pstm.executeUpdate() > 0;
    }

    public List<Integer> getAllOrderIds() throws Exception {
        List<Integer> orderIds = new ArrayList<>();


        String sql = "SELECT order_Id FROM Orders";

        Connection conn = DBConnection.getInstance().getConnection();
        PreparedStatement pstm = conn.prepareStatement(sql);
        ResultSet rst = pstm.executeQuery();

        while (rst.next()) {
            orderIds.add(rst.getInt(1));
        }
        return orderIds;
    }


    public List<Integer> getAllUserIds() throws Exception {
        List<Integer> userIds = new ArrayList<>();
        String sql = "SELECT userId FROM User";

        ResultSet rst = DBConnection.getInstance().getConnection().prepareStatement(sql).executeQuery();
        while (rst.next()) {
            userIds.add(rst.getInt(1));
        }
        return userIds;
    }


    public ReportDTO getReport(int reportId) throws Exception {
        Connection conn = DBConnection.getInstance().getConnection();
        String sql = "SELECT * FROM Report WHERE reportId = ?";
        PreparedStatement pstm = conn.prepareStatement(sql);
        pstm.setInt(1, reportId);
        ResultSet rst = pstm.executeQuery();

        if (rst.next()) {
            return new ReportDTO(
                    rst.getInt("reportId"),
                    rst.getString("reportType"),
                    rst.getString("generatedDate"),
                    rst.getInt("orderId"),
                    rst.getInt("userId")
            );
        }
        return null;
    }

}