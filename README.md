# MAPNUM — Ứng dụng Gán Phím Nhanh Remote cho TCL Android TV / Google TV

Ứng dụng Android TV (`com.mapnum.tv`) hỗ trợ ánh xạ (map) các phím trên điều khiển từ xa (remote) TCL để mở nhanh ứng dụng bất kỳ thông qua dịch vụ **Hỗ trợ tiếp cận (Accessibility Service)**.

## Thông số tương thích
- **Thiết bị:** TV TCL chạy Google TV / Android TV
- **Hệ điều hành:** Android 12, 13, 14 (`minSdk 26`, `targetSdk 34`, `compileSdk 34`)
- **Điều khiển:** Hỗ trợ đầy đủ điều hướng D-Pad (mũi tên, OK, Back), không yêu cầu màn hình cảm ứng (`touchscreen required="false"`).

## Tính năng chính
1. **Danh sách phím gán sẵn:** Phím số `0–9` và 4 phím màu (`Đỏ`, `Xanh lá`, `Vàng`, `Xanh dương`).
2. **Bắt phím bất kỳ trên Remote TCL:** Hỗ trợ cả `keyCode` chuẩn và `scanCode` riêng của remote TCL.
3. **2 chế độ kích hoạt cho từng phím:**
   - **Nhấn 1 lần (Single Press):** Mở ngay ứng dụng.
   - **Nhấn giữ (Long Press 0.5s):** Tránh bấm nhầm.
4. **An toàn cho TV:**
   - Khóa bảo vệ không cho gán nhầm các phím điều hướng/hệ thống (`UP/DOWN/LEFT/RIGHT/OK/BACK/HOME/VOL/POWER`).
   - Tùy chọn **Không chặn phím số khi đang nhập văn bản** (mặc định BẬT) để vẫn gõ được mật khẩu Wi-Fi, tìm kiếm YouTube, mã PIN.
5. **Tương thích Android 12 / 13 / 14:**
   - Khai báo `QUERY_ALL_PACKAGES` & `<queries>` để hiển thị đầy đủ ứng dụng TV (Leanback) và ứng dụng cài ngoài (sideload).
   - Khởi chạy ứng dụng trực tiếp từ `AccessibilityService` với cờ `FLAG_ACTIVITY_NEW_TASK`.

## Hướng dẫn cài đặt & bật Hỗ trợ tiếp cận trên TV TCL

### 1. Cài đặt file APK
- Chép file `MAPNUM-release.apk` (hoặc `app-release.apk`) vào USB hoặc gửi qua ứng dụng *Send Files to TV* / *ADB* để cài lên TV TCL.
- Nếu cài qua ADB:
  ```bash
  adb install -r MAPNUM-release.apk
  ```

### 2. Bật Hỗ trợ tiếp cận (Accessibility)
1. Mở ứng dụng **MAPNUM** trên TV TCL.
2. Nhấn nút **Mở Hỗ trợ tiếp cận** (hoặc vào **Cài đặt → Hệ thống → Hỗ trợ tiếp cận**).
3. Chọn **MAPNUM - Gán phím nhanh Remote** → gạt **Bật (Enable)** → chọn **OK**.
4. Quay lại MAPNUM, kiểm tra góc phải trên hiện màu xanh **ĐANG HOẠT ĐỘNG**.
5. Di chuyển xuống chọn phím (ví dụ `Phím số 1`) → nhấn **OK** → chọn ứng dụng muốn mở nhanh (YouTube, FPT Play, VTVgo, Netflix, Kodi...).

### 3. Lưu ý với Android 13 / 14 (Cài đặt bị hạn chế / Restricted Settings)
Nếu khi bật Hỗ trợ tiếp cận, Google TV báo **"Cài đặt bị hạn chế"**:
- **Cách 1 (Trên TV):** Vào **Cài đặt → Ứng dụng → Xem tất cả ứng dụng → MAPNUM → Cho phép cài đặt bị hạn chế**, sau đó quay lại bật Hỗ trợ tiếp cận.
- **Cách 2 (Qua ADB):**
  ```bash
  adb shell appops set com.mapnum.tv ACCESS_RESTRICTED_SETTINGS allow
  ```
  Hoặc bật trực tiếp dịch vụ Hỗ trợ tiếp cận qua ADB:
  ```bash
  adb shell settings put secure enabled_accessibility_services com.mapnum.tv/com.mapnum.tv.service.MapnumAccessibilityService
  ```
