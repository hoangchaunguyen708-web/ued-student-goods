// Suthat - M30-M32: Quản lý hợp đồng thuê
package vn.ued.student_goods.features.contracts.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.ued.student_goods.features.contracts.entity.RentalContract;

import java.util.Optional;

@Repository
public interface RentalContractRepository extends JpaRepository<RentalContract, Long> {
    Optional<RentalContract> findByContractCode(String contractCode);
    Optional<RentalContract> findByOrderItemId(Long orderItemId);
}
