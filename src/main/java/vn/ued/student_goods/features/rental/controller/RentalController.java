// Suthat - M25-M29: Quản lý cho thuê đồ dùng
package vn.ued.student_goods.features.rental.controller;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.ued.student_goods.features.rental.dto.RentalFeeResponseDto;
import vn.ued.student_goods.features.rental.dto.RentalRequestDto;
import vn.ued.student_goods.features.rental.entity.RentalDetail;
import vn.ued.student_goods.features.rental.service.RentalService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * REST API Backend quản lý giao dịch thuê đồ dùng (M25 – M29).
 */
@RestController
@RequestMapping("/api/rentals")
public class RentalController {

    private final RentalService rentalService;

    public RentalController(RentalService rentalService) {
        this.rentalService = rentalService;
    }

    /** M26: Lấy danh sách toàn bộ đơn thuê. */
    @GetMapping
    public ResponseEntity<List<RentalDetail>> listRentals() {
        return ResponseEntity.ok(rentalService.listAllRentals());
    }

    /** M26: Xem chi tiết đơn thuê theo mã chi tiết đơn hàng. */
    @GetMapping("/order-item/{orderItemId}")
    public ResponseEntity<RentalDetail> getByOrderItemId(@PathVariable Long orderItemId) {
        return ResponseEntity.ok(rentalService.getByOrderItemId(orderItemId));
    }

    /** M25 & M28: Tạo yêu cầu thuê mới và lưu thời hạn thuê. */
    @PostMapping
    public ResponseEntity<RentalDetail> createRental(@RequestBody RentalRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(rentalService.createRentalRequest(dto));
    }

    /** M27: Xác nhận bàn giao đồ thuê (giữ tiền cọc). */
    @PostMapping("/{id}/handover")
    public ResponseEntity<RentalDetail> confirmHandover(@PathVariable Long id,
                                                        @RequestParam(required = false) String handoverNote) {
        return ResponseEntity.ok(rentalService.confirmHandover(id, handoverNote));
    }

    /** M27 & M29: Xác nhận trả đồ và xử lý tiền cọc. */
    @PostMapping("/{id}/return")
    public ResponseEntity<RentalDetail> confirmReturn(@PathVariable Long id,
                                                      @RequestParam(defaultValue = "REFUNDED") String depositOutcome,
                                                      @RequestParam(required = false) String returnNote) {
        return ResponseEntity.ok(rentalService.confirmReturnAndDeposit(id, depositOutcome, returnNote));
    }

    /** M29: API tính phí thuê và tiền cọc. */
    @GetMapping("/calculate-fee")
    public ResponseEntity<RentalFeeResponseDto> calculateFee(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam BigDecimal dailyPrice,
            @RequestParam(defaultValue = "0") BigDecimal depositAmount,
            @RequestParam(defaultValue = "1") int quantity) {
        return ResponseEntity.ok(
                rentalService.calculateRentalFee(startDate, endDate, dailyPrice, depositAmount, quantity)
        );
    }

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public ResponseEntity<Map<String, String>> handleBusinessError(RuntimeException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }
}
