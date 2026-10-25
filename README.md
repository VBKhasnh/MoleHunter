# MoleHunter — Trò chơi đập chuột trên Android

> Đồ án môn **Lập trình di động** · Android (Java + XML) · Chơi offline · Lưu thành tích bằng Room Database (SQLite)

## 1. Giới thiệu

**MoleHunter** là trò chơi đập chuột (*Whack-a-Mole*) trên Android. Người chơi chọn độ khó, đập các loại chuột xuất hiện ngẫu nhiên trên bàn 3 × 3 trong **60 giây**, tích lũy điểm và combo. Sau mỗi trận, ứng dụng hiển thị kết quả và lưu thành tích để phục vụ thống kê cá nhân và bảng xếp hạng.

Ứng dụng **không cần tài khoản, máy chủ hay Internet khi chơi**. Toàn bộ lịch sử trận đấu được lưu trên chính thiết bị Android bằng **Room Database**, dựa trên SQLite.

## 2. Các chức năng

| Màn hình / thành phần | Mô tả |
| --- | --- |
| **Trang chủ** | Điều hướng đến Bắt đầu chơi, Bảng xếp hạng, Hồ sơ và Cài đặt. |
| **Chọn cấp độ** | Easy / Medium / Hard, điều chỉnh tốc độ xuất hiện và thời gian hiển thị chuột. |
| **Trò chơi** | 9 vị trí (3 × 3), đếm ngược 60 giây, tính điểm, combo và tạm dừng/tiếp tục. |
| **Loại chuột** | Chuột thường **+10**, chuột thưởng **+30**, chuột nguy hiểm **−20** (điểm không thấp hơn 0). |
| **Hiệu ứng** | Chuột xuất hiện/biến mất, hiệu ứng cộng/trừ điểm, âm thanh; rung tùy cấu hình và khả năng thiết bị. |
| **Kết quả** | Hiển thị điểm, lượt đập trúng/trượt, độ chính xác, combo cao nhất và mức đánh giá sao; Chơi lại / Trang chủ. |
| **Hồ sơ** | Tổng số trận, điểm cao nhất, điểm trung bình, độ chính xác trung bình và lịch sử trận đã hoàn thành. |
| **Bảng xếp hạng** | Top 10 trận điểm cao nhất; lọc Tất cả, Easy, Medium, Hard. Đây là **bảng xếp hạng cục bộ**, không phải xếp hạng trực tuyến giữa các thành viên. |
| **Cài đặt** | Bật/tắt âm thanh, tùy chọn rung; cài đặt được lưu cục bộ. |
| **Dữ liệu offline** | Mỗi trận hoàn thành được lưu vào SQLite qua Room; dữ liệu được dùng lại ở Hồ sơ và Bảng xếp hạng. |

### Quy tắc các cấp độ

| Cấp độ | Khoảng cách giữa các lần xuất hiện | Thời gian chuột hiển thị | Thời lượng trận |
| --- | ---: | ---: | ---: |
| Easy | 1.300 ms | 1.050 ms | 60 giây |
| Medium | 1.000 ms | 800 ms | 60 giây |
| Hard | 750 ms | 600 ms | 60 giây |

**Lưu ý:** Các thông số và luật chơi trên được mô tả theo mã nguồn đã triển khai trong dự án; khi có thay đổi gameplay cần cập nhật README tương ứng.

## 3. Công nghệ và yêu cầu môi trường

| Thành phần | Thông tin |
| --- | --- |
| IDE | Android Studio, phiên bản có thể mở và đồng bộ cấu hình Gradle của project |
| Ngôn ngữ | **Java** cho logic, **XML** cho giao diện |
| Package / Application ID | `com.example.molehunter` |
| `minSdk` | **26** — Android 8.0 trở lên |
| `compileSdk` / `targetSdk` | **37** theo `app/build.gradle.kts` của dự án |
| Java source/target compatibility | **Java 11** |
| Thư viện giao diện | AndroidX, Material Components, ConstraintLayout, CardView |
| Lưu trữ | Room Database (SQLite), SharedPreferences cho cài đặt |
| Build | **Gradle Wrapper** đi kèm repository |
| Thiết bị thử nghiệm | Android Emulator, Genymotion hoặc điện thoại Android thật (API 26+) |

> **Java 11 trong `compileOptions` không đồng nghĩa JDK dùng để chạy Gradle nhất thiết là 11.** Nên chọn **Gradle JDK / Embedded JDK** phù hợp với Android Gradle Plugin mà Android Studio đề xuất. Lần mở đầu tiên cần Internet để tải SDK và dependencies; sau khi cài đặt, game chơi offline.

## 4. Tải mã nguồn từ GitHub

