package vn.ued.student_goods.features.products.controller;

import java.util.concurrent.TimeUnit;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import vn.ued.student_goods.features.products.repository.StoredImageRepository;

/** Trả ảnh đã lưu trong CSDL qua đường dẫn /media/{id}. */
@RestController
public class MediaController {
    private final StoredImageRepository images;

    public MediaController(StoredImageRepository images) {
        this.images = images;
    }

    @GetMapping("/media/{id}")
    public ResponseEntity<byte[]> get(@PathVariable Long id) {
        return images.findById(id)
                .map(im -> ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(im.getContentType()))
                        .cacheControl(CacheControl.maxAge(7, TimeUnit.DAYS).cachePublic())
                        .body(im.getData()))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
