import java.util.Arrays;

public class Order {
    private String orderId;
    private String customerName;
    private OrderItem[] items;
    private int itemCount;
    private OrderStatus status;
    private String paymentMethodName;
    private double paymentFee;
    private double amountPaid;

    public Order(String orderId, String customerName) {
        if (customerName == null || customerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name cannot be empty.");
        }
        this.orderId = orderId;
        this.customerName = customerName.trim();
        this.items = new OrderItem[10];
        this.itemCount = 0;
        this.status = OrderStatus.PENDING;
        this.paymentMethodName = "";
        this.paymentFee = 0.0;
        this.amountPaid = 0.0;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public String getPaymentMethodName() {
        return paymentMethodName;
    }

    public double getPaymentFee() {
        return paymentFee;
    }

    public double getAmountPaid() {
        return amountPaid;
    }

    public OrderItem[] getItems() {
        return Arrays.copyOf(items, itemCount);
    }

    private void checkTransition(OrderStatus next) {
        if (!status.canMoveTo(next)) {
            throw new IllegalStateException("Cannot move order " + orderId + " from " + status + " to " + next + ".");
        }
    }

    public OrderItem addItem(Product product, int quantity) {
        if (status != OrderStatus.PENDING) {
            throw new IllegalStateException("Items can only be changed while the order is PENDING. Current status: " + status);
        }
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null.");
        }
        if (quantity < 1 || quantity > 50) {
            throw new IllegalArgumentException("Quantity must be between 1 and 50.");
        }

        for (int i = 0; i < itemCount; i++) {
            if (items[i].getProduct().getId().equalsIgnoreCase(product.getId())) {
                items[i].increaseQuantity(quantity);
                return items[i];
            }
        }

        if (itemCount == items.length) {
            items = Arrays.copyOf(items, items.length * 2);
        }
        OrderItem newItem = new OrderItem(product, quantity);
        items[itemCount] = newItem;
        itemCount++;
        return newItem;
    }

    public void removeItem(String productId) {
        if (status != OrderStatus.PENDING) {
            throw new IllegalStateException("Items can only be changed while the order is PENDING. Current status: " + status);
        }
        if (productId == null || productId.trim().isEmpty()) {
            throw new IllegalArgumentException("Product ID cannot be empty.");
        }

        int foundIndex = -1;
        for (int i = 0; i < itemCount; i++) {
            if (items[i].getProduct().getId().equalsIgnoreCase(productId.trim())) {
                foundIndex = i;
                break;
            }
        }

        if (foundIndex == -1) {
            throw new IllegalArgumentException("Product " + productId.trim() + " is not in order " + orderId + ".");
        }

        for (int i = foundIndex; i < itemCount - 1; i++) {
            items[i] = items[i + 1];
        }
        items[itemCount - 1] = null;
        itemCount--;
    }

    public double calculateTotal() {
        double total = 0.0;
        for (int i = 0; i < itemCount; i++) {
            total += items[i].getTotal();
        }
        return total;
    }

    public boolean pay(PaymentMethod method) {
        if (method == null) {
            throw new IllegalArgumentException("Payment method cannot be null.");
        }
        checkTransition(OrderStatus.PAID);
        if (itemCount == 0) {
            throw new IllegalStateException("Cannot pay for an empty order.");
        }

        double total = calculateTotal();
        double fee = method.calculateFee(total);
        double totalToCharge = total + fee;

        boolean success = method.pay(totalToCharge);
        if (success) {
            this.paymentMethodName = method.getName();
            this.paymentFee = fee;
            this.amountPaid = totalToCharge;
            this.status = OrderStatus.PAID;
            return true;
        }
        return false;
    }

    public void ship() {
        checkTransition(OrderStatus.SHIPPED);
        this.status = OrderStatus.SHIPPED;
    }

    public void deliver() {
        checkTransition(OrderStatus.DELIVERED);
        this.status = OrderStatus.DELIVERED;
    }

    public double cancel() {
        checkTransition(OrderStatus.CANCELLED);
        double refund = 0.0;
        if (this.status == OrderStatus.PAID) {
            refund = calculateTotal();
        }
        this.status = OrderStatus.CANCELLED;
        return refund;
    }
}