Repository: **`https://github.com/VBKhasnh/MoleHunter`**

**Quan trọng:** Nếu repository ở chế độ **Private**, thành viên cần được chủ repository mời làm collaborator, chấp nhận lời mời và đăng nhập đúng tài khoản GitHub.

### Cách A — Clone bằng Android Studio (khuyến nghị)

1. Mở **Android Studio**.
2. Ở màn hình chào, chọn **Get from VCS**; nếu đã mở project khác: **File → New → Project from Version Control**.
3. Chọn Git và dán URL:

   ```text
   https://github.com/VBKhasnh/MoleHunter.git
   ```

4. Chọn thư mục trên máy để lưu bản sao và nhấn **Clone**.
5. Android Studio mở project. Nếu cần, chọn **Trust Project** đối với mã nguồn từ repository của nhóm.
6. **Mở thư mục gốc `MoleHunter`** (có `settings.gradle.kts`), **không chỉ mở riêng `app`**.

### Cách B — Clone bằng Terminal

```powershell
git clone https://github.com/VBKhasnh/MoleHunter.git
cd MoleHunter
```

Sau đó vào Android Studio → **File → Open** → chọn thư mục `MoleHunter`.

> Không cần `git init` đối với máy thành viên sau khi đã `git clone`.

## 5. Thiết lập lần đầu và chạy ứng dụng

### 5.1. Đồng bộ project

1. Đợi Android Studio chạy **Gradle Sync**; nhấn **Sync Now** nếu được yêu cầu.
2. Nếu báo thiếu Android SDK Platform 37, vào **Tools → SDK Manager** để cài.
3. Kiểm tra **Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK**; sử dụng JDK tương thích được Android Studio đề xuất.
4. Nếu thiếu `local.properties`, để Android Studio xác định Android SDK và tự tạo file này. **Không cần xin file `local.properties` từ máy trưởng nhóm** vì đường dẫn SDK mỗi máy khác nhau.
5. Chờ dependencies (bao gồm AndroidX, Material, Room) tải xong.

### 5.2. Chọn thiết bị

**Android Emulator:** **Tools → Device Manager → Create Virtual Device**, chọn thiết bị và bản Android API 26 trở lên, khởi động máy ảo.

**Genymotion:** Khởi động thiết bị Android trong Genymotion; xác nhận Android Studio thấy thiết bị trong danh sách thiết bị chạy (ADB). Nếu không thấy, kiểm tra cấu hình ADB/Android SDK của Genymotion.

**Điện thoại thật:** Bật **Developer options → USB debugging**, kết nối qua USB và xác nhận lời nhắc cấp quyền gỡ lỗi.

### 5.3. Build và Run

1. Trên thanh công cụ Android Studio, chọn cấu hình **`app`**.
2. Chọn máy ảo/điện thoại.
3. Chọn **Build → Make Project** (Windows: **Ctrl + F9**) để kiểm tra biên dịch.
4. Nhấn **Run ▶** để cài và khởi chạy MoleHunter.

**Cách build APK debug bằng Terminal trong thư mục gốc:**

```powershell
.\gradlew.bat assembleDebug
```

APK debug sau build thường ở:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Chỉ nên dùng bản APK debug để chạy thử nội bộ, không xem đây là APK phát hành cuối cùng.

## 6. Hướng dẫn chạy thử và kiểm tra chức năng

Lần đầu mở app, Hồ sơ và Bảng xếp hạng có thể trống vì **thiết bị chưa có trận đấu nào**. Đó là hành vi bình thường.

| STT | Thao tác | Kết quả mong đợi |
| ---: | --- | --- |
| 1 | Mở app → **BẮT ĐẦU CHƠI** | Hiển thị Easy / Medium / Hard. |
| 2 | Chọn **Easy** | Mở bàn chơi 3 × 3, đồng hồ bắt đầu từ 60 giây. |
| 3 | Đập chuột thường, thưởng, nguy hiểm | Điểm thay đổi theo từng loại; combo, hiệu ứng hiển thị tương ứng. |
| 4 | Nhấn **TẠM DỪNG**, sau đó **TIẾP TỤC** | Trò chơi tạm dừng rồi hoạt động trở lại. |
| 5 | Chơi hết 60 giây | Mở màn hình kết quả; hiện điểm, trúng/trượt, độ chính xác, combo, sao. |
| 6 | Nhấn **CHƠI LẠI** | Bắt đầu trận mới ở cấp độ vừa chọn. |
| 7 | Quay về **TRANG CHỦ → HỒ SƠ** | Xuất hiện trận vừa hoàn thành trong lịch sử; thống kê được cập nhật. |
| 8 | Vào **BẢNG XẾP HẠNG** | Có điểm trong Top 10; bộ lọc Easy / Medium / Hard hoạt động. |
| 9 | Vào **CÀI ĐẶT**, bật/tắt âm thanh | Âm thanh thay đổi theo công tắc; kiểm tra âm lượng media của thiết bị. |
| 10 | Đóng hẳn app rồi mở lại | Lịch sử và thành tích đã lưu vẫn còn. |

