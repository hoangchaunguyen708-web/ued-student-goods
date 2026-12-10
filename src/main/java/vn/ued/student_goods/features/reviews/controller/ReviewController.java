package vn.ued.student_goods.features.reviews.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import vn.ued.student_goods.common.Flash;
import vn.ued.student_goods.features.reviews.service.ReviewService;
import vn.ued.student_goods.features.users.entity.AppUser;

/** M41: gửi đánh giá giao dịch cho đơn mua hoặc đơn thuê đã hoàn tất. */
@Controller
public class ReviewController {
    private final ReviewService reviews;

    public ReviewController(ReviewService reviews) {
        this.reviews = reviews;
    }

    @PostMapping("/orders/buy/{code}/review")
    public String reviewBuy(@RequestAttribute("me") AppUser me, @PathVariable String code,
                            @RequestParam(defaultValue = "0") int rating, @RequestParam(defaultValue = "") String comment,
                            HttpSession session) {
        reviews.submit(code, "BUY", me, rating, comment);
        Flash.ok(session, "Cảm ơn bạn đã đánh giá giao dịch " + code + ".");
        return "redirect:/orders/buy/" + code;
    }

    @PostMapping("/orders/rent/{code}/review")
    public String reviewRent(@RequestAttribute("me") AppUser me, @PathVariable String code,
                             @RequestParam(defaultValue = "0") int rating, @RequestParam(defaultValue = "") String comment,
                             HttpSession session) {
        reviews.submit(code, "RENT", me, rating, comment);
        Flash.ok(session, "Cảm ơn bạn đã đánh giá giao dịch " + code + ".");
        return "redirect:/orders/rent/" + code;
    }
}
