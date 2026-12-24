import java.util.Arrays;

public class Store {
    private Product[] catalog;
    private Order[] orders;
    private int orderCount;
    private int nextOrderNumber;

    public Store() {
        this.catalog = new Product[6];
        this.catalog[0] = new RegularProduct("P1", "Wireless Mouse", 350.00);
        this.catalog[1] = new BulkProduct("P2", "USB-C Cable", 120.00, 5, 10.0);
        this.catalog[2] = new FragileProduct("P3", "Glass Vase", 480.00, 30.00);
        this.catalog[3] = new BulkProduct("P4", "Notebook A5", 45.00, 10, 15.0);
        this.catalog[4] = new RegularProduct("P5", "Desk Lamp", 900.00);
        this.catalog[5] = new FragileProduct("P6", "Ceramic Mug Set", 260.00, 20.00);

        this.orders = new Order[10];
        this.orderCount = 0;
        this.nextOrderNumber = 1001;
    }

    public Product[] getCatalog() {
        return Arrays.copyOf(catalog, catalog.length);
    }

    public Product findProduct(String productId) {
        if (productId == null || productId.trim().isEmpty()) {
            throw new IllegalArgumentException("Product not found: ");
        }
        String cleanId = productId.trim();
        for (int i = 0; i < catalog.length; i++) {
            if (catalog[i].getId().equalsIgnoreCase(cleanId)) {
                return catalog[i];
            }
        }
        throw new IllegalArgumentException("Product not found: " + cleanId);
    }

    public Order createOrder(String customerName) {
        String id = "ORD-" + nextOrderNumber;
        Order newOrder = new Order(id, customerName);

        if (orderCount == orders.length) {
            orders = Arrays.copyOf(orders, orders.length * 2);
        }
        orders[orderCount] = newOrder;
        orderCount++;
        nextOrderNumber++;
        return newOrder;
    }

    public Order findOrder(String orderId) {
        if (orderId == null || orderId.trim().isEmpty()) {
            throw new IllegalArgumentException("Order not found: ");
        }
        String cleanId = orderId.trim();
        for (int i = 0; i < orderCount; i++) {
            if (orders[i].getOrderId().equalsIgnoreCase(cleanId)) {
                return orders[i];
            }
        }
        throw new IllegalArgumentException("Order not found: " + cleanId);
    }

    public Order[] getAllOrders() {
        return Arrays.copyOf(orders, orderCount);
    }
}
