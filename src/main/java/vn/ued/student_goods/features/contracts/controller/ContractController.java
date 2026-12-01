// Suthat - M30-M32: Quản lý hợp đồng thuê
package vn.ued.student_goods.features.contracts.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.ued.student_goods.features.contracts.entity.ContractSignature;
import vn.ued.student_goods.features.contracts.entity.RentalContract;
import vn.ued.student_goods.features.contracts.service.ContractService;

import java.util.List;
import java.util.Map;

/**
 * REST API Backend quản lý hợp đồng thuê đồ dùng (M30 – M32).
 */
@RestController
@RequestMapping("/api/contracts")
public class ContractController {

    private final ContractService contractService;

    public ContractController(ContractService contractService) {
        this.contractService = contractService;
    }

    /** M32: Tra cứu danh sách tất cả hợp đồng thuê. */
    @GetMapping
    public ResponseEntity<List<RentalContract>> listContracts() {
        return ResponseEntity.ok(contractService.listAllContracts());
    }

    /** M32: Tra cứu chi tiết hợp đồng theo mã hợp đồng. */
    @GetMapping("/{code}")
    public ResponseEntity<RentalContract> getContractByCode(@PathVariable String code) {
        return ResponseEntity.ok(contractService.findByCode(code.trim()));
    }

    /** M32: Lấy danh sách xác nhận/chữ ký của hợp đồng. */
    @GetMapping("/{id}/signatures")
    public ResponseEntity<List<ContractSignature>> getContractSignatures(@PathVariable Long id) {
        return ResponseEntity.ok(contractService.getSignatures(id));
    }

    /** M30: Tạo hợp đồng thuê mới từ đơn thuê. */
    @PostMapping("/generate")
    public ResponseEntity<RentalContract> generateContract(@RequestParam Long orderItemId,
                                                           @RequestParam Long renterId,
                                                           @RequestParam Long ownerId,
                                                           @RequestParam(required = false) String productName) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(contractService.generateContract(orderItemId, renterId, ownerId, productName));
    }

    /** M31: Xác nhận / ký điện tử hợp đồng thuê. */
    @PostMapping("/{id}/sign")
    public ResponseEntity<RentalContract> signContract(@PathVariable Long id,
                                                       @RequestParam Long signerId,
                                                       @RequestParam(defaultValue = "true") boolean accepted,
                                                       @RequestBody(required = false) String signatureImage) {
        return ResponseEntity.ok(contractService.signContract(id, signerId, signatureImage, accepted));
    }

    /** Thanh lý hợp đồng sau khi trả đồ. */
    @PostMapping("/{id}/liquidate")
    public ResponseEntity<RentalContract> liquidateContract(@PathVariable Long id) {
        return ResponseEntity.ok(contractService.liquidateContract(id));
    }

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public ResponseEntity<Map<String, String>> handleBusinessError(RuntimeException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }
}
