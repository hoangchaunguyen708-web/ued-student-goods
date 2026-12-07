/** repository classes for the users feature. */
package vn.ued.student_goods.features.users.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.ued.student_goods.features.users.entity.Role;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Integer> {
    Optional<Role> findByRoleCode(String roleCode);
}
