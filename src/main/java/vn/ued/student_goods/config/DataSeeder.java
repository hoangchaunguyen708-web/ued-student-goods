package vn.ued.student_goods.config;

import java.time.LocalDate;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import vn.ued.student_goods.features.contracts.entity.RentalContract;
import vn.ued.student_goods.features.contracts.service.ContractService;
import vn.ued.student_goods.features.moderation.service.ModerationService;
import vn.ued.student_goods.features.products.entity.Category;
import vn.ued.student_goods.features.products.entity.Product;
import vn.ued.student_goods.features.products.entity.ProductImage;
import vn.ued.student_goods.features.products.repository.CategoryRepository;
import vn.ued.student_goods.features.products.repository.ProductRepository;
import vn.ued.student_goods.features.purchase.entity.PurchaseOrder;
import vn.ued.student_goods.features.purchase.service.PurchaseService;
import vn.ued.student_goods.features.rental.service.RentalService;
import vn.ued.student_goods.features.support.service.SupportService;
import vn.ued.student_goods.features.users.entity.AppUser;
import vn.ued.student_goods.features.users.entity.Role;
import vn.ued.student_goods.features.users.repository.RoleRepository;
import vn.ued.student_goods.features.users.repository.UserRepository;
import vn.ued.student_goods.features.users.service.UserService;

/** Nạp vai trò, danh mục và (khi CSDL còn trống) dữ liệu mẫu giống bản prototype HTML. */
@Component
public class DataSeeder implements CommandLineRunner {
    private final RoleRepository roles;
    private final CategoryRepository categories;
    private final UserRepository users;
    private final UserService userService;
    private final ProductRepository products;
    private final ModerationService moderation;
    private final PurchaseService purchases;
    private final RentalService rentals;
    private final ContractService contracts;
    private final SupportService supports;

    public DataSeeder(RoleRepository roles, CategoryRepository categories, UserRepository users, UserService userService,
                      ProductRepository products, ModerationService moderation, PurchaseService purchases,
                      RentalService rentals, ContractService contracts, SupportService supports) {
        this.roles = roles;
        this.categories = categories;
        this.users = users;
        this.userService = userService;
        this.products = products;
        this.moderation = moderation;
        this.purchases = purchases;
        this.rentals = rentals;
        this.contracts = contracts;
        this.supports = supports;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedRoles();
        seedCategories();
        if (users.count() > 0) return;

        AppUser minhAnh = userService.create("Nguyễn Minh Anh", "3150123045", "Khoa Tin học - ĐH Sư phạm", "minhanh@ued.udn.vn", "123456", "STUDENT");
        AppUser hoang = userService.create("Trần Hoàng", "3150123088", "Khoa Toán - ĐH Sư phạm", "hoang@ued.udn.vn", "123456", "STUDENT");
        AppUser phuong = userService.create("Lê Phương", "3150123102", "Khoa Ngữ văn - ĐH Sư phạm", "phuong@ued.udn.vn", "123456", "STUDENT");
        AppUser staff = userService.create("Phạm Thu Hà", "NV-UED-012", "Tổ Kiểm duyệt & Hỗ trợ Sinh viên", "staff@ued.udn.vn", "123456", "STAFF");
        userService.create("Quản trị viên UED", "QT-UED-001", "Phòng Công tác Sinh viên & Chuyển đổi số", "admin@ued.udn.vn", "123456", "ADMIN");
        minhAnh.setPhone("0905112345");
        hoang.setPhone("0935678910");
        phuong.setPhone("0914222888");
        staff.setPhone("02363841500");
        users.saveAll(List.of(minhAnh, hoang, phuong, staff));

        Product book = product(minhAnh, "Sách & tài liệu", "SELL", "Giáo trình Tâm lý học Đại cương (NXB ĐHSP)", 45000, 0, 3, "Mới 95%",
                "Sách bản in mới, không rách gáy, có highlight nhẹ các ý chính phục vụ ôn thi.", "book");
        Product casio = product(hoang, "Dụng cụ học tập", "RENT", "Máy tính khoa học Casio fx-580VN X", 15000, 250000, 2, "Còn tốt",
                "Hàng chính hãng có tem Bitex, pin mới thay, cho thuê theo ngày thi hoặc làm đồ án.", "casio");
        Product laptop = product(hoang, "Điện tử", "RENT", "Laptop Dell Inspiron 15 (Core i5 / RAM 16GB)", 80000, 1500000, 1, "Còn tốt",
                "Cài sẵn Office, SPSS, Python. Pin dùng liên tục 4 tiếng, kèm sạc zin và túi chống sốc.", "laptop");
        Product bag = product(phuong, "Đồ dùng cá nhân", "SELL", "Balo Laptop UED chống thấm nước 15.6 inch", 110000, 0, 2, "Mới 95%",
                "Ngăn chống sốc dày dặn, khóa kéo mượt, vừa vặn laptop 15.6 inch và giáo trình.", "backpack");
        Product tablet = product(minhAnh, "Điện tử", "RENT", "Máy tính bảng iPad Gen 9 + Bút Stylus ghi chú", 65000, 1000000, 1, "Mới 95%",
                "Đã cài sẵn GoodNotes, phù hợp vẽ sơ đồ tư duy, đọc tài liệu PDF và thuyết trình.", "tablet");
        product(phuong, "Dụng cụ học tập", "SELL", "Bộ dụng cụ vẽ kỹ thuật & màu nước 24 màu", 55000, 0, 2, "Còn tốt",
                "Gồm bảng pha màu, bộ cọ 6 cây, thước eke và hộp màu nước còn 90%.", "artkit");
        product(hoang, "Điện tử", "RENT", "Tai nghe chống ồn học tập Sony WH-CH520", 20000, 300000, 2, "Mới 95%",
                "Pin 50 giờ, đệm tai êm ái, thích hợp ngồi thư viện tự học hoặc nghe giảng online.", "headphone");
        Product sport = product(phuong, "Đồ thể thao", "RENT", "Vợt cầu lông Yonex & ống cầu tập thể chất", 25000, 300000, 3, "Còn tốt",
                "Cước căng đều, tay cầm quấn mới, phục vụ môn Giáo dục thể chất và giao lưu CLB.", "sport");

        // Hai tin cuối (art kit, headphone) giữ trạng thái chờ duyệt để nhân viên thử kiểm duyệt.
        for (Product p : List.of(book, casio, laptop, bag, tablet, sport)) moderation.approve(staff, p.getProductId());

        purchases.createBuy(hoang, book.getProductId(), 1, "Mình cần giáo trình để ôn thi cuối kỳ.");
        PurchaseOrder bagOrder = purchases.createBuy(minhAnh, bag.getProductId(), 1, null);
        purchases.confirm(bagOrder.getOrderCode(), phuong);

        LocalDate today = LocalDate.now();
        rentals.createRent(minhAnh, casio.getProductId(), 1, today.plusDays(1), today.plusDays(3), 250000,
                "Sảnh Thư viện ĐH Sư phạm - 459 Tôn Đức Thắng", "Dùng cho kỳ thi giữa kỳ.");
        PurchaseOrder lap = rentals.createRent(minhAnh, laptop.getProductId(), 1, today, today.plusDays(4), 1500000,
                "Thư viện Trường ĐH Sư phạm - ĐH Đà Nẵng (459 Tôn Đức Thắng)", "Làm đồ án môn Lập trình web.");
        RentalContract c = rentals.confirm(lap.getOrderCode(), hoang);
        contracts.sign(c.getContractCode(), minhAnh, null);
        rentals.handover(lap.getOrderCode(), hoang, "Đã kiểm tra màn hình, sạc và túi chống sốc.");

        supports.create(minhAnh, "Tranh chấp bàn giao / hoàn cọc", "Đơn thuê " + lap.getOrderCode(),
                "Nhờ hỗ trợ kiểm tra khung giờ mở cửa khu tự học thư viện để bàn giao laptop và đối chiếu biên bản nhận đồ.");
        supports.handle(staff, "PH001", "PROCESSING",
                "Đã liên hệ bộ phận trực thư viện xác nhận mở cửa đến 21h00; đang xác nhận lại lịch hẹn với hai bên.", null);
        supports.create(hoang, "Vấn đề sản phẩm đăng bán", "Tin đăng #" + bag.getProductId(),
                "Đề nghị kiểm tra lại mô tả tình trạng khóa kéo của sản phẩm để đảm bảo minh bạch cho người mua.");
        supports.create(phuong, "Hỗ trợ hợp đồng thuê", c.getContractCode(),
                "Hỏi cách xuất bản sao hợp đồng điện tử có đầy đủ thông tin ký xác nhận để lưu hồ sơ.");
        supports.handle(staff, "PH003", "RESOLVED",
                "Đã hướng dẫn mở mục Hợp đồng thuê, bấm \"In / Xuất PDF hợp đồng\" để lưu tệp.", null);
        supports.create(minhAnh, "Báo cáo tin đăng hoặc người dùng vi phạm", "Tin đăng #" + (tablet.getProductId() + 2),
                "Đề nghị kiểm tra thêm hình ảnh chụp thực tế phần đệm tai nghe để người thuê dễ đối chiếu trước khi nhận đồ.");
    }

