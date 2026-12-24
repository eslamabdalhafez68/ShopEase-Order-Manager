public class CardPayment implements PaymentMethod {
    private String cardHolderName;
    private String cardNumber;
    private double availableLimit;

    public CardPayment(String cardHolderName, String cardNumber, double availableLimit) {
        if (cardHolderName == null || cardHolderName.trim().isEmpty()) {
            throw new IllegalArgumentException("Card holder name cannot be empty.");
        }
        if (cardNumber == null || !isValidCardNumber(cardNumber.trim())) {
            throw new IllegalArgumentException("Card number must be exactly 16 digits.");
        }
        if (availableLimit <= 0) {
            throw new IllegalArgumentException("Available limit must be greater than 0.");
        }
        this.cardHolderName = cardHolderName.trim();
        this.cardNumber = cardNumber.trim();
        this.availableLimit = availableLimit;
    }

    private boolean isValidCardNumber(String num) {
        if (num.length() != 16) {
            return false;
        }
        for (int i = 0; i < num.length(); i++) {
            if (!Character.isDigit(num.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public String getName() {
        String last4 = cardNumber.substring(12);
        return "Card ending " + last4;
    }

    @Override
    public double calculateFee(double orderTotal) {
        return orderTotal * 0.02;
    }

    @Override
    public boolean pay(double amount) {
        if (amount <= availableLimit) {
            availableLimit -= amount;
            return true;
        }
        return false;
    }
}
