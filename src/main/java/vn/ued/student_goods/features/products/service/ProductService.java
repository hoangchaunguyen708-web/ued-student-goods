package vn.ued.student_goods.features.products.service;

import org.springframework.web.multipart.MultipartFile;
import vn.ued.student_goods.features.products.dto.ProductFilterDto;
import vn.ued.student_goods.features.products.dto.ProductFormDto;
import vn.ued.student_goods.features.products.entity.Product;

import java.util.List;
import java.util.Map;

public interface ProductService {
    List<Product> getPublicProducts(ProductFilterDto filter);
    Product getProductDetail(Long productId);
    List<Product> getProductsByOwner(Long ownerId);
    Product createProduct(ProductFormDto dto, List<MultipartFile> files, Long ownerId);
    Product updateProduct(Long productId, ProductFormDto dto, List<MultipartFile> newFiles, Long ownerId);
    void toggleHideProduct(Long productId, Long ownerId);
    void deleteProduct(Long productId, Long ownerId);
    void deleteProductImage(Long productId, Long imageId, Long ownerId);
    void setPrimaryImage(Long productId, Long imageId, Long ownerId);

    Map<Long, String> getCategoryMap();
    String getCategoryName(Long categoryId);
    Map<String, String> getOwnerInfo(Long ownerId);
}