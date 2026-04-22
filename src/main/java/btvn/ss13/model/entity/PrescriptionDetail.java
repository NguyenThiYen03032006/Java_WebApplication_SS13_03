package btvn.ss13.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PrescriptionDetail {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "prescription_id")
    private Prescription prescription;
}
/*
Tại sao thiếu CascadeType.ALL gây ra lỗi TransientObjectException?
Lỗi này xảy ra khi bạn cố gắng lưu một đối tượng cha (Prescription) đang tham chiếu đến các đối tượng con (PrescriptionDetail) mà các đối tượng con đó chưa từng được lưu vào cơ sở dữ liệu (đang ở trạng thái Transient - tạm thời).
Mặc định, Hibernate không tự động lưu các đối tượng liên quan nếu không được cấu hình.
Khi có CascadeType.ALL, thao tác lưu (persist/save) trên Prescription sẽ được lan truyền xuống tất cả các PrescriptionDetail trong danh sách.
Nếu thiếu nó, Hibernate sẽ chặn lại vì không thể lưu một bản ghi có khóa ngoại trỏ đến một đối tượng không tồn tại trong DB.
Tại sao nên dùng FetchType.LAZY?
Tối ưu hiệu năng: Một đơn thuốc có thể có rất nhiều chi tiết thuốc. Nếu dùng EAGER, mỗi khi bạn load thông tin đơn thuốc (chỉ để xem ngày, tên bệnh nhân...),
Hibernate sẽ luôn "ép" DB phải trả về cả danh sách chi tiết thuốc, gây tốn bộ nhớ và chậm truy vấn.
Tính linh hoạt: Với LAZY, dữ liệu chi tiết chỉ được tải lên khi bạn thực sự truy cập vào danh sách đó (gọi hàm getDetails()).



Sơ đồ luồng dữ liệu khi thực hiện session.save(prescription)
Khi lệnh này được thực thi, luồng xử lý của Hibernate diễn ra như sau:
Nhận lệnh: Hibernate nhận đối tượng prescription từ ứng dụng.
Kiểm tra Cascade: Hibernate quét qua các field có cấu hình cascade. Nó phát hiện danh sách details cần được xử lý cùng.
Lưu Parent (INSERT Prescription): Hibernate tạo và thực thi lệnh SQL INSERT cho Prescription trước để lấy ID (nếu dùng Identity).
Lan truyền (Cascading): Với mỗi đối tượng PrescriptionDetail trong danh sách:
Hibernate tự động gán ID của Prescription vừa tạo vào trường khóa ngoại của PrescriptionDetail.
Thực thi lệnh SQL INSERT cho từng PrescriptionDetail.
Đồng bộ: Sau khi Transaction kết thúc, toàn bộ dữ liệu được đẩy xuống Database và các đối tượng chuyển từ trạng thái Transient sang Persistent.
 */