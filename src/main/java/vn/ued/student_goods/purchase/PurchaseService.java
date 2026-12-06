package vn.ued.student_goods.features.purchase.service;

import vn.ued.student_goods.features.purchase.entity.Purchase;
import vn.ued.student_goods.features.purchase.repository.PurchaseRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PurchaseService {

    private final PurchaseRepository purchaseRepository;

    public PurchaseService(PurchaseRepository purchaseRepository) {
        this.purchaseRepository = purchaseRepository;
    }

    // Tạo đơn mua hàng
    public Purchase createPurchase(Purchase purchase) {
        if (purchase.getBuyerId() == null
                || purchase.getSellerId() == null
                || purchase.getProductId() == null) {
            throw new IllegalArgumentException("Thiếu thông tin người mua, người bán hoặc sản phẩm");
        }

        if (purchase.getQuantity() == null || purchase.getQuantity() <= 0) {
            throw new IllegalArgumentException("Số lượng phải lớn hơn 0");
        }

        if (purchase.getUnitPrice() == null || purchase.getUnitPrice() < 0) {
            throw new IllegalArgumentException("Giá sản phẩm không hợp lệ");
        }

        purchase.setId(null);
        purchase.setStatus("PENDING");

        return purchaseRepository.save(purchase);
    }

    // Lấy tất cả đơn mua
    public List<Purchase> getAllPurchases() {
        return purchaseRepository.findAll();
    }

    // Lấy chi tiết đơn mua
    public Purchase getPurchaseById(Long id) {
        return purchaseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn mua"));
    }

    // Lấy đơn hàng của người bán
    public List<Purchase> getSellerPurchases(Long sellerId) {
        return purchaseRepository.findBySellerId(sellerId);
    }

    // Người bán xác nhận đơn
    public Purchase confirmPurchase(Long id, Long sellerId) {
        Purchase purchase = getPurchaseById(id);

        if (!sellerId.equals(purchase.getSellerId())) {
            throw new IllegalArgumentException("Không có quyền xác nhận đơn này");
        }

        if (!"PENDING".equals(purchase.getStatus())) {
            throw new IllegalArgumentException("Đơn hàng không ở trạng thái chờ xác nhận");
        }

        purchase.setStatus("CONFIRMED");

        return purchaseRepository.save(purchase);
    }

    // Người bán từ chối đơn
    public Purchase rejectPurchase(Long id, Long sellerId) {
        Purchase purchase = getPurchaseById(id);

        if (!sellerId.equals(purchase.getSellerId())) {
            throw new IllegalArgumentException("Không có quyền từ chối đơn này");
        }

        if (!"PENDING".equals(purchase.getStatus())) {
            throw new IllegalArgumentException("Đơn hàng không ở trạng thái chờ xác nhận");
        }

        purchase.setStatus("REJECTED");
        return purchaseRepository.save(purchase);
    }

    // Cập nhật trạng thái đơn
    public Purchase updateStatus(Long id, String status) {
        Purchase purchase = getPurchaseById(id);

        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("Trạng thái không được để trống");
        }

        purchase.setStatus(status.toUpperCase());

        return purchaseRepository.save(purchase);
    }

    // Kiểm tra số lượng
    public boolean checkQuantity(Integer quantity) {
        return quantity != null && quantity > 0;
    }

    // Lịch sử mua hàng của người mua
    public List<Purchase> getPurchaseHistory(Long buyerId) {
        return purchaseRepository.findByBuyerId(buyerId);
    }
}