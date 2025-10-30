package app.mufflershopapp.db;

import app.mufflershopapp.model.Vehicle;
import java.sql.*;
import java.util.*;

public class VehicleDao extends BaseDao<Vehicle> {

    @Override
    protected Vehicle map(ResultSet r) throws SQLException {
        return new Vehicle(
                r.getString("vin"),
                r.getInt("custID"),
                r.getString("make"),
                r.getString("model"),
                r.getString("color"),
                r.getInt("year"),
                r.getInt("mileage")
        );
    }

    public List<Vehicle> getAll() throws SQLException {
        return queryList("SELECT * FROM VEHICLE ORDER BY year DESC, make, model");
    }

    public Optional<Vehicle> findByVin(String vin) throws SQLException {
        return queryOne("SELECT * FROM VEHICLE WHERE vin = ?", vin);
    }

    public List<Vehicle> findByCustomer(int custId) throws SQLException {
        return queryList("SELECT * FROM VEHICLE WHERE custID = ? ORDER BY year DESC", custId);
    }

    public int insert(Vehicle v) throws SQLException {
        String sql = """
            INSERT INTO VEHICLE (vin, custID, make, model, color, year, mileage)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """;
        return execute(sql, v.vin(), v.custID(), v.make(), v.model(), v.color(), v.year(), v.mileage());
    }

    public int update(Vehicle v) throws SQLException {
        String sql = """
            UPDATE VEHICLE
            SET custID=?, make=?, model=?, color=?, year=?, mileage=?
            WHERE vin=?
        """;
        return execute(sql, v.custID(), v.make(), v.model(), v.color(), v.year(), v.mileage(), v.vin());
    }

    public int delete(String vin) throws SQLException {
        return execute("DELETE FROM VEHICLE WHERE vin=?", vin);
    }
}

