package com.example.demo;

import com.example.demo.db.*;
import com.example.demo.model.*;
import com.example.demo.service.WorkOrderService;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("hello-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 900, 600);
        stage.setTitle("Muffler Shop");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) throws Exception {

        //System.out.println(DataSource.class.getResource("schema.sql"));

        //Files.deleteIfExists(Path.of("mufflershop.db"));

        // 1) Init DB (file db) from resources
        DataSource.setUrl("jdbc:sqlite:mufflershop.db"); // or "jdbc:sqlite::memory:" for a temp DB
        DataSource.runSqlResource("schema.sql");
        DataSource.runSqlResource("seed.sql");   // optional

        var customers = new CustomerDao();
        var vehicles  = new VehicleDao();
        var products  = new ProductDao();
        var wos       = new WorkOrderDao();
        var items     = new WorkOrderItemDao();
        var svc       = new WorkOrderService();

        // 2) Basic CRUD sanity checks
        System.out.println("== Customers ==");
        customers.getAll().forEach(c ->
                System.out.printf("  #%d %s %s%n", c.custID(), c.firstName(), c.lastName()));

        System.out.println("== Products (before) ==");
        products.getAll().forEach(p ->
                System.out.printf("  #%d %-20s qty=%d min=%d%n", p.prodID(), p.name(), p.quantity(), p.minCount()));

        // Insert a new product
        var savedProd = products.insertReturning(new Product(
                null, "Resonator 18in", 8, "Borla", "Resonators", 3, "Performance resonator"));
        System.out.println("Inserted product id: " + savedProd.prodID());

        // Insert a new customer + vehicle (using your own data or those in seed.sql)
        var cust = new Customer(99, "(555) 000-1111", "Test", "User", "test@ex.com", "1 Road St");
        customers.insert(cust);
        vehicles.insert(new Vehicle("TESTVIN1234567890", 99, "Honda", "Civic", "Silver", 2018, 85000));

        // 3) Create a work order with items (transaction)
        var newItems = List.of(
                new WorkOrderItem(null, null, savedProd.prodID(), 2),        // 2x resonators
                new WorkOrderItem(null, null, products.getAll().get(0).prodID(), 1) // 1x first product in table
        );
        var wo = svc.createOrderWithItems(99, "TESTVIN1234567890", "Install exhaust parts", newItems);
        System.out.println("Created work order id: " + wo.orderID() + " at " + wo.creationDate());

        // 4) Verify stock decreased
        System.out.println("== Products (after) ==");
        products.getAll().forEach(p ->
                System.out.printf("  #%d %-20s qty=%d%n", p.prodID(), p.name(), p.quantity()));

        // 5) Read back work order + items
        System.out.println("== Work Orders ==");
        wos.getAll().forEach(o ->
                System.out.printf("  WO#%d cust=%d vin=%s completed=%s%n",
                        o.orderID(), o.custID(), o.vin(), o.completed()));
        System.out.println("Items for WO#" + wo.orderID());
        items.findByOrder(wo.orderID()).forEach(it ->
                System.out.printf("  line=%d prod=%d qty=%d%n", it.lineNo(), it.prodID(), it.quantity()));

        // 6) Toggle completed
        svc.setCompleted(wo.orderID(), true);
        System.out.println("WO completed? " + wos.findById(wo.orderID()).orElseThrow().completed());

        // 7) Remove an item and verify restock
        svc.removeItem(wo.orderID(), 1);
        System.out.println("Removed line 1, product quantities now:");
        products.getAll().forEach(p ->
                System.out.printf("  #%d %-20s qty=%d%n", p.prodID(), p.name(), p.quantity()));

        System.out.println("Smoke test finished ✅");

        launch();
    }
}