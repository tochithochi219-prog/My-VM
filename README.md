# MyVM Core — Milestone 0.1

เป้าหมายของ milestone นี้คือเก็บข้อมูลความสามารถของเครื่องทดสอบ Redmi 15 4G ก่อนเลือก VM backend จริง โดยยังไม่ทำหน้าตาแอปผลิตภัณฑ์

## ข้อเท็จจริงสำคัญ
- Redmi 15 ใช้ Qualcomm Snapdragon 685 ตามข้อมูลสเปกทางการของ Xiaomi
- การมี Android 16 ไม่ได้แปลว่าเครื่องเปิด KVM หรือ AVF ให้แอปทั่วไปใช้ได้
- AVF มี API เป็น System API และต้องใช้ permission ระดับจำกัด จึงไม่ควรสมมติว่าแอปทั่วไปเรียกใช้ได้
- แอปนี้ตรวจเพียง ABI, Android SDK, CPU info และการมองเห็น/สิทธิ์เข้าถึง `/dev/kvm`
- ผล `AVF: not verified` เป็นการตั้งใจ ไม่ใช่การยืนยันว่าไม่มี AVF
- ไม่มีการ root, ปลดล็อก bootloader, แฟลช ROM หรือแก้พาร์ทิชัน

## GitHub-only build
1. สร้าง repository ใหม่ชื่อ `MyVM-Core` ที่ https://github.com/new
2. แตก ZIP นี้
3. อัปโหลดไฟล์และโฟลเดอร์ทั้งหมดใน ZIP ไปที่ branch `main` (ต้องรวม `.github`)
4. กด Commit changes
5. เปิดแท็บ Actions แล้วรอ workflow `Build MyVM Core Probe` ให้สำเร็จ
6. เปิด workflow run แล้วดาวน์โหลด artifact `MyVM-Core-Probe`
7. แตก ZIP และติดตั้ง `app-debug.apk` บน Redmi 15 4G
8. เปิดแอป แล้วส่งภาพหน้าจอผลตรวจกลับมา

## ขั้นถัดไป
เมื่อได้ผลตรวจจริง จะเลือกแนวทาง backend:
- KVM/AVF backend: ใช้ได้ต่อเมื่อ firmware/kernel/permission ของเครื่องรองรับจริง
- QEMU software emulation: อาจทำได้โดยไม่ใช้ KVM แต่ช้ากว่าและต้องทดสอบความเข้ากันได้
- หากต้องใช้ privileged/system integration จะต้องยอมรับข้อจำกัดการติดตั้งและสิทธิ์ ไม่สามารถแก้ด้วยโค้ดแอปทั่วไปอย่างเดียว

## โครงสร้าง
- `VmEngine.kt`: สัญญากลางของ VM backend
- `DeviceProbe.kt`: ตรวจความสามารถ host แบบอ่านอย่างเดียว
- `PlaceholderEngine.kt`: backend ชั่วคราวที่ไม่แกล้งรายงานว่าบูต VM สำเร็จ
- `MainActivity.kt`: หน้ารายงานผลทางวิศวกรรมชั่วคราว
- `.github/workflows/build-apk.yml`: Build APK ด้วย GitHub Actions
