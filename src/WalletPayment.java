public class WalletPayment implements PaymentMethod {
    private String phoneNumber;
    private double balance;

    public WalletPayment(String phoneNumber, double balance) {
        if (phoneNumber == null || !isValidPhone(phoneNumber.trim())) {
            throw new IllegalArgumentException("Phone number must be 11 digits starting with 01.");
        }
        if (balance < 0) {
            throw new IllegalArgumentException("Balance must be 0 or more.");
        }
        this.phoneNumber = phoneNumber.trim();
        this.balance = balance;
    }

    private boolean isValidPhone(String phone) {
        if (phone.length() != 11 || !phone.startsWith("01")) {
            return false;
        }
        for (int i = 0; i < phone.length(); i++) {
            if (!Character.isDigit(phone.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public String getName() {
        return "Wallet " + phoneNumber;
    }

    @Override
    public double calculateFee(double orderTotal) {
        return 0.00;
    }

    @Override
    public boolean pay(double amount) {
        if (balance >= amount) {
            balance -= amount;
            return true;
        }
        return false;
    }
}
