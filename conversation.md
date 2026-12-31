# Hội thoại — Build ứng dụng MAPNUM cho TCL Android TV / Google TV

## Người dùng

Build và xuất code giúp mình 1 ứng dụng apk trên android TV có cấu hình cho ứng dụng MAPNUM:
Thiết bị	TCL chạy Google TV / Android TV
Android	12, 13, 14
Map các phím trên remote để mở nhanh các ứng dụng, sử dụng bật hỗ trợ tiếp cận trong setting.

---

## Trợ lý

Đã build và xuất đầy đủ mã nguồn cùng file APK của ứng dụng **MAPNUM** cho **TCL Google TV / Android TV (Android 12, 13, 14)**.

### 1. File APK đã build sẵn (đã ký & kiểm tra hợp lệ bằng `apksigner` / `aapt2`)
- **Bản Release (khuyên dùng để cài lên TV):** `MAPNUM-release.apk` (~3.1 MB)
- **Bản Debug:** `app/build/outputs/apk/debug/app-debug.apk` (~3.9 MB)

### 2. Cấu trúc mã nguồn chính
- **Cấu hình Manifest & Hỗ trợ tiếp cận:**
  - `app/src/main/AndroidManifest.xml` — Khai báo `LEANBACK_LAUNCHER`, TV banner, `QUERY_ALL_PACKAGES` + `<queries>` (chuẩn Android 12–14), `touchscreen required="false"`, và `MapnumAccessibilityService`.
  - `app/src/main/res/xml/accessibility_service_config.xml` — Bật `flagRequestFilterKeyEvents` và `canRequestFilterKeyEvents="true"` để lắng nghe phím cứng từ remote.
- **Dịch vụ bắt phím & mở nhanh ứng dụng:**
  - `app/src/main/java/com/mapnum/tv/service/MapnumAccessibilityService.kt` — Xử lý `onKeyEvent` cho cả **Nhấn 1 lần** và **Nhấn giữ (0.5s)**, hỗ trợ cả `keyCode` chuẩn và `scanCode` riêng của remote TCL, tự động không chặn phím số khi đang nhập văn bản (mật khẩu Wi-Fi, tìm kiếm...).
  - `app/src/main/java/com/mapnum/tv/util/AppLauncher.kt` — Liệt kê và mở cả ứng dụng TV (Leanback) lẫn ứng dụng cài ngoài (sideload).
  - `app/src/main/java/com/mapnum/tv/data/MappingStore.kt` & `app/src/main/java/com/mapnum/tv/util/KeyNameHelper.kt` — Lưu cấu hình phím, có sẵn 10 phím số `0–9` + 4 phím màu (`Đỏ`, `Xanh lá`, `Vàng`, `Xanh dương`) và khóa bảo vệ không cho gán nhầm các phím điều hướng/hệ thống (`UP/DOWN/LEFT/RIGHT/OK/BACK/HOME/VOL/POWER`).
- **Giao diện Android TV (tối ưu điều hướng D-Pad):**
  - `app/src/main/java/com/mapnum/tv/ui/MainActivity.kt` — Bảng điều khiển chính, nút mở thẳng **Cài đặt Hỗ trợ tiếp cận**, tính năng **+ Bắt phím Remote** cho phím bất kỳ trên remote TCL, công tắc Bật/Tắt nhanh và hộp thoại chọn ứng dụng.
- **Hướng dẫn chi tiết:** `README.md`

### 3. Hướng dẫn nhanh trên TV TCL (Android 12 / 13 / 14)
1. Cài đặt `MAPNUM-release.apk` lên TV (qua USB, *Send Files to TV*, hoặc `adb install -r MAPNUM-release.apk`).
2. Mở **MAPNUM** → nhấn nút **Mở Hỗ trợ tiếp cận** (hoặc vào *Cài đặt → Hệ thống → Hỗ trợ tiếp cận*) → chọn **MAPNUM - Gán phím nhanh Remote** → **Bật**.
3. *(Riêng Android 13/14)* Nếu TV báo **"Cài đặt bị hạn chế" (Restricted setting)**, vào *Cài đặt → Ứng dụng → MAPNUM → Cho phép cài đặt bị hạn chế*, rồi bật lại Hỗ trợ tiếp cận (hoặc chạy qua ADB: `adb shell appops set com.mapnum.tv ACCESS_RESTRICTED_SETTINGS allow`).
4. Quay lại **MAPNUM** (trạng thái góc trên bên phải chuyển màu xanh **ĐANG HOẠT ĐỘNG**), chọn phím số/phím màu hoặc **+ Bắt phím Remote** → chọn ứng dụng muốn mở nhanh.
