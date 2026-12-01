// Suthat - M33: Gửi yêu cầu hỗ trợ
package vn.ued.student_goods.features.support.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.ued.student_goods.features.support.dto.SupportRequestDto;
import vn.ued.student_goods.features.support.entity.SupportRequest;
import vn.ued.student_goods.features.support.service.SupportRequestService;

import java.util.List;
import java.util.Map;

/**
 * REST API Backend xử lý gửi và tra cứu yêu cầu hỗ trợ / phản ánh (M33).
 */
@RestController
@RequestMapping("/api/support")
public class SupportRequestController {

    private final SupportRequestService supportRequestService;

    public SupportRequestController(SupportRequestService supportRequestService) {
        this.supportRequestService = supportRequestService;
    }

    /** M33: Lấy danh sách toàn bộ yêu cầu hỗ trợ. */
    @GetMapping
    public ResponseEntity<List<SupportRequest>> listAllSupportRequests() {
        return ResponseEntity.ok(supportRequestService.listAll());
    }

    /** M33: Lấy danh sách yêu cầu hỗ trợ theo người gửi. */
    @GetMapping("/requester/{requesterId}")
    public ResponseEntity<List<SupportRequest>> listByRequester(@PathVariable Long requesterId) {
        return ResponseEntity.ok(supportRequestService.listByRequester(requesterId));
    }

    /** M33: Gửi yêu cầu hỗ trợ / phản ánh mới. */
    @PostMapping
    public ResponseEntity<SupportRequest> submitSupport(@RequestBody SupportRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(supportRequestService.submitRequest(dto));
    }

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public ResponseEntity<Map<String, String>> handleBusinessError(RuntimeException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }
}
