package app.mufflershopapp.db;

import app.mufflershopapp.model.WorkOrder;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class WorkOrderDao extends BaseDao<WorkOrder> {

    @Override
    protected WorkOrder map(ResultSet r) throws SQLException {
        return new WorkOrder(
                r.getInt("orderID"),
                r.getInt("custID"),
                r.getString("vin"),
                r.getString("description"),
                LocalDate.parse(r.getString("creationDate")),
                r.getInt("completed") != 0
        );
    }

    public List<WorkOrder> getAll() throws SQLException {
        return queryList("SELECT * FROM WORKORDER ORDER BY creationDate DESC");
    }

    public Optional<WorkOrder> findById(int orderId) throws SQLException {
        return queryOne("SELECT * FROM WORKORDER WHERE orderID = ?", orderId);
    }

    public List<WorkOrder> findByCustomer(int custId) throws SQLException {
        return queryList("SELECT * FROM WORKORDER WHERE custID = ? ORDER BY creationDate DESC", custId);
    }

    public List<WorkOrder> findByVehicle(String vin) throws SQLException {
        return queryList("SELECT * FROM WORKORDER WHERE vin = ? ORDER BY creationDate DESC", vin);
    }

    /** Insert and return with generated orderID filled. */
    public WorkOrder insertReturning(WorkOrder wo) throws SQLException {
        String sql = """
        INSERT INTO WORKORDER(custID, vin, description, creationDate, completed)
        VALUES(?, ?, ?, ?, ?)
    """;
        int id = executeReturningRowId(sql,
                wo.custID(), wo.vin(), wo.description(), wo.creationDate().toString(), wo.completed() ? 1 : 0);
        return new WorkOrder(id, wo.custID(), wo.vin(), wo.description(), wo.creationDate(), wo.completed());
    }


    public int update(WorkOrder wo) throws SQLException {
        if (wo.orderID() == null) throw new IllegalArgumentException("orderID required for update");
        String sql = """
            UPDATE WORKORDER
            SET custID=?, vin=?, description=?, creationDate=?, completed=?
            WHERE orderID=?
        """;
        return execute(sql,
                wo.custID(), wo.vin(), wo.description(), wo.creationDate().toString(), wo.completed() ? 1 : 0, wo.orderID());
    }

    public int markCompleted(int orderId, boolean completed) throws SQLException {
        return execute("UPDATE WORKORDER SET completed=? WHERE orderID=?",
                completed ? 1 : 0, orderId);
    }

    public int delete(int orderId) throws SQLException {
        return execute("DELETE FROM WORKORDER WHERE orderID=?", orderId);
    }
}
