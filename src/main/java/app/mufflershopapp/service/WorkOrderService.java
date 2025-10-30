package app.mufflershopapp.service;


import app.mufflershopapp.db.DataSource;
import app.mufflershopapp.db.ProductDao;
import app.mufflershopapp.db.WorkOrderDao;
import app.mufflershopapp.db.WorkOrderItemDao;
import app.mufflershopapp.model.WorkOrder;
import app.mufflershopapp.model.WorkOrderItem;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class WorkOrderService {

    private final WorkOrderDao workOrderDao = new WorkOrderDao();
    private final WorkOrderItemDao itemDao   = new WorkOrderItemDao();
    private final ProductDao productDao      = new ProductDao();

    /* =========================
       CREATE ORDER + ITEMS (TX)
       ========================= */
    /**
     * Creates a new work order, inserts items, and decrements stock atomically.
     * @param custId customer id (FK)
     * @param vin vehicle vin (FK)
     * @param description text
     * @param items list of items; orderID/lineNo can be null and are ignored
     * @return the saved WorkOrder with generated orderID
     * @throws SQLException if any DB error occurs (all changes rolled back)
     * @throws IllegalStateException if any product is missing or understocked
     */
    public WorkOrder createOrderWithItems(int custId, String vin, String description,
                                          List<WorkOrderItem> items) throws SQLException {
        Objects.requireNonNull(vin, "vin is required");

        Connection c = DataSource.get();
        boolean prev = c.getAutoCommit();
        c.setAutoCommit(false);
        try {
            // 0) Validate stock before we write anything
            for (WorkOrderItem it : items) {
                int pid = it.prodID();
                int qty = it.quantity();
                var p = productDao.findById(pid)
                        .orElseThrow(() -> new IllegalStateException("Product not found: " + pid));
                if (qty <= 0) throw new IllegalStateException("Quantity must be > 0 for product " + pid);
                if (p.quantity() < qty) {
                    throw new IllegalStateException("Insufficient stock for product " + pid
                            + " (have " + p.quantity() + ", need " + qty + ")");
                }
            }

            // 1) Insert the parent work order (auto-increment ID)
            WorkOrder draft = new WorkOrder(null, custId, vin, description, LocalDate.now(), false);
            WorkOrder saved = workOrderDao.insertReturning(draft);

            // 2) Insert items + decrement stock
            int line = 1;
            for (WorkOrderItem it : items) {
                var item = new WorkOrderItem(saved.orderID(), line++, it.prodID(), it.quantity());
                itemDao.insert(item);
                productDao.updateQuantityDelta(it.prodID(), -it.quantity());
            }

            c.commit();
            return saved;
        } catch (Exception e) {
            c.rollback();
            if (e instanceof SQLException se) throw se;
            throw new SQLException(e); // surface a single checked type to callers
        } finally {
            c.setAutoCommit(prev);
        }
    }

    /* =========================
       MUTATIONS ON EXISTING WO
       ========================= */

    /** Adds a single item to an existing order and decrements stock (TX). */
    public void addItem(int orderId, int prodId, int quantity) throws SQLException {
        if (quantity <= 0) throw new IllegalArgumentException("quantity must be > 0");

        Connection c = DataSource.get();
        boolean prev = c.getAutoCommit();
        c.setAutoCommit(false);
        try {
            // Validate order exists
            workOrderDao.findById(orderId).orElseThrow(() ->
                    new IllegalStateException("Work order not found: " + orderId));

            // Validate stock
            var p = productDao.findById(prodId)
                    .orElseThrow(() -> new IllegalStateException("Product not found: " + prodId));
            if (p.quantity() < quantity)
                throw new IllegalStateException("Insufficient stock for product " + prodId);

            // Next line number
            int nextLine = itemDao.findByOrder(orderId).size() + 1;

            // Insert item + decrement
            itemDao.insert(new WorkOrderItem(orderId, nextLine, prodId, quantity));
            productDao.updateQuantityDelta(prodId, -quantity);

            c.commit();
        } catch (Exception e) {
            c.rollback();
            if (e instanceof SQLException se) throw se;
            throw new SQLException(e);
        } finally {
            c.setAutoCommit(prev);
        }
    }

    /** Removes an item and restores stock (TX). */
    public void removeItem(int orderId, int lineNo) throws SQLException {
        Connection c = DataSource.get();
        boolean prev = c.getAutoCommit();
        c.setAutoCommit(false);
        try {
            var item = itemDao.findOne(orderId, lineNo).orElseThrow(() ->
                    new IllegalStateException("Item not found order=" + orderId + " line=" + lineNo));

            // Delete item + restock
            itemDao.delete(orderId, lineNo);
            productDao.updateQuantityDelta(item.prodID(), +item.quantity());

            c.commit();
        } catch (Exception e) {
            c.rollback();
            if (e instanceof SQLException se) throw se;
            throw new SQLException(e);
        } finally {
            c.setAutoCommit(prev);
        }
    }

    /** Mark a work order completed / uncompleted. */
    public void setCompleted(int orderId, boolean completed) throws SQLException {
        workOrderDao.markCompleted(orderId, completed);
    }

    /**
     * Cancels an order: deletes items (restocking quantities) and deletes the order (TX).
     * Assumes ON DELETE CASCADE on WORKORDER -> WORKORDERITEM is enabled,
     * but we still restock manually before deleting the parent.
     */
    public void cancelOrder(int orderId) throws SQLException {
        Connection c = DataSource.get();
        boolean prev = c.getAutoCommit();
        c.setAutoCommit(false);
        try {
            // Restock all items
            var items = itemDao.findByOrder(orderId);
            for (var it : items) {
                productDao.updateQuantityDelta(it.prodID(), +it.quantity());
            }
            // Delete the order (items will cascade if FK is set with ON DELETE CASCADE)
            workOrderDao.delete(orderId);

            c.commit();
        } catch (Exception e) {
            c.rollback();
            if (e instanceof SQLException se) throw se;
            throw new SQLException(e);
        } finally {
            c.setAutoCommit(prev);
        }
    }

    /* =========================
       READ HELPERS
       ========================= */

    public List<WorkOrder> listAll() throws SQLException {
        return workOrderDao.getAll();
    }

    public List<WorkOrderItem> listItems(int orderId) throws SQLException {
        return itemDao.findByOrder(orderId);
    }
}
