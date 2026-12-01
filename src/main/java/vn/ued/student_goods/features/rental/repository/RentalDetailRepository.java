// Suthat - M25-M29: Quản lý cho thuê đồ dùng
package vn.ued.student_goods.features.rental.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.ued.student_goods.features.rental.entity.RentalDetail;

import java.util.List;
import java.util.Optional;

@Repository
public interface RentalDetailRepository extends JpaRepository<RentalDetail, Long> {
    Optional<RentalDetail> findByOrderItemId(Long orderItemId);
    List<RentalDetail> findByDepositStatus(String depositStatus);
}
