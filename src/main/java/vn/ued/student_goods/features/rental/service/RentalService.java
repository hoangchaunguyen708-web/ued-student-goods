// Suthat - M25-M29: Quản lý cho thuê đồ dùng
package vn.ued.student_goods.features.rental.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.ued.student_goods.features.rental.dto.RentalFeeResponseDto;
import vn.ued.student_goods.features.rental.dto.RentalRequestDto;
import vn.ued.student_goods.features.rental.entity.RentalDetail;
import vn.ued.student_goods.features.rental.repository.RentalDetailRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Nghiệp vụ quản lý giao dịch thuê đồ dùng (M25 – M29).
 */
@Service
public class RentalService {

    private static final long MAX_RENTAL_DAYS = 90L;
    private static final BigDecimal HIGH_VALUE_CONTRACT_THRESHOLD = new BigDecimal("1000000");

    private final RentalDetailRepository rentalDetailRepository;

    public RentalService(RentalDetailRepository rentalDetailRepository) {
        this.rentalDetailRepository = rentalDetailRepository;
    }

    /** M28 & M29: Kiểm tra thời hạn thuê và tính phí thuê + tiền cọc. */
    public RentalFeeResponseDto calculateRentalFee(LocalDate startDate, LocalDate endDate,
                                                   BigDecimal dailyPrice, BigDecimal depositAmount, int quantity) {
        validateRentalDates(startDate, endDate);
        if (dailyPrice == null || dailyPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Giá thuê theo ngày phải lớn hơn 0.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Số lượng thuê phải lớn hơn 0.");
        }
        BigDecimal safeDeposit = (depositAmount == null || depositAmount.compareTo(BigDecimal.ZERO) < 0)
                ? BigDecimal.ZERO : depositAmount;

        long days = Math.max(1L, ChronoUnit.DAYS.between(startDate, endDate));
        BigDecimal rentalFee = dailyPrice.multiply(BigDecimal.valueOf(days)).multiply(BigDecimal.valueOf(quantity));
        BigDecimal totalDeposit = safeDeposit.multiply(BigDecimal.valueOf(quantity));
        BigDecimal totalPayable = rentalFee.add(totalDeposit);
        boolean requiresContract = totalPayable.compareTo(HIGH_VALUE_CONTRACT_THRESHOLD) >= 0
                || totalDeposit.compareTo(HIGH_VALUE_CONTRACT_THRESHOLD) >= 0;

        return new RentalFeeResponseDto(days, rentalFee, totalDeposit, totalPayable, requiresContract);
    }

    /** M25: Tạo yêu cầu thuê mới. */
    @Transactional
    public RentalDetail createRentalRequest(RentalRequestDto dto) {
        validateRentalDates(dto.getStartDate(), dto.getEndDate());
        if (dto.getOrderItemId() == null) {
            throw new IllegalArgumentException("Thiếu mã chi tiết đơn hàng (orderItemId).");
        }
        if (rentalDetailRepository.findByOrderItemId(dto.getOrderItemId()).isPresent()) {
            throw new IllegalStateException("Chi tiết đơn hàng này đã có thông tin thuê.");
        }

        RentalDetail detail = new RentalDetail();
        detail.setOrderItemId(dto.getOrderItemId());
        detail.setStartDate(dto.getStartDate());
        detail.setEndDate(dto.getEndDate());
        detail.setDailyPrice(dto.getDailyPrice());
        detail.setDepositAmount(dto.getDepositAmount() != null ? dto.getDepositAmount() : BigDecimal.ZERO);
        detail.setHandoverPlace(dto.getHandoverPlace());
        detail.setHandoverNote(dto.getHandoverNote());
        detail.setDepositStatus("NOT_PAID");
        return rentalDetailRepository.save(detail);
    }

    /** M26: Lấy danh sách toàn bộ đơn thuê. */
    public List<RentalDetail> listAllRentals() {
        return rentalDetailRepository.findAll();
    }

    public RentalDetail getByOrderItemId(Long orderItemId) {
        return rentalDetailRepository.findByOrderItemId(orderItemId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy thông tin thuê cho mục đơn #" + orderItemId));
    }

    /** M27: Chủ đồ xác nhận bàn giao đồ thuê (giữ tiền cọc). */
    @Transactional
    public RentalDetail confirmHandover(Long rentalDetailId, String handoverNote) {
        RentalDetail detail = rentalDetailRepository.findById(rentalDetailId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn thuê #" + rentalDetailId));
        detail.setHandoverAt(OffsetDateTime.now());
        detail.setDepositStatus("HELD");
        if (handoverNote != null && !handoverNote.isBlank()) {
            detail.setHandoverNote(handoverNote);
        }
        return rentalDetailRepository.save(detail);
    }

    /** M27 & M29: Xác nhận trả đồ và xử lý hoàn/khấu trừ tiền cọc. */
    @Transactional
    public RentalDetail confirmReturnAndDeposit(Long rentalDetailId, String depositOutcome, String returnNote) {
        if (!List.of("REFUNDED", "PARTIALLY_DEDUCTED", "FORFEITED").contains(depositOutcome)) {
            throw new IllegalArgumentException("Trạng thái xử lý tiền cọc không hợp lệ: " + depositOutcome);
        }
        RentalDetail detail = rentalDetailRepository.findById(rentalDetailId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn thuê #" + rentalDetailId));
        detail.setReturnedAt(OffsetDateTime.now());
        detail.setDepositStatus(depositOutcome);
        detail.setReturnNote(returnNote);
        return rentalDetailRepository.save(detail);
    }

    /** M28: Kiểm tra quy tắc thời hạn thuê. */
    public void validateRentalDates(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Vui lòng chọn đầy đủ ngày bắt đầu và ngày kết thúc thuê.");
        }
        if (startDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Ngày bắt đầu thuê không được nhỏ hơn ngày hiện tại.");
        }
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("Ngày kết thúc thuê phải lớn hơn hoặc bằng ngày bắt đầu.");
        }
        long days = ChronoUnit.DAYS.between(startDate, endDate);
        if (days > MAX_RENTAL_DAYS) {
            throw new IllegalArgumentException("Thời hạn thuê tối đa là " + MAX_RENTAL_DAYS + " ngày.");
        }
    }
}
