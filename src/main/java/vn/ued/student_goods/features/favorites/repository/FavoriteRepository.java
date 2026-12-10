package vn.ued.student_goods.features.favorites.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.ued.student_goods.features.favorites.entity.Favorite;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    Optional<Favorite> findByUserUserIdAndProductProductId(Long userId, Long productId);
    List<Favorite> findByUserUserIdOrderByCreatedAtDesc(Long userId);
    void deleteByUserUserIdAndProductProductId(Long userId, Long productId);
    @Query("select f.product.productId from Favorite f where f.user.userId = :uid")
    List<Long> findProductIdsByUserId(@Param("uid") Long userId);
}
