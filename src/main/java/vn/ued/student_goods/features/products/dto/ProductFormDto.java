package vn.ued.student_goods.features.products.dto;

import vn.ued.student_goods.features.products.entity.TransactionType;
import java.math.BigDecimal;

public class ProductFormDto {
    private Long id;
    private String productName;
    private Long categoryId;
    private TransactionType transactionType = TransactionType.SELL;
    private BigDecimal price;
    private BigDecimal depositDefault = BigDecimal.ZERO;
    private Integer quantity = 1;
    private String itemCondition = "Mới 95%";
    private String description;

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public TransactionType getTransactionType() { return transactionType; }
    public void setTransactionType(TransactionType transactionType) { this.transactionType = transactionType; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public BigDecimal getDepositDefault() { return depositDefault; }
    public void setDepositDefault(BigDecimal depositDefault) { this.depositDefault = depositDefault; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public String getItemCondition() { return itemCondition; }
    public void setItemCondition(String itemCondition) { this.itemCondition = itemCondition; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}