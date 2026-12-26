# Tiến độ (Minecraft 1.21.11)

## Trạng thái
- Lõi thuần Java (42 trái, Energy, Cooldown, Mastery): đã biên dịch và kiểm thử.
- Phần Fabric (vật phẩm, ăn trái, lưu dữ liệu, packet, lệnh, phím, HUD): đã viết, **CHƯA biên dịch, CHƯA chạy** vì máy tạo mã không truy cập được Maven Fabric và máy chủ Mojang.
- Giai đoạn 1: chưa hoàn thành cho đến khi build và thử trong game.

## Còn thiếu / cần kiểm tra
- 42 model khối 3D và texture riêng: đã tạo, chưa kiểm tra trong game (xem models-preview.png).
- Model đã dựng lại mịn hơn (voxel 0,5, dáng riêng từng trái, cuống xoắn; tới khoảng 1000 khối mỗi model; vẽ bằng tools/gen_models.py); hiệu ứng có thêm vòng phép và chớp kết. Chưa kiểm tra FPS hay hiển thị trong game.
- Mỗi trái có màu và kiểu hiệu ứng thi triển riêng bằng particle dust; 5 kỹ năng của một trái dùng cùng kiểu, khác kích thước.
- Lửa và Gai: 5 kỹ năng và 1 nội tại đã viết, chưa build; dùng particle và âm thanh vanilla tạm thời; chiêu tức thời, chưa có đạn bay, tụ lực, cảnh báo.
- 40 trái còn lại: 5 kỹ năng và 1 nội tại mỗi trái, ghép từ thành phần dùng chung (core/Kits.java), đơn giản hơn thiết kế gốc: chưa có biến hình, bay tự do, phân thân, triệu hồi, tường/pháo đài, cổng đôi, phản đòn, tài nguyên phụ; nội tại chỉ là hiệu ứng buff. Chưa có Awakening, animation, VFX và âm thanh riêng.
- Mastery XP: chỉ khi chiêu kết liễu quái thù địch (cháy kết liễu chưa được tính).
- Phím F có thể xung đột với đổi tay phụ; cần thử và xử lý.
- Lệnh give/awaken/summonboss/testmode chưa có (lấy trái bằng `/give @s dondevilfruits:flame`).
- Config, GeckoLib (cần xác minh bản cho 1.21.11 trước khi thêm), giai đoạn 2–7: chưa làm.
- Độ hiếm từng trái là đề xuất, có thể chỉnh.

