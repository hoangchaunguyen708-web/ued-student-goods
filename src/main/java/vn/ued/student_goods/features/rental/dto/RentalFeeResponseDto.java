// Suthat - M25-M29: Quản lý cho thuê đồ dùng
package vn.ued.student_goods.features.rental.dto;

import java.math.BigDecimal;

public class RentalFeeResponseDto {
    private long rentalDays;
    private BigDecimal rentalFee;
    private BigDecimal depositAmount;
    private BigDecimal totalPayable;
    private boolean requiresElectronicContract;

    public RentalFeeResponseDto(long rentalDays, BigDecimal rentalFee, BigDecimal depositAmount,
                                BigDecimal totalPayable, boolean requiresElectronicContract) {
        this.rentalDays = rentalDays;
        this.rentalFee = rentalFee;
        this.depositAmount = depositAmount;
        this.totalPayable = totalPayable;
        this.requiresElectronicContract = requiresElectronicContract;
    }

    public long getRentalDays() { return rentalDays; }
    public BigDecimal getRentalFee() { return rentalFee; }
    public BigDecimal getDepositAmount() { return depositAmount; }
    public BigDecimal getTotalPayable() { return totalPayable; }
    public boolean isRequiresElectronicContract() { return requiresElectronicContract; }
}
