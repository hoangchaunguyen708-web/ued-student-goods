package vn.ued.student_goods.features.users.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.ued.student_goods.common.BusinessException;
import vn.ued.student_goods.common.TextUtil;
import vn.ued.student_goods.features.products.entity.Product;
import vn.ued.student_goods.features.products.repository.ProductRepository;
import vn.ued.student_goods.features.reviews.service.ReviewService;
import vn.ued.student_goods.features.users.entity.AppUser;
import vn.ued.student_goods.features.users.repository.UserRepository;

@Service
public class UserDirectoryService {
    private final UserRepository users;
    private final ProductRepository products;
    private final ReviewService reviews;
    public UserDirectoryService(UserRepository users, ProductRepository products, ReviewService reviews) {
        this.users = users; this.products = products; this.reviews = reviews;
    }

    @Transactional(readOnly = true)
    public List<AppUser> search(String q) {
        String keyword = TextUtil.fold(TextUtil.trim(q));
        return users.findByRoleRoleCodeAndAccountStatusOrderByFullNameAsc("STUDENT", "ACTIVE").stream()
                .filter(u -> keyword.isEmpty() || TextUtil.fold(u.getFullName() + " " + TextUtil.trim(u.getStudentCode()) + " " + TextUtil.trim(u.getFaculty())).contains(keyword))
                .limit(100).toList();
    }

    @Transactional(readOnly = true)
    public AppUser getStudent(Long id) {
        AppUser user = users.findById(id).orElseThrow(() -> new BusinessException("Không tìm thấy sinh viên."));
        if (!user.isStudent() || !user.isActive()) throw new BusinessException("Không tìm thấy sinh viên đang hoạt động.");
        return user;
    }

    @Transactional(readOnly = true)
    public List<Product> publicProducts(Long userId) {
        return products.findByOwnerUserIdAndProductStatusInOrderByCreatedAtDesc(userId, List.of("APPROVED", "SOLD_OUT"));
    }

    public ReviewService.RatingSummary rating(Long userId) { return reviews.summaryOf(userId); }
}
