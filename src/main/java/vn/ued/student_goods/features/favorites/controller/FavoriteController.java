package vn.ued.student_goods.features.favorites.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import vn.ued.student_goods.common.Flash;
import vn.ued.student_goods.features.favorites.entity.Favorite;
import vn.ued.student_goods.features.favorites.repository.FavoriteRepository;
import vn.ued.student_goods.features.products.repository.ProductRepository;
import vn.ued.student_goods.features.users.entity.AppUser;

@Controller
public class FavoriteController {
    private final FavoriteRepository favorites;
    private final ProductRepository products;
    public FavoriteController(FavoriteRepository favorites, ProductRepository products) {
        this.favorites=favorites; this.products=products;
    }
    @GetMapping("/favorites")
    public String list(@RequestAttribute("me") AppUser me, Model model) {
        model.addAttribute("favorites", favorites.findByUserUserIdOrderByCreatedAtDesc(me.getUserId()));
        return "favorites/list";
    }
    @PostMapping("/favorites/{productId}/toggle")
    public String toggle(@RequestAttribute("me") AppUser me, @PathVariable Long productId,
                         @RequestParam(defaultValue="/products") String redirect, HttpSession session) {
        if (!redirect.startsWith("/") || redirect.startsWith("//")) redirect="/products";
        if (favorites.findByUserUserIdAndProductProductId(me.getUserId(), productId).isPresent()) {
            favorites.deleteByUserUserIdAndProductProductId(me.getUserId(), productId);
            Flash.ok(session, "Đã bỏ sản phẩm khỏi danh sách đã lưu.");
        } else {
            var product = products.findById(productId).orElse(null);
            if (product != null && "APPROVED".equals(product.getProductStatus())) {
                Favorite f = new Favorite(); f.setUser(me); f.setProduct(product); favorites.save(f);
                Flash.ok(session, "Đã lưu sản phẩm yêu thích.");
            } else Flash.error(session, "Sản phẩm hiện không còn khả dụng.");
        }
        return "redirect:" + redirect;
    }
}