**Để kiểm tra đầy đủ bộ lọc**, nên chơi ít nhất một trận ở mỗi cấp độ.

## 7. Cấu trúc thư mục dự án

```text
MoleHunter/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/molehunter/
│   │   │   ├── MainActivity.java          # Trang chủ và điều hướng
│   │   │   ├── LevelSelectActivity.java   # Chọn cấp độ
│   │   │   ├── GameActivity.java          # Gameplay, điểm, thời gian, hiệu ứng
│   │   │   ├── ResultActivity.java        # Kết quả và ghi lịch sử trận
│   │   │   ├── ProfileActivity.java       # Thống kê, lịch sử trận đấu
│   │   │   ├── LeaderboardActivity.java   # Top 10 và lọc cấp độ
│   │   │   ├── SettingsActivity.java      # Cài đặt âm thanh / rung
│   │   │   ├── GameRecord.java            # Entity: một bản ghi trận đấu
│   │   │   ├── GameRecordDao.java         # DAO: các câu truy vấn dữ liệu
│   │   │   └── AppDatabase.java           # Room Database / Singleton
│   │   ├── res/
│   │   │   ├── layout/                    # Giao diện activity_*.xml
│   │   │   ├── drawable/                  # Background và các hình vẽ
│   │   │   ├── drawable-nodpi/            # Ảnh đồ họa không scale theo DPI
│   │   │   ├── raw/                       # Âm thanh .wav
│   │   │   └── values/                    # Màu sắc, themes, strings
│   │   └── AndroidManifest.xml           # Đăng ký các Activity
│   └── build.gradle.kts                  # Cấu hình module app
├── gradle/                                # Gradle Wrapper và version catalog
├── gradlew / gradlew.bat                  # Script build bằng Gradle Wrapper
├── build.gradle.kts                       # Cấu hình build cấp project
├── settings.gradle.kts                    # Khai báo module / repository
├── gradle.properties
├── .gitignore                              # File không đưa lên GitHub
└── README.md                               # Tài liệu này
```

*Lưu ý: Một số thư mục resource có thể được Android Studio gộp theo cách hiển thị; hãy xem chế độ **Project** nếu cần tìm đúng đường dẫn vật lý.*

## 8. Kiến trúc và luồng dữ liệu

### 8.1. Điều hướng

```text
MainActivity
├── LevelSelectActivity ──> GameActivity ──> ResultActivity
│                                            ├── Chơi lại → GameActivity
│                                            └── Trang chủ → MainActivity
├── ProfileActivity
├── LeaderboardActivity
└── SettingsActivity
```

### 8.2. Lưu kết quả trận đấu

```text
GameActivity (điểm, lượt trúng/trượt, combo, cấp độ)
    │ Intent Extra
    ▼
ResultActivity (tính accuracy, đánh giá sao)
    │ Tạo GameRecord; chạy ghi dữ liệu trên luồng nền
    ▼
GameRecordDao.insert(...)
    ▼
AppDatabase (Room / SQLite)
    ├── ProfileActivity: đọc lịch sử và thống kê
    └── LeaderboardActivity: truy vấn Top 10 / lọc cấp độ
```

**Phân chia trách nhiệm:**

- **Activity** chịu trách nhiệm giao diện, tương tác và điều hướng.
- **`GameRecord`** là đối tượng mô tả dữ liệu một trận, ánh xạ vào bảng `game_records` qua `@Entity`.
- **`GameRecordDao`** khai báo các thao tác đọc/ghi bằng `@Dao`, `@Query`, `@Insert`.
- **`AppDatabase`** khởi tạo và cung cấp Room Database theo mô hình Singleton.
- **`ExecutorService`** dùng để thực hiện truy vấn cơ sở dữ liệu trên luồng nền; kết quả được đưa lên UI Thread để hiển thị.

## 9. Dữ liệu SQLite được lưu ở đâu?

Room tạo database **trên từng thiết bị Android**, ví dụ:

```text
/data/data/com.example.molehunter/databases/molehunter_database
```

Bảng dữ liệu: **`game_records`**. Các cột gồm `id`, `difficulty`, `score`, `hits`, `misses`, `maxCombo`, `accuracy`, `playedAt`.

