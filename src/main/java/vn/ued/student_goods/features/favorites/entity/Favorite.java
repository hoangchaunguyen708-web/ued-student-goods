package vn.ued.student_goods.features.favorites.entity;

import jakarta.persistence.*;
import java.time.Instant;
import vn.ued.student_goods.features.products.entity.Product;
import vn.ued.student_goods.features.users.entity.AppUser;

@Entity
@Table(name = "user_favorites", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "product_id"}))
public class Favorite {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "favorite_id")
    private Long favoriteId;
    @ManyToOne(optional = false) @JoinColumn(name = "user_id")
    private AppUser user;
    @ManyToOne(optional = false) @JoinColumn(name = "product_id")
    private Product product;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();
    public Long getFavoriteId(){ return favoriteId; }
    public AppUser getUser(){ return user; }
    public void setUser(AppUser user){ this.user=user; }
    public Product getProduct(){ return product; }
    public void setProduct(Product product){ this.product=product; }
    public Instant getCreatedAt(){ return createdAt; }
}
