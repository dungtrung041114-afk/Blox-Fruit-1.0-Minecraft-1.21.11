# Don Devil Fruits 0.1.0 (Fabric 1.21.11)

## Build
- Máy tính: cài JDK 21 và Gradle 9.9.4, chạy `gradle build`; JAR nằm ở `build/libs/`.
- Không muốn cài: đưa thư mục này lên một repo GitHub, mở tab Actions, tải file `mod-jar`.

## Dùng
Cần Fabric Loader và Fabric API. `/give @s dondevilfruits:flame`, chuột phải để ăn.
R bật chiến đấu; Z X C V F là kỹ năng. Lệnh: `/devilfruit mastery <1-600>`, `energy`, `reset`.

## Kiểm thử lõi
`javac -d out src/main/java/dev/dondevil/core/*.java test/CoreTest.java && java -cp out CoreTest`
