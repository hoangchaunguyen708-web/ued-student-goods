// Suthat - M33: Gửi yêu cầu hỗ trợ
package vn.ued.student_goods.features.support.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.ued.student_goods.features.support.dto.SupportRequestDto;
import vn.ued.student_goods.features.support.entity.SupportRequest;
import vn.ued.student_goods.features.support.repository.SupportRequestRepository;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Nghiệp vụ gửi yêu cầu hỗ trợ / phản ánh của người dùng (M33).
 */
@Service
public class SupportRequestService {

    private final SupportRequestRepository supportRequestRepository;

    public SupportRequestService(SupportRequestRepository supportRequestRepository) {
        this.supportRequestRepository = supportRequestRepository;
    }

    @Transactional
    public SupportRequest submitRequest(SupportRequestDto dto) {
        if (dto.getRequesterId() == null) {
            throw new IllegalArgumentException("Thiếu mã người gửi yêu cầu (requesterId).");
        }
        if (dto.getTopic() == null || dto.getTopic().isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập chủ đề hỗ trợ.");
        }
        if (dto.getContent() == null || dto.getContent().isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập nội dung chi tiết.");
        }

        SupportRequest req = new SupportRequest();
        req.setSupportCode("HT-" + OffsetDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));
        req.setRequesterId(dto.getRequesterId());
        req.setTopic(dto.getTopic().trim());
        req.setRelatedOrderId(dto.getRelatedOrderId());
        req.setRelatedProductId(dto.getRelatedProductId());
        req.setContent(dto.getContent().trim());
        req.setSupportStatus("WAITING");
        req.setCreatedAt(OffsetDateTime.now());
        req.setUpdatedAt(OffsetDateTime.now());
        return supportRequestRepository.save(req);
    }

    public List<SupportRequest> listByRequester(Long requesterId) {
        return supportRequestRepository.findByRequesterIdOrderByCreatedAtDesc(requesterId);
    }

    public List<SupportRequest> listAll() {
        return supportRequestRepository.findAll();
    }
}
