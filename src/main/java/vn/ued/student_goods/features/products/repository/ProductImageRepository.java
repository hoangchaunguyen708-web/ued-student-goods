package vn.ued.student_goods.features.products.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.ued.student_goods.features.products.entity.ProductImage;

public interface ProductImageRepository extends JpaRepository<ProductImage, Long> {
}