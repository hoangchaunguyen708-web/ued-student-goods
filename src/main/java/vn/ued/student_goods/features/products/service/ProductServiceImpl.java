package vn.ued.student_goods.features.products.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import vn.ued.student_goods.features.products.dto.ProductFilterDto;
import vn.ued.student_goods.features.products.dto.ProductFormDto;
import vn.ued.student_goods.features.products.entity.*;
import vn.ued.student_goods.features.products.repository.ProductImageRepository;
import vn.ued.student_goods.features.products.repository.ProductRepository;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.*;
import java.util.*;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ProductImageRepository imageRepository;
    private static final String UPLOAD_DIR = "uploads/products";

    public ProductServiceImpl(ProductRepository productRepository, ProductImageRepository imageRepository) {
        this.productRepository = productRepository;
        this.imageRepository = imageRepository;
    }

    @Override
    public List<Product> getPublicProducts(ProductFilterDto filter) {
        if (filter == null) filter = new ProductFilterDto();
        return productRepository.searchPublicProducts(
                ProductStatus.APPROVED,
                filter.getKeyword(),
                filter.getCategoryId(),
                filter.getTransactionType(),
                filter.getMaxPrice()
        );
    }

    @Override
    public Product getProductDetail(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm có mã #" + productId));
    }

    @Override
    public List<Product> getProductsByOwner(Long ownerId) {
        return productRepository.findByOwnerIdOrderByCreatedAtDesc(ownerId);
    }

    @Override
    @Transactional
    public Product createProduct(ProductFormDto dto, List<MultipartFile> files, Long ownerId) {
        validateForm(dto);
        Product product = new Product();
        product.setOwnerId(ownerId);
        mapDtoToEntity(dto, product);
        // Theo đặc tả FR-11: Tin mới đăng mặc định ở trạng thái PENDING chờ kiểm duyệt
        product.setProductStatus(ProductStatus.PENDING);

        Product saved = productRepository.save(product);
        saveUploadedImages(saved, files, true);
        return saved;
    }

    @Override
    @Transactional
    public Product updateProduct(Long productId, ProductFormDto dto, List<MultipartFile> newFiles, Long ownerId) {
        validateForm(dto);
        Product product = getOwnedProduct(productId, ownerId);
        mapDtoToEntity(dto, product);
        // Nếu tin từng bị từ chối và chủ tin sửa lại -> chuyển về PENDING để duyệt lại
        if (product.getProductStatus() == ProductStatus.REJECTED) {
            product.setProductStatus(ProductStatus.PENDING);
            product.setRejectionReason(null);
        }
        boolean hasNoPrimary = product.getImages().stream().noneMatch(img -> Boolean.TRUE.equals(img.getIsPrimary()));
        saveUploadedImages(product, newFiles, hasNoPrimary);
        return productRepository.save(product);
    }

    @Override
    @Transactional
    public void toggleHideProduct(Long productId, Long ownerId) {
        Product product = getOwnedProduct(productId, ownerId);
        if (product.getProductStatus() == ProductStatus.HIDDEN) {
            product.setProductStatus(ProductStatus.APPROVED);
        } else if (product.getProductStatus() == ProductStatus.APPROVED || product.getProductStatus() == ProductStatus.PENDING) {
            product.setProductStatus(ProductStatus.HIDDEN);
        } else {
            throw new IllegalStateException("Không thể ẩn/hiện sản phẩm ở trạng thái hiện tại.");
        }
        productRepository.save(product);
    }

    @Override
    @Transactional
    public void deleteProduct(Long productId, Long ownerId) {
        Product product = getOwnedProduct(productId, ownerId);
        // FR-14: Không cho xóa khi đang có đơn mua/thuê chưa hoàn tất
        long activeOrders = productRepository.countActiveOrdersByProductId(productId);
        if (activeOrders > 0) {
            throw new IllegalStateException("Sản phẩm đang có " + activeOrders + " đơn giao dịch chưa hoàn tất. Bạn chỉ có thể Tạm ẩn tin này!");
        }
        for (ProductImage img : product.getImages()) {
            deletePhysicalFile(img.getImageUrl());
        }
        productRepository.delete(product);
    }

    @Override
    @Transactional
    public void deleteProductImage(Long productId, Long imageId, Long ownerId) {
        Product product = getOwnedProduct(productId, ownerId);
        ProductImage target = product.getImages().stream()
                .filter(img -> img.getId().equals(imageId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hình ảnh cần xóa."));

        boolean wasPrimary = Boolean.TRUE.equals(target.getIsPrimary());
        deletePhysicalFile(target.getImageUrl());
        product.getImages().remove(target);
        imageRepository.delete(target);

        if (wasPrimary && !product.getImages().isEmpty()) {
            product.getImages().get(0).setIsPrimary(true);
        }
        productRepository.save(product);
    }

    @Override
    @Transactional
    public void setPrimaryImage(Long productId, Long imageId, Long ownerId) {
        Product product = getOwnedProduct(productId, ownerId);
        for (ProductImage img : product.getImages()) {
            img.setIsPrimary(img.getId().equals(imageId));
        }
        productRepository.save(product);
    }

    @Override
    public Map<Long, String> getCategoryMap() {
        Map<Long, String> map = new LinkedHashMap<>();
        for (Object[] row : productRepository.findAllActiveCategoriesRaw()) {
            map.put(((Number) row[0]).longValue(), String.valueOf(row[1]));
        }
        return map;
    }

    @Override
    public String getCategoryName(Long categoryId) {
        String name = productRepository.findCategoryNameById(categoryId);
        return name != null ? name : "Khác";
    }

    @Override
    public Map<String, String> getOwnerInfo(Long ownerId) {
        Map<String, String> info = new HashMap<>();
        List<Object[]> rows = productRepository.findOwnerInfoById(ownerId);
        if (!rows.isEmpty()) {
            Object[] r = rows.get(0);
            info.put("fullName", r[0] != null ? r[0].toString() : "Sinh viên UED");
            info.put("studentCode", r[1] != null ? r[1].toString() : "N/A");
            info.put("faculty", r[2] != null ? r[2].toString() : "ĐH Sư phạm - ĐHĐN");
            info.put("email", r[3] != null ? r[3].toString() : "");
        } else {
            info.put("fullName", "Sinh viên UED (#" + ownerId + ")");
            info.put("studentCode", "UED");
            info.put("faculty", "ĐH Sư phạm - ĐHĐN");
            info.put("email", "");
        }
        return info;
    }

    // --- Các hàm hỗ trợ nội bộ ---
    private Product getOwnedProduct(Long productId, Long ownerId) {
        Product product = getProductDetail(productId);
        if (!Objects.equals(product.getOwnerId(), ownerId)) {
            throw new SecurityException("Bạn không có quyền chỉnh sửa hoặc xóa tin đăng của người khác!");
        }
        return product;
    }

    private void validateForm(ProductFormDto dto) {
        if (dto.getProductName() == null || dto.getProductName().trim().isEmpty()) {
            throw new IllegalArgumentException("Tên sản phẩm không được để trống.");
        }
        if (dto.getCategoryId() == null) {
            throw new IllegalArgumentException("Vui lòng chọn danh mục sản phẩm.");
        }
        if (dto.getPrice() == null || dto.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Giá sản phẩm không hợp lệ.");
        }
        if (dto.getQuantity() == null || dto.getQuantity() < 1) {
            throw new IllegalArgumentException("Số lượng sản phẩm phải lớn hơn hoặc bằng 1.");
        }
    }

    private void mapDtoToEntity(ProductFormDto dto, Product product) {
        product.setProductName(dto.getProductName().trim());
        product.setCategoryId(dto.getCategoryId());
        product.setTransactionType(dto.getTransactionType() != null ? dto.getTransactionType() : TransactionType.SELL);
        product.setPrice(dto.getPrice());
        if (product.getTransactionType() == TransactionType.RENT) {
            product.setDepositDefault(dto.getDepositDefault() != null ? dto.getDepositDefault() : BigDecimal.ZERO);
        } else {
            product.setDepositDefault(BigDecimal.ZERO);
        }
        product.setQuantity(dto.getQuantity());
        product.setItemCondition(dto.getItemCondition());
        product.setDescription(dto.getDescription());
    }

    private void saveUploadedImages(Product product, List<MultipartFile> files, boolean markFirstPrimary) {
        if (files == null || files.isEmpty()) return;
        try {
            Path dirPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(dirPath)) {
                Files.createDirectories(dirPath);
            }
            int order = product.getImages().size();
            boolean first = markFirstPrimary;
            for (MultipartFile file : files) {
                if (file == null || file.isEmpty()) continue;
                String originalName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "img.jpg";
                String ext = originalName.contains(".") ? originalName.substring(originalName.lastIndexOf('.')) : ".jpg";
                String fileName = UUID.randomUUID() + ext;
                Path targetPath = dirPath.resolve(fileName);
                Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

                ProductImage img = new ProductImage();
                img.setProduct(product);
                img.setImageUrl("/uploads/products/" + fileName);
                img.setIsPrimary(first);
                img.setDisplayOrder(order++);
                product.getImages().add(img);
                first = false;
            }
        } catch (IOException e) {
            throw new RuntimeException("Lỗi lưu hình ảnh sản phẩm: " + e.getMessage(), e);
        }
    }

    private void deletePhysicalFile(String imageUrl) {
        if (imageUrl == null || !imageUrl.startsWith("/uploads/")) return;
        try {
            Path filePath = Paths.get(imageUrl.substring(1));
            Files.deleteIfExists(filePath);
        } catch (IOException ignored) {
        }
    }
}
