public class Coupon {
    private final String code;
    private final double discountAmount;

    public Coupon(String code, double discountAmount) {
        this.code = code;
        this.discountAmount = discountAmount;
    }

    public String getCode() {
        return code;
    }

    public double getDiscountAmount() {
        return discountAmount;
    }
}

