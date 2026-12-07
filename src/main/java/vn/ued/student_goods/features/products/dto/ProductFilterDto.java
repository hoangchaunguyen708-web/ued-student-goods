package vn.ued.student_goods.features.products.dto;

import vn.ued.student_goods.features.products.entity.TransactionType;
import java.math.BigDecimal;

public class ProductFilterDto {
    private String keyword;
    private Long categoryId;
    private TransactionType transactionType;
    private BigDecimal maxPrice;

    // Getters & Setters
    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public TransactionType getTransactionType() { return transactionType; }
    public void setTransactionType(TransactionType transactionType) { this.transactionType = transactionType; }
    public BigDecimal getMaxPrice() { return maxPrice; }
    public void setMaxPrice(BigDecimal maxPrice) { this.maxPrice = maxPrice; }
}