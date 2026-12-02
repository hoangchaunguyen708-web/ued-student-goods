package vn.ued.student_goods.features.products.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.ued.student_goods.features.products.entity.Product;
import vn.ued.student_goods.features.products.entity.ProductStatus;
import vn.ued.student_goods.features.products.entity.TransactionType;

import java.math.BigDecimal;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // M09, M11, M12: Tìm kiếm + Lọc sản phẩm đã duyệt và còn số lượng
    @Query("""
        SELECT p FROM Product p
        WHERE p.productStatus = :status
          AND p.quantity > 0
          AND (:keyword IS NULL OR :keyword = '' OR LOWER(p.productName) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(COALESCE(p.description, '')) LIKE LOWER(CONCAT('%', :keyword, '%')))
          AND (:categoryId IS NULL OR p.categoryId = :categoryId)
          AND (:type IS NULL OR p.transactionType = :type)
          AND (:maxPrice IS NULL OR p.price <= :maxPrice)
        ORDER BY p.createdAt DESC
    """)
    List<Product> searchPublicProducts(
            @Param("status") ProductStatus status,
            @Param("keyword") String keyword,
            @Param("categoryId") Long categoryId,
            @Param("type") TransactionType type,
            @Param("maxPrice") BigDecimal maxPrice
    );

    // Danh sách sản phẩm của một người dùng
    List<Product> findByOwnerIdOrderByCreatedAtDesc(Long ownerId);

    // Lấy tên danh mục và tên chủ sở hữu bằng Native Query (không phụ thuộc Entity của thành viên khác)
    @Query(value = "SELECT category_id, category_name FROM categories WHERE is_active = TRUE ORDER BY category_id", nativeQuery = true)
    List<Object[]> findAllActiveCategoriesRaw();

    @Query(value = "SELECT category_name FROM categories WHERE category_id = :id", nativeQuery = true)
    String findCategoryNameById(@Param("id") Long id);

    @Query(value = "SELECT full_name, student_code, faculty, email FROM users WHERE user_id = :id", nativeQuery = true)
    List<Object[]> findOwnerInfoById(@Param("id") Long id);

    // Ràng buộc M15: Đếm số đơn hàng đang xử lý/đang thuê gắn với sản phẩm này
    @Query(value = """
        SELECT COUNT(*) FROM order_items oi
        JOIN orders o ON oi.order_id = o.order_id
        WHERE oi.product_id = :productId
          AND o.order_status IN ('PENDING', 'CONFIRMED', 'IN_PROGRESS', 'DISPUTED')
    """, nativeQuery = true)
    long countActiveOrdersByProductId(@Param("productId") Long productId);
}