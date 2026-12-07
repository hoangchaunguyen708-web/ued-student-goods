package vn.ued.student_goods.features.purchase.controller;

import vn.ued.student_goods.features.purchase.entity.Purchase;
import vn.ued.student_goods.features.purchase.service.PurchaseService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/purchases")
public class PurchaseController {

    private final PurchaseService purchaseService;

    public PurchaseController(PurchaseService purchaseService) {
        this.purchaseService = purchaseService;
    }

    // M17: Tạo đơn mua hàng
    @PostMapping
    public Purchase createPurchase(@RequestBody Purchase purchase) {
        return purchaseService.createPurchase(purchase);
    }

    // M18: Xem danh sách đơn mua
    @GetMapping
    public List<Purchase> getAllPurchases() {
        return purchaseService.getAllPurchases();
    }

    // M19: Xem chi tiết đơn mua
    @GetMapping("/{id}")
    public Purchase getPurchaseById(@PathVariable Long id) {
        return purchaseService.getPurchaseById(id);
    }

    // M20: Người bán xác nhận đơn
    @PutMapping("/{id}/confirm")
    public Purchase confirmPurchase(
            @PathVariable Long id,
            @RequestParam Long sellerId) {
        return purchaseService.confirmPurchase(id, sellerId);
    }

    // M21: Người bán từ chối đơn
    @PutMapping("/{id}/reject")
    public Purchase rejectPurchase(
            @PathVariable Long id,
            @RequestParam Long sellerId) {
        return purchaseService.rejectPurchase(id, sellerId);
    }

    // M22: Cập nhật trạng thái
    @PutMapping("/{id}/status")
    public Purchase updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        return purchaseService.updateStatus(id, status);
    }

    // M23: Kiểm tra số lượng
    @GetMapping("/check-quantity")
    public boolean checkQuantity(@RequestParam Integer quantity) {
        return purchaseService.checkQuantity(quantity);
    }

    // M24: Lịch sử mua hàng
    @GetMapping("/history/{buyerId}")
    public List<Purchase> getPurchaseHistory(@PathVariable Long buyerId) {
        return purchaseService.getPurchaseHistory(buyerId);
    }

    // Danh sách đơn hàng của người bán
    @GetMapping("/seller/{sellerId}")
    public List<Purchase> getSellerPurchases(@PathVariable Long sellerId) {
        return purchaseService.getSellerPurchases(sellerId);
    }
}