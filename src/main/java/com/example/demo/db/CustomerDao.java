package com.example.demo.db;

import com.example.demo.model.Customer;
import java.sql.*;
import java.util.*;

public class CustomerDao extends com.example.demo.db.BaseDao<Customer> {

    @Override
    protected Customer map(ResultSet r) throws SQLException {
        return new Customer(
                r.getInt("custID"),
                r.getString("phoneNumber"),
                r.getString("firstName"),
                r.getString("lastName"),
                r.getString("email"),
                r.getString("address")
        );
    }

    public List<Customer> getAll() throws SQLException {
        return queryList("SELECT * FROM CUSTOMER ORDER BY lastName, firstName");
    }

    public Optional<Customer> findById(int id) throws SQLException {
        return queryOne("SELECT * FROM CUSTOMER WHERE custID = ?", id);
    }

    public List<Customer> search(String keyword) throws SQLException {
        String q = "%" + keyword + "%";
        String sql = """
            SELECT * FROM CUSTOMER
            WHERE (firstName || ' ' || lastName || ' ' || email || ' ' || phoneNumber || ' ' || address) LIKE ?
            ORDER BY lastName, firstName
        """;
        return queryList(sql, q);
    }

    public int insert(Customer c) throws SQLException {
        String sql = """
            INSERT INTO CUSTOMER(custID, phoneNumber, firstName, lastName, email, address)
            VALUES(?, ?, ?, ?, ?, ?)
        """;
        return execute(sql, c.custID(), c.phoneNumber(), c.firstName(), c.lastName(), c.email(), c.address());
    }

    public int update(Customer c) throws SQLException {
        String sql = """
            UPDATE CUSTOMER SET phoneNumber=?, firstName=?, lastName=?, email=?, address=?
            WHERE custID=?
        """;
        return execute(sql, c.phoneNumber(), c.firstName(), c.lastName(), c.email(), c.address(), c.custID());
    }

    public int delete(int id) throws SQLException {
        return execute("DELETE FROM CUSTOMER WHERE custID=?", id);
    }
}