    private void seedRoles() {
        role("STUDENT", "Sinh viên", "Tài khoản sinh viên sử dụng hệ thống mua, bán và thuê đồ dùng");
        role("STAFF", "Nhân viên quản lý", "Kiểm duyệt tin đăng và xử lý hỗ trợ, báo cáo");
        role("ADMIN", "Quản trị viên", "Quản lý tài khoản và giám sát toàn bộ hệ thống");
    }

    private void role(String code, String name, String desc) {
        if (roles.findByRoleCode(code).isPresent()) return;
        Role r = new Role();
        r.setRoleCode(code);
        r.setRoleName(name);
        r.setDescription(desc);
        roles.save(r);
    }

    private void seedCategories() {
        cat("Sách & tài liệu", "Giáo trình, sách tham khảo và tài liệu học tập");
        cat("Dụng cụ học tập", "Máy tính cầm tay, dụng cụ học tập và đồ dùng học tập");
        cat("Điện tử", "Laptop, máy tính bảng, tai nghe và thiết bị điện tử");
        cat("Đồ dùng cá nhân", "Balo, túi xách và các đồ dùng cá nhân khác");
        cat("Đồ thể thao", "Dụng cụ và thiết bị thể thao");
    }

    private void cat(String name, String desc) {
        if (categories.findByCategoryName(name).isPresent()) return;
        Category c = new Category();
        c.setCategoryName(name);
        c.setDescription(desc);
        categories.save(c);
    }

    private Product product(AppUser owner, String category, String type, String name, long price, long deposit,
                            int qty, String condition, String desc, String image) {
        Product p = new Product();
        p.setOwner(owner);
        p.setCategory(categories.findByCategoryName(category).orElseThrow());
        p.setTransactionType(type);
        p.setProductName(name);
        p.setPrice(price);
        p.setDepositDefault(deposit);
        p.setQuantity(qty);
        p.setItemCondition(condition);
        p.setDescription(desc);
        p.setProductStatus("PENDING");
        ProductImage im = new ProductImage();
        im.setProduct(p);
        im.setImageUrl("/images/seed/" + image + ".svg");
        im.setCover(true);
        p.getImages().add(im);
        return products.save(p);
    }
}
