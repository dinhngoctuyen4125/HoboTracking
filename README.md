# Hobo Tracking

Ứng dụng giúp sinh viên Đại học Bách khoa Hà Nội (HUST) theo dõi kết quả học tập và dự báo học bổng KKHT. Dữ liệu lưu ngay trên máy, dùng được khi không có mạng.

## Tổng quan

| Chức năng | Mô tả |
|---|---|
| Tính GPA | GPA kỳ, CPA, điểm cuối kỳ cần đạt, thử kịch bản xấu |
| Tiến độ môn học | Mức hiểu bài theo chương, bài tập và hạn nộp |
| Điểm rèn luyện | 5 nhóm tiêu chí, hoạt động ngoại khóa, điểm còn thiếu |
| Học bổng | Đối chiếu loại A/B/C, ước lượng xác suất, checklist hồ sơ |

Có hai phiên bản độc lập:

| | Desktop | PWA (điện thoại, trình duyệt) |
|---|---|---|
| Công nghệ | Java 25, JavaFX 25 | HTML, CSS, JavaScript thuần |
| Nơi lưu dữ liệu | SQLite: `~/.hobo_tracking/hobo_tracking.db` | localStorage của trình duyệt |

Hai bản không tự đồng bộ. Để chuyển dữ liệu, xuất file JSON ở bản này rồi nhập vào bản kia; dữ liệu đang có ở bản nhận sẽ bị thay thế.

> Thang điểm, ngưỡng học bổng và cách tính xác suất là **giả định**, không thay thế quy chế chính thức của trường.

## Cấu trúc thư mục

```
├── pom.xml                  # Cấu hình Maven
├── package-app.bat          # Đóng gói bản desktop thành .exe
├── pwa/                     # Phiên bản PWA
│   ├── index.html           # Toàn bộ 5 màn hình
│   ├── sw.js                # Service worker: lưu file để chạy offline
│   ├── manifest.json
│   ├── css/  fonts/  icons/
│   └── js/
│       ├── config.js        # Quy chế: thang điểm, ngưỡng học bổng, nhóm ĐRL
│       ├── model.js         # Dữ liệu mẫu
│       ├── calculation.js   # Tính điểm, xác suất học bổng, nhắc hạn
│       ├── storage.js       # Đọc/ghi localStorage, chuẩn hóa dữ liệu nhập vào
│       ├── controller.js    # Xử lý giao diện
│       └── app.js           # Khởi động, chuyển màn hình
└── src/
    ├── main/java/vn/edu/hust/hobotracking/
    │   ├── Launcher.java    # Điểm khởi chạy
    │   ├── config/          # Quy chế (tương ứng config.js)
    │   ├── model/           # Học kỳ, môn học, hoạt động, học bổng...
    │   ├── service/         # Tính toán, ước lượng xác suất, SQLite, nhắc hạn
    │   ├── controller/      # Mỗi màn hình một controller, và điều hướng
    │   └── util/            # Hộp thoại
    ├── main/resources/      # fxml/, css/, assets/sample_data.json
    └── test/                # java/ (JUnit 5), js/ (test PWA)
```

## Cách chạy

### Bản desktop

Cần JDK 25 trở lên và Maven.

```
mvn javafx:run
```

Với IntelliJ IDEA: mở thư mục dự án, chọn **Reload All Maven Projects**, rồi chạy `Launcher.java`.

Đóng gói thành `.exe` (Windows, đặt `JAVA_HOME` trỏ tới JDK):

```
package-app.bat
```

Kết quả nằm ở `dist\HoboTracking\HoboTracking.exe`.

### Bản PWA

Dùng ngay tại <https://dinhngoctuyen4125.github.io/HoboTracking/> (tự cập nhật khi thư mục `pwa/` được push lên `main`).

Để chạy trên máy:

Cần một máy chủ web tĩnh bất kỳ, ví dụ với Python:

```
python -m http.server 8080 --directory pwa
```

Mở `http://localhost:8080`. Để cài lên điện thoại, mở link ở trên rồi chọn "Thêm vào màn hình chính".

### Chạy test

```
mvn test
node --test src/test/js/pwa.test.mjs
```

## Lưu ý khi sửa code

- Công thức được viết riêng ở hai bản. Sửa `CalculationService.java`, `ProbabilityEstimator.java` hoặc `RegulationsConfig.java` thì sửa cả `calculation.js` và `config.js`.
- Sửa bất kỳ file nào trong `pwa/` thì tăng số phiên bản `CACHE_NAME` trong `sw.js`, nếu không máy đã cài vẫn dùng bản cũ. File mới cần thêm vào danh sách `ASSETS`.
