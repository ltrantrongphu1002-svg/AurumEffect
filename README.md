# AurumEffects Plugin

Plugin Java thay thế cho các file Skript hiệu ứng Aurum trước đây.
Giữ lại: hiệu ứng cánh, vòng tròn dưới chân, vòng tròn quanh tay khi cầm dụng cụ, và hiệu ứng khi đi bộ.
Đã bỏ: hiệu ứng bắn hạt xung quanh khi đánh trúng (on-hit burst).

## Cách build ra file .jar

Máy bạn cần cài sẵn:
- **Java 21** (JDK, không phải chỉ JRE)
- **Maven** (`mvn -version` để kiểm tra đã cài chưa)
- Có kết nối internet (để Maven tải Paper API từ repo PaperMC)

Các bước:
```bash
cd aurum-plugin
mvn clean package
```

Sau khi chạy xong, file jar nằm ở:
```
target/AurumEffects.jar
```

Copy file này vào thư mục `plugins/` trên server, khởi động lại server là xong — **không cần Skript nữa cho phần hiệu ứng này**.

## Nếu chưa cài Maven/Java 21

- Tải Java 21 (Temurin/OpenJDK): https://adoptium.net/
- Tải Maven: https://maven.apache.org/download.cgi
- Hoặc dùng IntelliJ IDEA / Eclipse mở thẳng thư mục này, chúng có sẵn công cụ build Maven tích hợp, chỉ cần bấm nút "Build" / "Package".

## Cấu trúc project

```
aurum-plugin/
├── pom.xml                          # Cấu hình Maven, khai báo Paper API 1.21.4
└── src/main/
    ├── java/com/aurum/effects/
    │   ├── AurumEffects.java        # Class chính, khởi động task + listener
    │   ├── AurumCMD.java            # Hằng số Custom Model Data (8001-8019)
    │   ├── AurumUtil.java           # Hàm phụ trợ đọc CMD, tính vector hướng
    │   ├── EffectsTask.java         # Vòng tròn chân/tay + cánh (chạy mỗi 3 tick)
    │   └── WalkListener.java        # Hiệu ứng khi đi bộ (PlayerMoveEvent)
    └── resources/
        └── plugin.yml
```

## Đổi Custom Model Data nếu cần

Toàn bộ số CMD (8001-8019) nằm gọn trong file `AurumCMD.java` — sửa 1 chỗ này nếu sau này bạn đổi số model.
