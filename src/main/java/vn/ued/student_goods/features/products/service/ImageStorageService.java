package vn.ued.student_goods.features.products.service;

import java.io.IOException;
import java.io.InputStream;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import vn.ued.student_goods.common.BusinessException;
import vn.ued.student_goods.features.products.entity.StoredImage;
import vn.ued.student_goods.features.products.repository.StoredImageRepository;

/** Lưu ảnh sản phẩm trực tiếp trong PostgreSQL (bảng stored_images) và phục vụ qua /media/{id}. */
@Service
public class ImageStorageService {
    public static final long MAX_BYTES = 5L * 1024 * 1024;
    private static final String PREFIX = "/media/";

    private final StoredImageRepository repo;

    public ImageStorageService(StoredImageRepository repo) {
        this.repo = repo;
    }

    /** Kiểm tra dung lượng và định dạng thật của ảnh (dựa trên chữ ký tệp). Trả về phần mở rộng. */
    public String validate(MultipartFile f) {
        if (f.getSize() > MAX_BYTES) throw new BusinessException("Ảnh \"" + f.getOriginalFilename() + "\" vượt quá 5MB.");
        byte[] h = new byte[12];
        int n;
        try (InputStream in = f.getInputStream()) {
            n = in.read(h);
        } catch (IOException e) {
            throw new BusinessException("Không đọc được tệp ảnh đã chọn.");
        }
        if (n >= 3 && (h[0] & 0xFF) == 0xFF && (h[1] & 0xFF) == 0xD8 && (h[2] & 0xFF) == 0xFF) return ".jpg";
        if (n >= 8 && (h[0] & 0xFF) == 0x89 && h[1] == 'P' && h[2] == 'N' && h[3] == 'G') return ".png";
        if (n >= 6 && h[0] == 'G' && h[1] == 'I' && h[2] == 'F' && h[3] == '8') return ".gif";
        if (n >= 12 && h[0] == 'R' && h[1] == 'I' && h[2] == 'F' && h[3] == 'F' && h[8] == 'W' && h[9] == 'E' && h[10] == 'B' && h[11] == 'P') return ".webp";
        throw new BusinessException("Tệp \"" + f.getOriginalFilename() + "\" không phải ảnh hợp lệ (chỉ nhận JPG, PNG, GIF, WEBP).");
    }

    public String save(MultipartFile f) {
        String ext = validate(f);
        StoredImage im = new StoredImage();
        im.setContentType(contentType(ext));
        try {
            im.setData(f.getBytes());
        } catch (IOException e) {
            throw new BusinessException("Không lưu được ảnh, vui lòng thử lại.");
        }
        return PREFIX + repo.save(im).getId();
    }

    private static String contentType(String ext) {
        return switch (ext) {
            case ".png" -> "image/png";
            case ".gif" -> "image/gif";
            case ".webp" -> "image/webp";
            default -> "image/jpeg";
        };
    }

    /** Chỉ xóa ảnh do người dùng tải lên (đường dẫn /media/...); không đụng tới ảnh mẫu trong /images. */
    public void deleteQuietly(String url) {
        if (url == null || !url.startsWith(PREFIX)) return;
        try {
            repo.deleteById(Long.parseLong(url.substring(PREFIX.length())));
        } catch (RuntimeException ignored) {
            // bỏ qua: ảnh không còn tồn tại không ảnh hưởng nghiệp vụ
        }
    }
}
