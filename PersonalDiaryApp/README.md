# Ứng dụng Nhật ký Cá nhân

Ứng dụng Android cho phép người dùng viết, lưu và quản lý ghi chú nhật ký cá nhân với các tính năng lưu trữ đa dạng.

## Tính năng chính

### 1. SharedPreferences
- Lưu cài đặt giao diện (sáng/tối)
- Lưu tùy chọn cỡ chữ (nhỏ/vừa/lớn)
- Duy trì cài đặt khi khởi động lại ứng dụng

### 2. Bộ nhớ trong (Internal Storage)
- Xuất một ghi chú nhật ký vào file văn bản
- Xem file đã lưu trong ứng dụng
- Dữ liệu được bảo mật, chỉ ứng dụng truy cập được

### 3. Bộ nhớ ngoài (External Storage)
- Xuất tất cả ghi chú vào file backup
- Lưu vào thư mục Downloads
- Xử lý quyền truy cập runtime (API 23+)

### 4. Cơ sở dữ liệu SQLite
- Triển khai SQLite cơ bản (DiaryDatabaseHelper)
- Các thao tác CRUD: thêm, sửa, xóa, liệt kê

### 5. Cơ sở dữ liệu Room
- Thay thế SQLite bằng Room Database
- Sử dụng Entity, DAO và Database
- Tích hợp với LiveData và ViewModel

### 6. Mô hình MVVM
- ViewModel quản lý logic UI
- Repository pattern cho truy cập dữ liệu
- LiveData cho reactive programming
- ViewBinding cho type-safe view access

## Tính năng bổ sung
- Tìm kiếm ghi chú theo tiêu đề
- Giao diện Material Design
- Hỗ trợ theme sáng/tối
- Tùy chỉnh cỡ chữ

## Cấu trúc dự án
```
app/src/main/java/com/example/personaldiaryapp/
├── data/
│   ├── database/
│   │   ├── DiaryEntry.kt (Entity)
│   │   ├── DiaryDao.kt (DAO)
│   │   ├── DiaryDatabase.kt (Room Database)
│   │   └── DiaryDatabaseHelper.kt (Legacy SQLite)
│   └── repository/
│       └── DiaryRepository.kt
├── ui/
│   ├── main/
│   │   ├── MainActivity.kt
│   │   ├── MainViewModel.kt
│   │   └── DiaryAdapter.kt
│   └── settings/
│       └── SettingsActivity.kt
├── utils/
│   ├── StorageUtils.kt
│   └── PreferencesManager.kt
└── MainActivity.kt
```

## Công nghệ sử dụng
- Kotlin
- Room Database
- ViewModel & LiveData
- ViewBinding
- Material Design Components
- SharedPreferences
- File I/O Operations