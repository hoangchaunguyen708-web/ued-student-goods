package vn.ued.student_goods.features.products.entity;

public enum ProductStatus {
    PENDING("Chờ duyệt"),
    APPROVED("Đang hiển thị"),
    REJECTED("Đã từ chối"),
    HIDDEN("Tạm ẩn"),
    SOLD_OUT("Hết hàng");

    private final String label;

    ProductStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}