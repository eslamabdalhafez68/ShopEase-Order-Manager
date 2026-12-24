import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Store store = new Store();
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("\n===== ShopEase Order Manager =====");
            System.out.println("1. View products");
            System.out.println("2. Create new order");
            System.out.println("3. Add product to order");
            System.out.println("4. Remove product from order");
            System.out.println("5. View order details");
            System.out.println("6. Pay for order");
            System.out.println("7. Ship order");
            System.out.println("8. Mark order as delivered");
            System.out.println("9. Cancel order");
            System.out.println("10. View all orders");
            System.out.println("0. Exit");
            System.out.print("Choose an option: ");

            String choiceInput = scanner.nextLine().trim();
            int choice;
            try {
                choice = Integer.parseInt(choiceInput);
            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter a valid number.");
                continue;
            }

            try {
                switch (choice) {
                    case 1:
                        viewProducts(store);
                        break;
                    case 2:
                        createNewOrder(store, scanner);
                        break;
                    case 3:
                        addProductToOrder(store, scanner);
                        break;
                    case 4:
                        removeProductFromOrder(store, scanner);
                        break;
                    case 5:
                        viewOrderDetails(store, scanner);
                        break;
                    case 6:
                        payForOrder(store, scanner);
                        break;
                    case 7:
                        shipOrder(store, scanner);
                        break;
                    case 8:
                        deliverOrder(store, scanner);
                        break;
                    case 9:
                        cancelOrder(store, scanner);
                        break;
                    case 10:
                        viewAllOrders(store);
                        break;
                    case 0:
                        System.out.println("Goodbye!");
                        running = false;
                        break;
                    default:
                        System.out.println("Error: Invalid option. Please choose a number from the menu.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        scanner.close();
    }

    private static void viewProducts(Store store) {
        System.out.println("\n--- Product Catalog ---");
        System.out.printf("%-5s %-18s %-10s %s%n", "ID", "Name", "Price", "Pricing");
        Product[] products = store.getCatalog();
        for (int i = 0; i < products.length; i++) {
            Product p = products[i];
            System.out.printf("%-5s %-18s %-10.2f %s%n",
                    p.getId(), p.getName(), p.getBasePrice(), p.getPricingNote());
        }
    }

    private static void createNewOrder(Store store, Scanner scanner) {
        System.out.print("Customer name: ");
        String name = scanner.nextLine();
        Order order = store.createOrder(name);
        System.out.println("Order " + order.getOrderId() + " created for " + order.getCustomerName() + ". Status: " + order.getStatus());
    }

    private static void addProductToOrder(Store store, Scanner scanner) {
        System.out.print("Order ID: ");
        String orderId = scanner.nextLine();
        Order order = store.findOrder(orderId);

        System.out.print("Product ID: ");
        String productId = scanner.nextLine();
        Product product = store.findProduct(productId);

        System.out.print("Quantity: ");
        String qtyInput = scanner.nextLine().trim();
        int quantity;
        try {
            quantity = Integer.parseInt(qtyInput);
        } catch (NumberFormatException e) {
            System.out.println("Error: Please enter a valid number.");
            return;
        }

        OrderItem item = order.addItem(product, quantity);
        System.out.printf("Added %d x %s to %s. Now: quantity %d, line total %.2f%n",
                quantity, product.getName(), order.getOrderId(), item.getQuantity(), item.getTotal());
    }

    private static void removeProductFromOrder(Store store, Scanner scanner) {
        System.out.print("Order ID: ");
        String orderId = scanner.nextLine();
        Order order = store.findOrder(orderId);

        System.out.print("Product ID: ");
        String productId = scanner.nextLine();
        Product product = store.findProduct(productId);

        order.removeItem(product.getId());
        System.out.printf("Removed %s from %s. New total: %.2f%n",
                product.getId(), order.getOrderId(), order.calculateTotal());
    }

    private static void viewOrderDetails(Store store, Scanner scanner) {
        System.out.print("Order ID: ");
        String orderId = scanner.nextLine();
        Order order = store.findOrder(orderId);

        System.out.println("--------------------------------------------------");
        System.out.printf("Order: %-15s Customer: %s%n", order.getOrderId(), order.getCustomerName());
        System.out.println("Status: " + order.getStatus() + " (" + order.getStatus().getLabel() + ")");
        System.out.println("--------------------------------------------------");

        OrderItem[] items = order.getItems();
        if (items.length == 0) {
            System.out.println("(no items yet)");
        } else {
            System.out.printf("%-3s %-20s %-6s %s%n", "#", "Product", "Qty", "Line Total");
            for (int i = 0; i < items.length; i++) {
                OrderItem item = items[i];
                System.out.printf("%-3d %-20s %-6d %.2f%n",
                        (i + 1), item.getProduct().getName(), item.getQuantity(), item.getTotal());
            }
        }
        System.out.println("--------------------------------------------------");
        System.out.printf("Order Total: %.2f%n", order.calculateTotal());

        if (!order.getPaymentMethodName().isEmpty()) {
            System.out.println("Paid with: " + order.getPaymentMethodName());
            System.out.printf("Fee: %.2f | Amount charged: %.2f%n", order.getPaymentFee(), order.getAmountPaid());
        }
    }

    private static void payForOrder(Store store, Scanner scanner) {
        System.out.print("Order ID: ");
        String orderId = scanner.nextLine();
        Order order = store.findOrder(orderId);

        double total = order.calculateTotal();
        System.out.printf("Order total: %.2f%n", total);
        System.out.println("Payment method: 1. Cash on Delivery  2. Card  3. Wallet");
        System.out.print("Choose method: ");

        String methodInput = scanner.nextLine().trim();
        int methodChoice;
        try {
            methodChoice = Integer.parseInt(methodInput);
        } catch (NumberFormatException e) {
            System.out.println("Error: Please enter a valid number.");
            return;
        }

        PaymentMethod method = null;
        switch (methodChoice) {
            case 1:
                method = new CashOnDelivery();
                break;
            case 2:
                System.out.print("Card holder name: ");
                String holder = scanner.nextLine();
                System.out.print("Card number: ");
                String cardNum = scanner.nextLine();
                System.out.print("Available limit: ");
                double limit;
                try {
                    limit = Double.parseDouble(scanner.nextLine().trim());
                } catch (NumberFormatException e) {
                    System.out.println("Error: Please enter a valid number.");
                    return;
                }
                method = new CardPayment(holder, cardNum, limit);
                break;
            case 3:
                System.out.print("Phone number: ");
                String phone = scanner.nextLine();
                System.out.print("Balance: ");
                double balance;
                try {
                    balance = Double.parseDouble(scanner.nextLine().trim());
                } catch (NumberFormatException e) {
                    System.out.println("Error: Please enter a valid number.");
                    return;
                }
                method = new WalletPayment(phone, balance);
                break;
            default:
                System.out.println("Error: Invalid option. Please choose a number from the menu.");
                return;
        }

        boolean paid = order.pay(method);
        if (paid) {
            System.out.println("Payment successful with " + order.getPaymentMethodName() + ".");
            System.out.printf("Order total: %.2f | Fee: %.2f | Amount charged: %.2f%n",
                    total, order.getPaymentFee(), order.getAmountPaid());
            System.out.println("Order " + order.getOrderId() + " is now PAID.");
        } else {
            System.out.println("Payment declined by " + method.getName() + ". Order " + order.getOrderId() + " is still PENDING.");
        }
    }

    private static void shipOrder(Store store, Scanner scanner) {
        System.out.print("Order ID: ");
        String orderId = scanner.nextLine();
        Order order = store.findOrder(orderId);
        order.ship();
        System.out.println("Order " + order.getOrderId() + " is now SHIPPED.");
    }

    private static void deliverOrder(Store store, Scanner scanner) {
        System.out.print("Order ID: ");
        String orderId = scanner.nextLine();
        Order order = store.findOrder(orderId);
        order.deliver();
        System.out.println("Order " + order.getOrderId() + " is now DELIVERED.");
    }

    private static void cancelOrder(Store store, Scanner scanner) {
        System.out.print("Order ID: ");
        String orderId = scanner.nextLine();
        Order order = store.findOrder(orderId);
        double feeBeforeCancel = order.getPaymentFee();
        double refund = order.cancel();
        System.out.println("Order " + order.getOrderId() + " is now CANCELLED.");
        if (refund > 0) {
            System.out.printf("Refund: %.2f (the payment fee of %.2f is not refunded)%n", refund, feeBeforeCancel);
        } else {
            System.out.println("No refund is needed.");
        }
    }

    private static void viewAllOrders(Store store) {
        Order[] allOrders = store.getAllOrders();
        if (allOrders.length == 0) {
            System.out.println("No orders yet.");
            return;
        }
        System.out.println("\n--- All Orders ---");
        System.out.printf("%-12s %-18s %-8s %-12s %s%n", "Order ID", "Customer", "Lines", "Total", "Status");
        for (int i = 0; i < allOrders.length; i++) {
            Order o = allOrders[i];
            System.out.printf("%-12s %-18s %-8d %-12.2f %s%n",
                    o.getOrderId(), o.getCustomerName(), o.getItems().length, o.calculateTotal(), o.getStatus());
        }
    }
}