## 42 trái
| Trái | Nhóm | Độ hiếm | Item | Model | Texture | Kỹ năng | Test game |
|---|---|---|---|---|---|---|---|
| Phản Lực | NATURAL | COMMON | đăng ký (chưa build) | ✓ (chưa test game) | ✓ (chưa test game) | 5/5 bản rút gọn (chưa build) | ✗ |
| Xoáy | NATURAL | COMMON | đăng ký (chưa build) | ✓ (chưa test game) | ✓ (chưa test game) | 5/5 bản rút gọn (chưa build) | ✗ |
| Lưỡi Đao | NATURAL | COMMON | đăng ký (chưa build) | ✓ (chưa test game) | ✓ (chưa test game) | 5/5 bản rút gọn (chưa build) | ✗ |
| Lò Xo | NATURAL | COMMON | đăng ký (chưa build) | ✓ (chưa test game) | ✓ (chưa test game) | 5/5 bản rút gọn (chưa build) | ✗ |
| Bộc Phá | NATURAL | COMMON | đăng ký (chưa build) | ✓ (chưa test game) | ✓ (chưa test game) | 5/5 bản rút gọn (chưa build) | ✗ |
| Gai | NATURAL | COMMON | đăng ký (chưa build) | ✓ (chưa test game) | ✓ (chưa test game) | 5/5 (chưa build) | ✗ |
| Tinh Thể | NATURAL | UNCOMMON | đăng ký (chưa build) | ✓ (chưa test game) | ✓ (chưa test game) | 5/5 bản rút gọn (chưa build) | ✗ |
| Cao Su | NATURAL | RARE | đăng ký (chưa build) | ✓ (chưa test game) | ✓ (chưa test game) | 5/5 bản rút gọn (chưa build) | ✗ |
| Linh Hồn Lang Thang | NATURAL | RARE | đăng ký (chưa build) | ✓ (chưa test game) | ✓ (chưa test game) | 5/5 bản rút gọn (chưa build) | ✗ |
| Chấn Động | NATURAL | LEGENDARY | đăng ký (chưa build) | ✓ (chưa test game) | ✓ (chưa test game) | 5/5 bản rút gọn (chưa build) | ✗ |
| Cảm Xúc | NATURAL | LEGENDARY | đăng ký (chưa build) | ✓ (chưa test game) | ✓ (chưa test game) | 5/5 bản rút gọn (chưa build) | ✗ |
| Kiến Tạo | NATURAL | LEGENDARY | đăng ký (chưa build) | ✓ (chưa test game) | ✓ (chưa test game) | 5/5 bản rút gọn (chưa build) | ✗ |
| Tơ | NATURAL | LEGENDARY | đăng ký (chưa build) | ✓ (chưa test game) | ✓ (chưa test game) | 5/5 bản rút gọn (chưa build) | ✗ |
| Âm Thanh | NATURAL | LEGENDARY | đăng ký (chưa build) | ✓ (chưa test game) | ✓ (chưa test game) | 5/5 bản rút gọn (chưa build) | ✗ |
| Không Gian | NATURAL | LEGENDARY | đăng ký (chưa build) | ✓ (chưa test game) | ✓ (chưa test game) | 5/5 bản rút gọn (chưa build) | ✗ |
| Xung Lực | NATURAL | LEGENDARY | đăng ký (chưa build) | ✓ (chưa test game) | ✓ (chưa test game) | 5/5 bản rút gọn (chưa build) | ✗ |
| Trọng Lực | NATURAL | MYTHICAL | đăng ký (chưa build) | ✓ (chưa test game) | ✓ (chưa test game) | 5/5 bản rút gọn (chưa build) | ✗ |
| Bóng Ma | NATURAL | MYTHICAL | đăng ký (chưa build) | ✓ (chưa test game) | ✓ (chưa test game) | 5/5 bản rút gọn (chưa build) | ✗ |
| Độc | NATURAL | MYTHICAL | đăng ký (chưa build) | ✓ (chưa test game) | ✓ (chưa test game) | 5/5 bản rút gọn (chưa build) | ✗ |
| Tâm Linh | NATURAL | MYTHICAL | đăng ký (chưa build) | ✓ (chưa test game) | ✓ (chưa test game) | 5/5 bản rút gọn (chưa build) | ✗ |
| Từ Tính | NATURAL | LEGENDARY | đăng ký (chưa build) | ✓ (chưa test game) | ✓ (chưa test game) | 5/5 bản rút gọn (chưa build) | ✗ |
| Miền Kiểm Soát | NATURAL | MYTHICAL | đăng ký (chưa build) | ✓ (chưa test game) | ✓ (chưa test game) | 5/5 bản rút gọn (chưa build) | ✗ |
| Khói | ELEMENTAL | COMMON | đăng ký (chưa build) | ✓ (chưa test game) | ✓ (chưa test game) | 5/5 bản rút gọn (chưa build) | ✗ |
| Lửa | ELEMENTAL | UNCOMMON | đăng ký (chưa build) | ✓ (chưa test game) | ✓ (chưa test game) | 5/5 (chưa build) | ✗ |
| Băng | ELEMENTAL | UNCOMMON | đăng ký (chưa build) | ✓ (chưa test game) | ✓ (chưa test game) | 5/5 bản rút gọn (chưa build) | ✗ |
| Cát | ELEMENTAL | UNCOMMON | đăng ký (chưa build) | ✓ (chưa test game) | ✓ (chưa test game) | 5/5 bản rút gọn (chưa build) | ✗ |
| Hắc Ám | ELEMENTAL | UNCOMMON | đăng ký (chưa build) | ✓ (chưa test game) | ✓ (chưa test game) | 5/5 bản rút gọn (chưa build) | ✗ |
| Ánh Sáng | ELEMENTAL | RARE | đăng ký (chưa build) | ✓ (chưa test game) | ✓ (chưa test game) | 5/5 bản rút gọn (chưa build) | ✗ |
| Dung Nham | ELEMENTAL | RARE | đăng ký (chưa build) | ✓ (chưa test game) | ✓ (chưa test game) | 5/5 bản rút gọn (chưa build) | ✗ |
| Sấm Sét | ELEMENTAL | LEGENDARY | đăng ký (chưa build) | ✓ (chưa test game) | ✓ (chưa test game) | 5/5 bản rút gọn (chưa build) | ✗ |
| Bão Tuyết | ELEMENTAL | LEGENDARY | đăng ký (chưa build) | ✓ (chưa test game) | ✓ (chưa test game) | 5/5 bản rút gọn (chưa build) | ✗ |
| Bột Dẻo | ELEMENTAL | MYTHICAL | đăng ký (chưa build) | ✓ (chưa test game) | ✓ (chưa test game) | 5/5 bản rút gọn (chưa build) | ✗ |
| Khí | ELEMENTAL | MYTHICAL | đăng ký (chưa build) | ✓ (chưa test game) | ✓ (chưa test game) | 5/5 bản rút gọn (chưa build) | ✗ |
| Đại Bàng | BEAST | UNCOMMON | đăng ký (chưa build) | ✓ (chưa test game) | ✓ (chưa test game) | 5/5 bản rút gọn (chưa build) | ✗ |
| Cự Nhân Hoàng Kim | BEAST | RARE | đăng ký (chưa build) | ✓ (chưa test game) | ✓ (chưa test game) | 5/5 bản rút gọn (chưa build) | ✗ |
| Phượng Hoàng | BEAST | RARE | đăng ký (chưa build) | ✓ (chưa test game) | ✓ (chưa test game) | 5/5 bản rút gọn (chưa build) | ✗ |
| Voi Ma Mút | BEAST | LEGENDARY | đăng ký (chưa build) | ✓ (chưa test game) | ✓ (chưa test game) | 5/5 bản rút gọn (chưa build) | ✗ |
| Khủng Long Bạo Chúa | BEAST | MYTHICAL | đăng ký (chưa build) | ✓ (chưa test game) | ✓ (chưa test game) | 5/5 bản rút gọn (chưa build) | ✗ |
| Mãnh Hổ | BEAST | MYTHICAL | đăng ký (chưa build) | ✓ (chưa test game) | ✓ (chưa test game) | 5/5 bản rút gọn (chưa build) | ✗ |
| Người Tuyết | BEAST | MYTHICAL | đăng ký (chưa build) | ✓ (chưa test game) | ✓ (chưa test game) | 5/5 bản rút gọn (chưa build) | ✗ |
| Hồ Ly | BEAST | MYTHICAL | đăng ký (chưa build) | ✓ (chưa test game) | ✓ (chưa test game) | 5/5 bản rút gọn (chưa build) | ✗ |
| Rồng | BEAST | MYTHICAL | đăng ký (chưa build) | ✓ (chưa test game) | ✓ (chưa test game) | 5/5 bản rút gọn (chưa build) | ✗ |

Mastery riêng nội dung, Awakening, Animation, VFX, Sound, đồng bộ Multiplayer theo trái: chưa làm cho cả 42 trái (Passive ở mức tạm).
