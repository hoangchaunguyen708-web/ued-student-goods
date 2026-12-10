package vn.ued.student_goods.features.productreviews.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import vn.ued.student_goods.common.Flash;
import vn.ued.student_goods.features.productreviews.service.ProductReviewService;
import vn.ued.student_goods.features.users.entity.AppUser;

@Controller
public class ProductReviewController {
    private final ProductReviewService reviews;
    public ProductReviewController(ProductReviewService reviews) { this.reviews = reviews; }

    @PostMapping("/products/{id}/reviews")
    public String submit(@RequestAttribute("me") AppUser me, @PathVariable Long id,
                         @RequestParam String orderCode, @RequestParam String orderType, @RequestParam int rating,
                         @RequestParam(defaultValue = "") String comment, HttpSession session) {
        reviews.submit(orderCode, orderType, id, me, rating, comment);
        Flash.ok(session, "Cảm ơn bạn đã đánh giá sản phẩm.");
        return "redirect:/products/" + id;
    }
}
