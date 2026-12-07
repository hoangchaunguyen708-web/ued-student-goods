package vn.ued.student_goods.features.products.entity;

public enum TransactionType {
    SELL("Bán"),
    RENT("Cho thuê");

    private final String label;

    TransactionType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}