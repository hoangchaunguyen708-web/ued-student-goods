// Suthat - M30-M32: Quản lý hợp đồng thuê
package vn.ued.student_goods.features.contracts.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.ued.student_goods.features.contracts.entity.ContractSignature;

import java.util.List;
import java.util.Optional;

@Repository
public interface ContractSignatureRepository extends JpaRepository<ContractSignature, Long> {
    List<ContractSignature> findByContractId(Long contractId);
    Optional<ContractSignature> findByContractIdAndSignerId(Long contractId, Long signerId);
}
