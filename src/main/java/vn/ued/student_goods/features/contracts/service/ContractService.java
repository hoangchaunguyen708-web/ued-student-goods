// Suthat - M30-M32: Quản lý hợp đồng thuê
package vn.ued.student_goods.features.contracts.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.ued.student_goods.features.contracts.entity.ContractSignature;
import vn.ued.student_goods.features.contracts.entity.RentalContract;
import vn.ued.student_goods.features.contracts.repository.ContractSignatureRepository;
import vn.ued.student_goods.features.contracts.repository.RentalContractRepository;
import vn.ued.student_goods.features.rental.entity.RentalDetail;
import vn.ued.student_goods.features.rental.repository.RentalDetailRepository;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Nghiệp vụ lập, xác nhận/ký và tra cứu hợp đồng thuê đồ dùng (M30 – M32).
 */
@Service
public class ContractService {

    private final RentalContractRepository contractRepository;
    private final ContractSignatureRepository signatureRepository;
    private final RentalDetailRepository rentalDetailRepository;

    public ContractService(RentalContractRepository contractRepository,
                           ContractSignatureRepository signatureRepository,
                           RentalDetailRepository rentalDetailRepository) {
        this.contractRepository = contractRepository;
        this.signatureRepository = signatureRepository;
        this.rentalDetailRepository = rentalDetailRepository;
    }

    /** M30: Tự động sinh hợp đồng thuê từ chi tiết đơn thuê. */
    @Transactional
    public RentalContract generateContract(Long orderItemId, Long renterId, Long ownerId, String productName) {
        if (contractRepository.findByOrderItemId(orderItemId).isPresent()) {
            throw new IllegalStateException("Hợp đồng cho mục đơn #" + orderItemId + " đã tồn tại.");
        }
        RentalDetail detail = rentalDetailRepository.findByOrderItemId(orderItemId)
                .orElseThrow(() -> new IllegalArgumentException("Chưa có thông tin thuê cho mục đơn #" + orderItemId));

        String code = "HD-" + OffsetDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + "-" + orderItemId;
        String content = String.format(
                "HỢP ĐỒNG THUÊ ĐỒ DÙNG CÁ NHÂN SINH VIÊN UED (%s)%n" +
                "- Sản phẩm thuê: %s (Mã chi tiết đơn: #%d)%n" +
                "- Thời hạn thuê: Từ %s đến %s%n" +
                "- Giá thuê theo ngày: %s VNĐ | Tiền đặt cọc: %s VNĐ%n" +
                "- Địa điểm bàn giao: %s%n" +
                "- Cam kết: Bên thuê có trách nhiệm bảo quản và hoàn trả đúng hạn; tiền cọc được hoàn trả sau khi bên cho thuê xác nhận tình trạng tài sản.",
                code,
                productName != null ? productName : ("Đồ dùng #" + orderItemId),
                orderItemId,
                detail.getStartDate(),
                detail.getEndDate(),
                detail.getDailyPrice(),
                detail.getDepositAmount(),
                detail.getHandoverPlace() != null ? detail.getHandoverPlace() : "Khuôn viên Trường ĐH Sư phạm - ĐH Đà Nẵng"
        );

        RentalContract contract = new RentalContract();
        contract.setContractCode(code);
        contract.setOrderItemId(orderItemId);
        contract.setContractContent(content);
        contract.setContractStatus("WAITING_SIGNATURE");
        contract = contractRepository.save(contract);

        // Tạo 2 bản ghi chờ xác nhận cho người thuê và người cho thuê
        createPendingSignature(contract.getContractId(), renterId);
        createPendingSignature(contract.getContractId(), ownerId);

        return contract;
    }

    private void createPendingSignature(Long contractId, Long signerId) {
        if (signerId == null) return;
        ContractSignature sig = new ContractSignature();
        sig.setContractId(contractId);
        sig.setSignerId(signerId);
        sig.setSignatureStatus("WAITING");
        signatureRepository.save(sig);
    }

    /** M31: Ghi nhận xác nhận/ký điện tử; tự động chuyển sang EFFECTIVE khi đủ 2 bên. */
    @Transactional
    public RentalContract signContract(Long contractId, Long signerId, String signatureImage, boolean accepted) {
        RentalContract contract = contractRepository.findById(contractId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hợp đồng #" + contractId));

        ContractSignature sig = signatureRepository.findByContractIdAndSignerId(contractId, signerId)
                .orElseGet(() -> {
                    ContractSignature created = new ContractSignature();
                    created.setContractId(contractId);
                    created.setSignerId(signerId);
                    return created;
                });

        sig.setSignatureImage(signatureImage);
        sig.setSignedAt(OffsetDateTime.now());
        sig.setSignatureStatus(accepted ? "SIGNED" : "DECLINED");
        signatureRepository.save(sig);

        if (!accepted) {
            contract.setContractStatus("CANCELLED");
            return contractRepository.save(contract);
        }

        List<ContractSignature> allSignatures = signatureRepository.findByContractId(contractId);
        long signedCount = allSignatures.stream().filter(s -> "SIGNED".equals(s.getSignatureStatus())).count();
        if (signedCount >= 2) {
            contract.setContractStatus("EFFECTIVE");
            contract.setEffectiveAt(OffsetDateTime.now());
        }
        return contractRepository.save(contract);
    }

    /** M32: Tra cứu hợp đồng theo mã hợp đồng hoặc danh sách toàn bộ hợp đồng. */
    public List<RentalContract> listAllContracts() {
        return contractRepository.findAll();
    }

    public RentalContract findByCode(String contractCode) {
        return contractRepository.findByContractCode(contractCode)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hợp đồng mã: " + contractCode));
    }

    public List<ContractSignature> getSignatures(Long contractId) {
        return signatureRepository.findByContractId(contractId);
    }

    /** Thanh lý hợp đồng khi hoàn tất trả đồ. */
    @Transactional
    public RentalContract liquidateContract(Long contractId) {
        RentalContract contract = contractRepository.findById(contractId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hợp đồng #" + contractId));
        contract.setContractStatus("LIQUIDATED");
        contract.setLiquidatedAt(OffsetDateTime.now());
        return contractRepository.save(contract);
    }
}
