// Suthat - M25-M29: Quản lý cho thuê đồ dùng
package vn.ued.student_goods.features.rental.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "rental_details")
public class RentalDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "rental_detail_id")
    private Long rentalDetailId;

    @Column(name = "order_item_id", nullable = false, unique = true)
    private Long orderItemId;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "daily_price", nullable = false, precision = 14, scale = 2)
    private BigDecimal dailyPrice;

    @Column(name = "deposit_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal depositAmount = BigDecimal.ZERO;

    @Column(name = "handover_place", length = 250)
    private String handoverPlace;

    @Column(name = "handover_at")
    private OffsetDateTime handoverAt;

    @Column(name = "returned_at")
    private OffsetDateTime returnedAt;

    @Column(name = "deposit_status", nullable = false, length = 20)
    private String depositStatus = "NOT_PAID";

    @Column(name = "handover_note", columnDefinition = "TEXT")
    private String handoverNote;

    @Column(name = "return_note", columnDefinition = "TEXT")
    private String returnNote;

    public Long getRentalDetailId() { return rentalDetailId; }
    public void setRentalDetailId(Long rentalDetailId) { this.rentalDetailId = rentalDetailId; }

    public Long getOrderItemId() { return orderItemId; }
    public void setOrderItemId(Long orderItemId) { this.orderItemId = orderItemId; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public BigDecimal getDailyPrice() { return dailyPrice; }
    public void setDailyPrice(BigDecimal dailyPrice) { this.dailyPrice = dailyPrice; }

    public BigDecimal getDepositAmount() { return depositAmount; }
    public void setDepositAmount(BigDecimal depositAmount) { this.depositAmount = depositAmount; }

    public String getHandoverPlace() { return handoverPlace; }
    public void setHandoverPlace(String handoverPlace) { this.handoverPlace = handoverPlace; }

    public OffsetDateTime getHandoverAt() { return handoverAt; }
    public void setHandoverAt(OffsetDateTime handoverAt) { this.handoverAt = handoverAt; }

    public OffsetDateTime getReturnedAt() { return returnedAt; }
    public void setReturnedAt(OffsetDateTime returnedAt) { this.returnedAt = returnedAt; }

    public String getDepositStatus() { return depositStatus; }
    public void setDepositStatus(String depositStatus) { this.depositStatus = depositStatus; }

    public String getHandoverNote() { return handoverNote; }
    public void setHandoverNote(String handoverNote) { this.handoverNote = handoverNote; }

    public String getReturnNote() { return returnNote; }
    public void setReturnNote(String returnNote) { this.returnNote = returnNote; }
}
