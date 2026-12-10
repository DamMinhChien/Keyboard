# Font nhúng trong app

Các file ở `shared/src/androidMain/assets/fonts/` tải từ kho `google/fonts` (thư mục `ofl/`), giấy phép SIL Open Font License 1.1, có bộ ký tự tiếng Việt. Dùng cho chữ trên phím (Tab Phông chữ → Chữ trên phím).

| File | Họ font | Tác giả / nguồn |
|---|---|---|
| be_vietnam_pro.ttf | Be Vietnam Pro | The Be Vietnam Pro Project Authors |
| nunito.ttf | Nunito | The Nunito Project Authors |
| lexend.ttf | Lexend | The Lexend Project Authors |
| montserrat.ttf | Montserrat | The Montserrat Project Authors |
| quicksand.ttf | Quicksand | The Quicksand Project Authors |
| oswald.ttf | Oswald | The Oswald Project Authors |
| playfair_display.ttf | Playfair Display | The Playfair Project Authors |
| pacifico.ttf | Pacifico | The Pacifico Project Authors |
| dancing_script.ttf | Dancing Script | The Dancing Script Project Authors |
| lobster.ttf | Lobster | The Lobster Project Authors |
| patrick_hand.ttf | Patrick Hand | The Patrick Hand Project Authors |

Font biến thiên (Nunito, Lexend, Montserrat, Quicksand, Oswald, Playfair Display, Dancing Script) dùng giá trị mặc định của trục độ đậm.
Thêm font mới: bỏ file `.ttf` (tên chữ thường, gạch dưới) vào thư mục trên, khai ở `KeyFonts`, và ghi vào bảng này.
