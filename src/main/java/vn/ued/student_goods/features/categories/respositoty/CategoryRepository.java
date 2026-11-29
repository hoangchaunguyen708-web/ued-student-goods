package vn.ued.student_goods.features.categories.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.ued.student_goods.features.categories.entity.Category;
import java.util.List;
public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findByActiveTrueOrderByNameAsc();
}