- **Không có sẵn dữ liệu điểm số khi vừa clone GitHub:** đây là dữ liệu *runtime* riêng của mỗi thiết bị.
- **Không cần tạo bảng thủ công:** Room khởi tạo database theo các lớp Entity/DAO/Database.
- **Không phải SQLite đặt trong thư mục mã nguồn:** nếu chạy trên Genymotion, database nằm trong hệ thống file Android của máy ảo; chạy trên điện thoại thật thì nằm trên điện thoại.
- **Lịch sử không tự đồng bộ giữa các thành viên** vì ứng dụng chưa dùng server/cloud database.
- **Không chọn Clear storage / Uninstall** nếu muốn giữ dữ liệu cục bộ. Đóng ứng dụng hoặc khởi động lại thiết bị thông thường không làm mất lịch sử.

Khi cần chứng minh lưu trữ, hãy **chơi hoàn thành một trận → xem Hồ sơ/Lịch sử → đóng/mở app → kiểm tra lịch sử vẫn còn**. Có thể dùng Device Explorer/SQLite tools để xem sâu hơn, nhưng đó không phải điều kiện để chạy game.

## 10. Lỗi thường gặp và xử lý

| Lỗi | Kiểm tra / khắc phục |
| --- | --- |
| Clone repo Private báo lỗi quyền | Chủ repo đã mời làm collaborator chưa? Người được mời đã chấp nhận và đăng nhập đúng GitHub chưa? |
| `Gradle Sync failed` | Kiểm tra Internet, Gradle JDK, SDK cần thiết; ưu tiên Gradle Wrapper của repo. |
| Thiếu `android-37` / Compile SDK | Mở **Tools → SDK Manager** và cài SDK Platform theo yêu cầu. |
| Không có `local.properties` | Android Studio thường tạo theo SDK path của máy; **không copy từ máy khác**. |
| Android Studio không thấy máy ảo | Khởi động emulator/Genymotion; kiểm tra ADB và thiết bị được chọn. |
| Build báo lỗi XML resource | Xem chính xác tên file, số dòng và thuộc tính XML trong Build Output. |
| Có game nhưng không nghe âm thanh | Kiểm tra công tắc âm thanh, **Media volume** Android và **Volume Mixer** Windows/Genymotion. |
| Hồ sơ / Top 10 trống | Phải **chơi hết một trận** để có bản ghi SQLite. |
| Sau cài lại app mất điểm | Uninstall hoặc Clear storage có thể xóa database riêng của ứng dụng. |

Khi báo lỗi trong nhóm, nên gửi **thao tác gây lỗi**, **ảnh chụp**, **thiết bị/API**, **Build Output hoặc Logcat liên quan** và **commit/branch** đang sử dụng. Không gửi mật khẩu, token hay thông tin cá nhân.

## 11. Quy trình Git dành cho nhóm

### Cập nhật code mới nhất

```powershell
git pull origin main
```

### Làm việc trên nhánh riêng

```powershell
git switch main
git pull origin main
git switch -c feature/ten-tinh-nang
```

Sau khi sửa, kiểm tra và commit:

```powershell
git status
git add .
git commit -m "Mo ta thay doi"
git push -u origin feature/ten-tinh-nang
```

Tiếp theo, mở **Pull Request** từ nhánh tính năng vào `main` để nhóm review trước khi gộp. **Không sửa trực tiếp nhánh `main` khi nhiều người cùng làm** nếu chưa thống nhất quy trình.

**Không commit**: `local.properties`, `.gradle/`, `build/`, cấu hình IDE riêng, file database cá nhân, bản backup máy ảo, API keys hoặc mật khẩu. **Không commit file APK debug theo mặc định**; muốn chia sẻ APK thì tạo bản phát hành nội bộ riêng.

## 12. Kiểm tra trước khi bàn giao / nộp đồ án

- [ ] Clone repository vào **thư mục mới** trên máy khác.
- [ ] Gradle Sync và Build thành công.
- [ ] Mở và chơi được cả ba cấp độ.
- [ ] Màn hình kết quả hoạt động sau 60 giây.
- [ ] Kết quả được lưu; Hồ sơ và Bảng xếp hạng đọc được dữ liệu.
- [ ] Đóng/mở lại ứng dụng vẫn thấy lịch sử.
- [ ] Các ảnh, WAV, giao diện không bị thiếu.
- [ ] Không có file cá nhân hoặc thông tin bí mật trong commit.

---

**Tên ứng dụng:** MoleHunter  
**Môn học:** Lập trình di động  
**Nền tảng:** Android  
**Công nghệ:** Java, XML, AndroidX, Material Components, Room Database (SQLite)  
**Package:** `com.example.molehunter`
