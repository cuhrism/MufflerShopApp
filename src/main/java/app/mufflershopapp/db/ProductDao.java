package app.mufflershopapp.db;

import app.mufflershopapp.model.Product;
import java.sql.*;
import java.util.*;

public class ProductDao extends BaseDao<Product> {

    @Override
    protected Product map(ResultSet r) throws SQLException {
        return new Product(
                r.getInt("prodID"),
                r.getString("name"),
                r.getInt("quantity"),
                r.getString("supplier"),
                r.getString("category"),
                r.getInt("minCount"),
                r.getString("description")
        );
    }

    public List<Product> getAll() throws SQLException {
        return queryList("SELECT * FROM PRODUCT ORDER BY name ASC");
    }

    public Optional<Product> findById(int id) throws SQLException {
        return queryOne("SELECT * FROM PRODUCT WHERE prodID = ?", id);
    }

    public List<Product> search(String keyword) throws SQLException {
        String q = "%" + keyword + "%";
        String sql = "SELECT * FROM PRODUCT WHERE name LIKE ? OR category LIKE ? OR supplier LIKE ? ORDER BY name";
        return queryList(sql, q, q, q);
    }

    /** Insert without supplying prodID (auto-inc). Returns the saved product with ID filled. */
    public Product insertReturning(Product p) throws SQLException {
        String sql = """
        INSERT INTO PRODUCT(name, quantity, supplier, category, minCount, description)
        VALUES(?,?,?,?,?,?)
    """;
        int id = executeReturningRowId(sql,
                p.name(), p.quantity(), p.supplier(), p.category(), p.minCount(), p.description());
        return new Product(id, p.name(), p.quantity(), p.supplier(), p.category(), p.minCount(), p.description());
    }


    public int update(Product p) throws SQLException {
        if (p.prodID() == null) throw new IllegalArgumentException("prodID required for update");
        String sql = """
            UPDATE PRODUCT SET name=?, quantity=?, supplier=?, category=?, minCount=?, description=?
            WHERE prodID=?
        """;
        return execute(sql, p.name(), p.quantity(), p.supplier(), p.category(), p.minCount(), p.description(), p.prodID());
    }

    public int updateQuantityDelta(int prodId, int delta) throws SQLException {
        return execute("UPDATE PRODUCT SET quantity = quantity + ? WHERE prodID = ?", delta, prodId);
    }

    public int delete(int id) throws SQLException {
        return execute("DELETE FROM PRODUCT WHERE prodID=?", id);
    }
}


