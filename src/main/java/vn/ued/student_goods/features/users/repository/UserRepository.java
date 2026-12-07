package vn.ued.student_goods.features.users.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.ued.student_goods.features.users.entity.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailIgnoreCase(String email);

    Optional<User> findByStudentCodeIgnoreCase(String studentCode);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByStudentCodeIgnoreCase(String studentCode);

    @Query("""
            SELECT u FROM User u
            JOIN u.role r
            WHERE (:roleCode IS NULL OR :roleCode = '' OR UPPER(r.roleCode) = UPPER(:roleCode))
              AND (
                    :keyword IS NULL OR :keyword = '' OR
                    LOWER(u.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                    LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                    LOWER(COALESCE(u.studentCode, '')) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                    LOWER(COALESCE(u.faculty, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  )
            ORDER BY u.userId DESC
            """)
    List<User> searchUsers(@Param("keyword") String keyword, @Param("roleCode") String roleCode);
}