package app.mufflershopapp.db;

import app.mufflershopapp.model.WorkOrderItem;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class WorkOrderItemDao extends BaseDao<WorkOrderItem> {

    @Override
    protected WorkOrderItem map(ResultSet r) throws SQLException {
        return new WorkOrderItem(
                r.getInt("orderID"),
                r.getInt("lineNo"),
                r.getInt("prodID"),
                r.getInt("quantity")
        );
    }

    public List<WorkOrderItem> findByOrder(int orderId) throws SQLException {
        return queryList("SELECT * FROM WORKORDERITEM WHERE orderID=? ORDER BY lineNo ASC", orderId);
    }

    public Optional<WorkOrderItem> findOne(int orderId, int lineNo) throws SQLException {
        return queryOne("SELECT * FROM WORKORDERITEM WHERE orderID=? AND lineNo=?", orderId, lineNo);
    }

    public int insert(WorkOrderItem it) throws SQLException {
        String sql = """
            INSERT INTO WORKORDERITEM(orderID, lineNo, prodID, quantity)
            VALUES(?, ?, ?, ?)
        """;
        return execute(sql, it.orderID(), it.lineNo(), it.prodID(), it.quantity());
    }

    public int update(WorkOrderItem it) throws SQLException {
        String sql = """
            UPDATE WORKORDERITEM SET prodID=?, quantity=?
            WHERE orderID=? AND lineNo=?
        """;
        return execute(sql, it.prodID(), it.quantity(), it.orderID(), it.lineNo());
    }

    public int delete(int orderId, int lineNo) throws SQLException {
        return execute("DELETE FROM WORKORDERITEM WHERE orderID=? AND lineNo=?", orderId, lineNo);
    }

    public int deleteByOrder(int orderId) throws SQLException {
        return execute("DELETE FROM WORKORDERITEM WHERE orderID=?", orderId);
    }
}
