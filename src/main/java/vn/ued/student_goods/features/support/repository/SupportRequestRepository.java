// Suthat - M33: Gửi yêu cầu hỗ trợ
package vn.ued.student_goods.features.support.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.ued.student_goods.features.support.entity.SupportRequest;

import java.util.List;

@Repository
public interface SupportRequestRepository extends JpaRepository<SupportRequest, Long> {
    List<SupportRequest> findByRequesterIdOrderByCreatedAtDesc(Long requesterId);
}
