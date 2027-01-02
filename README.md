<img width="2420" height="1564" alt="image" src="https://github.com/user-attachments/assets/933f030c-44e2-45d3-bcf7-075cb85152ae" /><img width="2420" height="1564" alt="image" src="https://github.com/user-attachments/assets/07f12678-35ef-418e-ad8c-97064efed59f" /><img width="2420" height="1564" alt="image" src="https://github.com/user-attachments/assets/1fc85543-f3f1-438c-9f62-7ee0d31d05d6" /><img width="2420" height="1564" alt="image" src="https://github.com/user-attachments/assets/cfcd505b-96ef-4283-a2ae-31a02b76a769" /><img width="2420" height="1564" alt="image" src="https://github.com/user-attachments/assets/e40ae07c-e9fe-4229-a0a1-aafa154c902f" /><img width="2420" height="1564" alt="image" src="https://github.com/user-attachments/assets/f75b23f4-df54-4cc1-a4fd-7c0773f5451f" /><img width="2420" height="1564" alt="image" src="https://github.com/user-attachments/assets/6de1abec-fab4-4412-97e0-08e1d10a49ee" /><img width="2420" height="1564" alt="image" src="https://github.com/user-attachments/assets/f2d622f7-9434-4224-9244-100101c05289" /><img width="2420" height="1564" alt="image" src="https://github.com/user-attachments/assets/96152c1a-ff3b-408f-8fd4-f555e44da2be" /># Aurelia Boutique Hotel 精品飯店線上訂房系統

這是一個以 JavaFX 手寫介面開發的視窗訂房應用程式。提供 6 種精品房型瀏覽、多角度實景預覽、即時訂房明細計算（含入住日期、晚數、自助早餐加購與會員 9 折優惠），並內建模擬信用卡結帳與完整的輸入格式錯誤檢查。

## 操作影片

- [https://youtu.be/EPeDEof1r3I](貼上你的_YouTube_不公開連結_或_Google雲端連結)

## 執行畫面

主畫面提供房型卡片瀏覽與右側即時訂房清單，點擊「實景預覽」可切換多角度照片，結帳時若輸入錯誤格式會顯示紅字提醒而不會當掉。

| 主畫面：精選房型瀏覽與訂房清單 | 輸入錯誤時的提醒畫面 |
| :---: | :---: |
| ![](screenshots/main.png) | ![輸入錯誤時的提醒](screenshots/error.png) |

## 功能特色

- **6 種精品房型瀏覽**：以 2 欄卡片網格呈現（日式榻榻米、北歐森呼吸、工業復古閣樓、海島無敵海景、童趣森林滑梯親子房、皇家總統套房）。
- **多角度實景預覽**：點擊「實景預覽」開啟 `TabPane` 視窗，可切換臥室全景、衛浴/湯屋、落地窗觀景、客房設施 4 張高畫質實景圖。
- **即時訂房明細與折扣計算**：支援 `DatePicker` 選擇入住日期、`Spinner` 調整晚數、`TableView` 顯示清單與移除房型，可勾選加購自助早餐（+$300／間／晚）與會員 9 折優惠。
- **模擬信用卡結帳與錯誤處理**：卡號自動每 4 碼空一格（限 16 碼數字）、有效期限自動格式化為 `MM/YY`（月份 01–12）、安全碼限 3 碼數字；格式錯誤時顯示紅字提示，程式不會當掉。
- **跨平台視窗穩定性**：針對 macOS 環境採用同視窗切換訂房成功畫面，並搭配軟體渲染參數避免彈出視窗白畫面問題。

## 執行環境

- **JDK 11 以上**：JDK（Java Development Kit）是編譯和執行 Java 程式需要的工具。
- **Maven 專案**：`pom.xml` 已設定好 JavaFX 與相關套件，第一次開啟專案時會自動下載 JavaFX，不需要自己安裝。
- **IDE**：建議使用 NetBeans，也可以用 IntelliJ IDEA 或 VS Code。

## 程式一覽

程式都放在 `src/main/java/mis/hotelbooking/`，套件名稱是 `mis.hotelbooking`。

| 檔案 | 說明 |
| :--- | :--- |
| `AppHotelBooking.java` | 主程式，負責建立 JavaFX 畫面（`BorderPane`、`GridPane`、`VBox`、`HBox`、`ScrollPane`）、處理事件與結帳驗證。 |
| `Room.java` | 房型資料類別，保存房型名稱、風格標籤、價格、簡介與 4 張實景圖片檔名。 |
| `BookingItem.java` | 訂房清單項目類別，保存所選房型、單價、間數，並負責計算單筆小計（`calculateSubtotal`）。 |

## 資源檔

資源檔放在 `src/main/resources/`，程式用 `getClass().getResource("/路徑")` 讀取，路徑從 `resources` 資料夾開始算。

| 檔案 | 用途 |
| :--- | :--- |
| `css/style.css` | 整體介面的深海藍＋奢華金精品飯店主題樣式表。 |
| `images/*.jpeg` | 6 種房型共 24 張多角度實景圖片（臥室、衛浴、景觀、細節）。 |

## 怎麼執行

### 用 NetBeans

1. 用 NetBeans 開啟這個資料夾（**File → Open Project**）。
2. 確認 `pom.xml` 裡的 `mainClass` 設定為：
   ```xml
   <mainClass>mis.hotelbooking.AppHotelBooking</mainClass><img width="591" height="508" alt="截圖 2027-01-02 晚上9 55 39" src="https://github.com/user-attachments/assets/981879a3-a131-4145-8e99-02a2e9047fa7" />
