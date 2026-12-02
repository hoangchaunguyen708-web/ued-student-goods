package vn.ued.student_goods.features.products.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.ued.student_goods.features.products.dto.ProductFilterDto;
import vn.ued.student_goods.features.products.dto.ProductFormDto;
import vn.ued.student_goods.features.products.entity.Product;
import vn.ued.student_goods.features.products.entity.TransactionType;
import vn.ued.student_goods.features.products.service.ProductService;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // Lấy ID người dùng đang đăng nhập từ Session (mặc định 1L khi test độc lập)
    private Long getCurrentUserId(HttpSession session) {
        Object userIdAttr = session.getAttribute("userId");
        if (userIdAttr instanceof Number num) {
            return num.longValue();
        }
        return 1L;
    }

    // M09, M11, M12: Danh sách sản phẩm công khai + Tìm kiếm + Lọc
    @GetMapping
    public String listProducts(@ModelAttribute("filter") ProductFilterDto filter, Model model, HttpSession session) {
        List<Product> products = productService.getPublicProducts(filter);
        Map<Long, String> categoryMap = productService.getCategoryMap();

        model.addAttribute("products", products);
        model.addAttribute("categoryMap", categoryMap);
        model.addAttribute("transactionTypes", TransactionType.values());
        model.addAttribute("currentUserId", getCurrentUserId(session));
        return "products/list";
    }

    // M10: Chi tiết sản phẩm
    @GetMapping("/{id}")
    public String productDetail(@PathVariable Long id, Model model, HttpSession session) {
        Product product = productService.getProductDetail(id);
        model.addAttribute("product", product);
        model.addAttribute("categoryName", productService.getCategoryName(product.getCategoryId()));
        model.addAttribute("ownerInfo", productService.getOwnerInfo(product.getOwnerId()));
        model.addAttribute("currentUserId", getCurrentUserId(session));
        return "products/detail";
    }

    // Danh sách đồ dùng của tôi
    @GetMapping("/my")
    public String myProducts(Model model, HttpSession session) {
        Long userId = getCurrentUserId(session);
        model.addAttribute("products", productService.getProductsByOwner(userId));
        model.addAttribute("categoryMap", productService.getCategoryMap());
        model.addAttribute("currentUser", productService.getOwnerInfo(userId));
        return "products/my-products";
    }

    // M13: Hiển thị form đăng sản phẩm mới
    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("productForm", new ProductFormDto());
        model.addAttribute("categoryMap", productService.getCategoryMap());
        model.addAttribute("transactionTypes", TransactionType.values());
        model.addAttribute("isEdit", false);
        return "products/form";
    }

    // M13 & M16: Xử lý đăng sản phẩm kèm upload nhiều ảnh
    @PostMapping("/create")
    public String handleCreate(@ModelAttribute("productForm") ProductFormDto form,
                               @RequestParam(value = "imageFiles", required = false) List<MultipartFile> imageFiles,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        try {
            productService.createProduct(form, imageFiles, getCurrentUserId(session));
            redirectAttributes.addFlashAttribute("successMsg", "Đăng tin thành công! Sản phẩm đang ở trạng thái Chờ duyệt.");
            return "redirect:/products/my";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", e.getMessage());
            return "redirect:/products/create";
        }
    }

    // M14: Hiển thị form cập nhật sản phẩm
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model, HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            Product product = productService.getProductDetail(id);
            if (!product.getOwnerId().equals(getCurrentUserId(session))) {
                redirectAttributes.addFlashAttribute("errorMsg", "Bạn không có quyền sửa sản phẩm này!");
                return "redirect:/products/my";
            }
            ProductFormDto form = new ProductFormDto();
            form.setId(product.getId());
            form.setProductName(product.getProductName());
            form.setCategoryId(product.getCategoryId());
            form.setTransactionType(product.getTransactionType());
            form.setPrice(product.getPrice());
            form.setDepositDefault(product.getDepositDefault());
            form.setQuantity(product.getQuantity());
            form.setItemCondition(product.getItemCondition());
            form.setDescription(product.getDescription());

            model.addAttribute("productForm", form);
            model.addAttribute("existingImages", product.getImages());
            model.addAttribute("categoryMap", productService.getCategoryMap());
            model.addAttribute("transactionTypes", TransactionType.values());
            model.addAttribute("isEdit", true);
            return "products/form";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", e.getMessage());
            return "redirect:/products/my";
        }
    }

    // M14 & M16: Lưu cập nhật sản phẩm
    @PostMapping("/{id}/edit")
    public String handleEdit(@PathVariable Long id,
                             @ModelAttribute("productForm") ProductFormDto form,
                             @RequestParam(value = "imageFiles", required = false) List<MultipartFile> imageFiles,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        try {
            productService.updateProduct(id, form, imageFiles, getCurrentUserId(session));
            redirectAttributes.addFlashAttribute("successMsg", "Đã cập nhật thông tin sản phẩm!");
            return "redirect:/products/my";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", e.getMessage());
            return "redirect:/products/" + id + "/edit";
        }
    }

    // M15: Ẩn / Hiện sản phẩm
    @PostMapping("/{id}/toggle-hide")
    public String toggleHide(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            productService.toggleHideProduct(id, getCurrentUserId(session));
            redirectAttributes.addFlashAttribute("successMsg", "Đã cập nhật trạng thái hiển thị của tin đăng.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/products/my";
    }

    // M15: Xóa sản phẩm
    @PostMapping("/{id}/delete")
    public String deleteProduct(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            productService.deleteProduct(id, getCurrentUserId(session));
            redirectAttributes.addFlashAttribute("successMsg", "Đã xóa sản phẩm khỏi hệ thống.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/products/my";
    }

    // M16: Đặt ảnh đại diện
    @PostMapping("/{productId}/images/{imageId}/primary")
    public String setPrimaryImage(@PathVariable Long productId, @PathVariable Long imageId,
                                  HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            productService.setPrimaryImage(productId, imageId, getCurrentUserId(session));
            redirectAttributes.addFlashAttribute("successMsg", "Đã đặt ảnh đại diện mới.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/products/" + productId + "/edit";
    }

    // M16: Xóa từng ảnh sản phẩm
    @PostMapping("/{productId}/images/{imageId}/delete")
    public String deleteImage(@PathVariable Long productId, @PathVariable Long imageId,
                              HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            productService.deleteProductImage(productId, imageId, getCurrentUserId(session));
            redirectAttributes.addFlashAttribute("successMsg", "Đã xóa hình ảnh.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/products/" + productId + "/edit";
    }
}