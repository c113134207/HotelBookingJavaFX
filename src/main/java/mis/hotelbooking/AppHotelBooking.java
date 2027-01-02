package mis.hotelbooking;

import java.time.LocalDate;
import java.util.UUID;
import javafx.application.Application;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Spinner;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class AppHotelBooking extends Application {

    // 6 種房型（4 間原本房型 + 森林滑梯親子房 + 總統套房）
    private final Room[] rooms = {
        new Room("日式榻榻米和風房", "日式禪風 #和室榻榻米 #露天溫泉", 2800,
                "採用天然琉球疊榻榻米、日式障子門，附設半露天檜木溫泉湯屋與專屬庭園造景。",
                "jp_bed.jpeg", "jp_bath.jpeg", "jp_view.jpeg", "jp_detail.jpeg"),

        new Room("北歐森呼吸景觀房", "北歐極簡 #實木暖白 #全景落地窗", 3600,
                "北歐暖木質調，配備全幅落地窗遠眺山巒森林，獨立浴缸緊鄰觀景窗。",
                "nordic_bed.jpeg", "nordic_bath.jpeg", "nordic_view.jpeg", "nordic_detail.jpeg"),

        new Room("工業復古閣樓房", "美式工業 #紅磚鐵件 #露天露台", 3200,
                "挑高復古紅磚牆、手作水管鐵件、皮革沙發，外推獨立星空露台與寬敞獨立衛浴。",
                "loft_bed.jpeg", "loft_bath.jpeg", "loft_view.jpeg", "loft_detail.jpeg"),

        new Room("海島奢華無敵海景套房", "海濱度假 #奢華現代 #無邊際海景", 6800,
                "270度環景落地窗俯瞰湛藍大海，設有看海獨立石砌浴缸、無邊際露台與私人Mini Bar。",
                "sea_bed.jpeg", "sea_bath.jpeg", "sea_view.jpeg", "sea_detail.jpeg"),

        new Room("童趣森林探險滑梯親子房", "親子主題 #北歐森林 #旋轉滑梯", 5600,
                "北歐森林探險主題，內建挑高雙層原木小木屋滑梯、攀爬探索區、兒童繪本與遊玩角。",
                "forest_bed.jpeg", "forest_bath.jpeg", "forest_view.jpeg", "forest_detail.jpeg"),

        new Room("皇家景觀尊榮總統套房", "極致奢華 #全景海灣天際線 #三角鋼琴", 16800,
                "超大坪數全景落地窗、尊榮起居沙發區、演奏級三角鋼琴、私人小吧台與頂級奢華雙人衛浴湯池。",
                "pres_bed.jpeg", "pres_bath.jpeg", "pres_view.jpeg", "pres_detail.jpeg")
    };

    private final ObservableList<BookingItem> cartItems = FXCollections.observableArrayList();
    private DatePicker checkInPicker;
    private Spinner<Integer> nightsSpinner;
    private CheckBox breakfastCheck;
    private CheckBox memberCheck;
    private Label totalLabel;

    @Override
    public void start(Stage primaryStage) {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("root-pane");

        // === 頂部標題列 ===
        Label title = new Label("AURELIA BOUTIQUE HOTEL");
        title.getStyleClass().add("app-title");
        Label subtitle = new Label("精品飯店線上訂房系統");
        subtitle.getStyleClass().add("app-subtitle");
        VBox header = new VBox(4, title, subtitle);
        header.getStyleClass().add("header-bar");
        header.setPadding(new Insets(18, 24, 18, 24));
        root.setTop(header);

        // === 左側：房型卡片網格（2 欄 + 可捲動） ===
        Label sectionTitle = new Label("精選房型 (" + rooms.length + " 間)");
        sectionTitle.getStyleClass().add("section-title");

        GridPane roomGrid = new GridPane();
        roomGrid.setHgap(18);
        roomGrid.setVgap(18);
        roomGrid.setPadding(new Insets(4, 8, 16, 4));

        for (int i = 0; i < rooms.length; i++) {
            VBox card = createRoomCard(rooms[i]);
            roomGrid.add(card, i % 2, i / 2);
        }

        ScrollPane roomScroll = new ScrollPane(roomGrid);
        roomScroll.setFitToWidth(true);
        roomScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        roomScroll.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-border-color: transparent;");
        VBox.setVgrow(roomScroll, Priority.ALWAYS);

        VBox leftSection = new VBox(14, sectionTitle, roomScroll);
        leftSection.setPadding(new Insets(20, 10, 20, 24));
        HBox.setHgrow(leftSection, Priority.ALWAYS);
        root.setCenter(leftSection);

        // === 右側：訂房明細與結帳面板 ===
        VBox rightPanel = createCartPanel(primaryStage);
        rightPanel.setPrefWidth(360);
        rightPanel.setMinWidth(320);
        root.setRight(rightPanel);

        // === 最外層 ScrollPane：當整個視窗縮小或拉矮時自動顯示滾輪 ===
        ScrollPane mainScroll = new ScrollPane(root);
        mainScroll.setFitToWidth(true);
        mainScroll.setFitToHeight(true);
        mainScroll.setPannable(true);
        mainScroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");

        Scene scene = new Scene(mainScroll, 1220, 760);
        var cssUrl = getClass().getResource("/css/style.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        primaryStage.setTitle("Aurelia Boutique Hotel - 線上訂房系統");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // 建立單張房型卡片
    private VBox createRoomCard(Room room) {
        ImageView iv = new ImageView(loadImageSafe(room.getBedroomImg()));
        iv.setFitWidth(310);
        iv.setFitHeight(185);
        iv.setPreserveRatio(false);

        StackPane imgContainer = new StackPane(iv);
        imgContainer.getStyleClass().add("card-image-container");

        Label nameLabel = new Label(room.getName());
        nameLabel.getStyleClass().add("room-name");

        Label styleLabel = new Label(room.getStyle());
        styleLabel.getStyleClass().add("room-style");

        Label priceLabel = new Label("$" + String.format("%,d", room.getPrice()) + " / 晚");
        priceLabel.getStyleClass().add("room-price");

        Button detailBtn = new Button("實景預覽");
        detailBtn.getStyleClass().add("btn-secondary");
        detailBtn.setOnAction(e -> showRoomDetailDialog(room));

        Button addBtn = new Button("加入訂房");
        addBtn.getStyleClass().add("btn-primary");
        addBtn.setOnAction(e -> addToCart(room));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox actionRow = new HBox(8, priceLabel, spacer, detailBtn, addBtn);
        actionRow.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(10, imgContainer, nameLabel, styleLabel, actionRow);
        card.getStyleClass().add("room-card");
        card.setPadding(new Insets(14));
        card.setPrefWidth(340);
        return card;
    }

    // 建立右側購物車/訂房明細區
    private VBox createCartPanel(Stage owner) {
        Label cartTitle = new Label("我的訂房清單");
        cartTitle.getStyleClass().add("section-title");

        checkInPicker = new DatePicker(LocalDate.now());
        checkInPicker.setMaxWidth(Double.MAX_VALUE);

        nightsSpinner = new Spinner<>(1, 30, 1);
        nightsSpinner.setEditable(true);
        nightsSpinner.setMaxWidth(Double.MAX_VALUE);
        nightsSpinner.valueProperty().addListener((obs, oldVal, newVal) -> updateTotals());

        TableView<BookingItem> table = new TableView<>(cartItems);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("尚未選擇房型"));
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<BookingItem, String> nameCol = new TableColumn<>("房型");
        nameCol.setCellValueFactory(data -> data.getValue().roomNameProperty());

        TableColumn<BookingItem, Number> qtyCol = new TableColumn<>("間數");
        qtyCol.setCellValueFactory(data -> data.getValue().quantityProperty());
        qtyCol.setMaxWidth(65);

        TableColumn<BookingItem, String> subCol = new TableColumn<>("小計");
        subCol.setCellValueFactory(data -> new SimpleStringProperty(
                "$" + String.format("%,d", data.getValue().getUnitPrice() * data.getValue().getQuantity() * nightsSpinner.getValue())
        ));
        subCol.setMaxWidth(95);

        table.getColumns().addAll(nameCol, qtyCol, subCol);

        Button removeBtn = new Button("移除選取房型");
        removeBtn.getStyleClass().add("btn-secondary");
        removeBtn.setMaxWidth(Double.MAX_VALUE);
        removeBtn.setOnAction(e -> {
            BookingItem selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                cartItems.remove(selected);
                updateTotals();
            }
        });

        // 加購與折扣
        breakfastCheck = new CheckBox("加購自助早餐 (+$300 / 間 / 晚)");
        memberCheck = new CheckBox("會員折扣 (9 折)");
        breakfastCheck.setOnAction(e -> updateTotals());
        memberCheck.setOnAction(e -> updateTotals());

        VBox optionsBox = new VBox(8, breakfastCheck, memberCheck);
        optionsBox.setPadding(new Insets(6, 0, 4, 0));

        totalLabel = new Label("NT$ 0");
        totalLabel.getStyleClass().add("total-price");

        HBox totalRow = new HBox(new Label("總計金額："), new Region(), totalLabel);
        HBox.setHgrow(totalRow.getChildren().get(1), Priority.ALWAYS);
        totalRow.setAlignment(Pos.CENTER_LEFT);

        Button checkoutBtn = new Button("前往結帳");
        checkoutBtn.getStyleClass().add("btn-checkout");
        checkoutBtn.setMaxWidth(Double.MAX_VALUE);
        checkoutBtn.setOnAction(e -> showCheckoutDialog(owner));

        VBox panel = new VBox(12,
                cartTitle,
                new Label("入住日期："), checkInPicker,
                new Label("入住晚數："), nightsSpinner,
                table,
                removeBtn,
                optionsBox,
                totalRow,
                checkoutBtn
        );
        panel.getStyleClass().add("cart-panel");
        panel.setPadding(new Insets(20));
        return panel;
    }

    private void addToCart(Room room) {
        for (BookingItem item : cartItems) {
            if (item.getRoomName().equals(room.getName())) {
                item.setQuantity(item.getQuantity() + 1);
                updateTotals();
                return;
            }
        }
        cartItems.add(new BookingItem(room.getName(), room.getPrice(), 1));
        updateTotals();
    }

    private void updateTotals() {
        int nights = nightsSpinner != null ? nightsSpinner.getValue() : 1;
        int roomTotal = 0;
        int totalRooms = 0;

        for (BookingItem item : cartItems) {
            roomTotal += item.getUnitPrice() * item.getQuantity() * nights;
            totalRooms += item.getQuantity();
        }

        // 加購自助早餐 (+$300 / 間 / 晚)
        int breakfastFee = (breakfastCheck != null && breakfastCheck.isSelected())
                ? totalRooms * nights * 300 : 0;

        double grandTotal = roomTotal + breakfastFee;

        // 會員折扣 (9 折)
        if (memberCheck != null && memberCheck.isSelected()) {
            grandTotal *= 0.9;
        }

        if (totalLabel != null) {
            totalLabel.setText("NT$ " + String.format("%,d", Math.round(grandTotal)));
        }
    }

    // 多角度實景預覽視窗（精品飯店風格 + 滾輪支援）
    private void showRoomDetailDialog(Room room) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle(room.getName() + " - 多角度實景預覽");

        Label nameLabel = new Label(room.getName());
        nameLabel.getStyleClass().add("room-name");
        nameLabel.setStyle("-fx-font-size: 18px;");

        Label priceLabel = new Label("$" + String.format("%,d", room.getPrice()) + " / 晚");
        priceLabel.getStyleClass().add("room-price");
        priceLabel.setStyle("-fx-font-size: 18px;");

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);
        HBox titleRow = new HBox(nameLabel, headerSpacer, priceLabel);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        Label styleLabel = new Label(room.getStyle());
        styleLabel.getStyleClass().add("app-subtitle");

        Label descLabel = new Label(room.getDesc());
        descLabel.setWrapText(true);
        descLabel.setStyle("-fx-text-fill: #374151; -fx-font-size: 13px;");

        VBox headerCard = new VBox(6, titleRow, styleLabel, descLabel);
        headerCard.getStyleClass().add("detail-header");

        TabPane tabPane = new TabPane();
        tabPane.getStyleClass().add("custom-tabs");
        String[] tabNames = {"臥室全景", "衛浴/湯屋", "落地窗觀景", "客房設施"};
        String[] imgNames = {
            room.getBedroomImg(),
            room.getBathroomImg(),
            room.getViewImg(),
            room.getDetailImg()
        };

        for (int i = 0; i < imgNames.length; i++) {
            ImageView iv = new ImageView(loadImageSafe(imgNames[i]));
            iv.setFitWidth(620);
            iv.setFitHeight(360);
            iv.setPreserveRatio(true);

            StackPane imgBox = new StackPane(iv);
            imgBox.getStyleClass().add("detail-image-box");

            Tab tab = new Tab(tabNames[i], imgBox);
            tab.setClosable(false);
            tabPane.getTabs().add(tab);
        }

        Button closeBtn = new Button("關閉預覽");
        closeBtn.getStyleClass().add("btn-secondary");
        closeBtn.setOnAction(e -> dialog.close());

        Button bookBtn = new Button("立即預訂此房型");
        bookBtn.getStyleClass().add("btn-primary");
        bookBtn.setOnAction(e -> {
            addToCart(room);
            dialog.close();
        });

        Region btnSpacer = new Region();
        HBox.setHgrow(btnSpacer, Priority.ALWAYS);
        HBox bottomBar = new HBox(10, btnSpacer, closeBtn, bookBtn);
        bottomBar.setAlignment(Pos.CENTER_RIGHT);

        VBox content = new VBox(14, headerCard, tabPane, bottomBar);
        content.setPadding(new Insets(18));

        ScrollPane dialogScroll = new ScrollPane(content);
        dialogScroll.setFitToWidth(true);
        dialogScroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");

        Scene scene = new Scene(dialogScroll, 680, 590);
        var cssUrl = getClass().getResource("/css/style.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }
        dialog.setScene(scene);
        dialog.showAndWait();
    }

    // 模擬結帳視窗（卡號自動 4 碼一格 + 有效期限 MM/YY + CVV 檢查 + 同視窗顯示訂房成功）
    private void showCheckoutDialog(Stage owner) {
        if (cartItems.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "提醒", "請先選擇至少一間房型再進行結帳！");
            return;
        }

        Stage dialog = new Stage();
        dialog.initOwner(owner);
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("線上刷卡結帳");

        // 1. 信用卡號：自動每 4 碼空一格
        TextField cardField = new TextField();
        cardField.setPromptText("0000 0000 0000 0000");
        cardField.textProperty().addListener((obs, oldVal, newVal) -> {
            String digits = newVal.replaceAll("\\D", "");
            if (digits.length() > 16) {
                digits = digits.substring(0, 16);
            }
            StringBuilder formatted = new StringBuilder();
            for (int i = 0; i < digits.length(); i++) {
                if (i > 0 && i % 4 == 0) {
                    formatted.append(" ");
                }
                formatted.append(digits.charAt(i));
            }
            if (!newVal.equals(formatted.toString())) {
                cardField.setText(formatted.toString());
                cardField.positionCaret(formatted.length());
            }
        });

        // 2. 有效期限：自動格式化為 MM/YY
        TextField expiryField = new TextField();
        expiryField.setPromptText("MM/YY");
        expiryField.textProperty().addListener((obs, oldVal, newVal) -> {
            String digits = newVal.replaceAll("\\D", "");
            if (digits.length() > 4) {
                digits = digits.substring(0, 4);
            }
            String formatted = digits.length() > 2
                    ? digits.substring(0, 2) + "/" + digits.substring(2)
                    : digits;
            if (!newVal.equals(formatted)) {
                expiryField.setText(formatted);
                expiryField.positionCaret(formatted.length());
            }
        });

        // 3. 安全碼：限制最多 3 碼數字
        TextField cvvField = new TextField();
        cvvField.setPromptText("3 碼安全碼");
        cvvField.textProperty().addListener((obs, oldVal, newVal) -> {
            String digits = newVal.replaceAll("\\D", "");
            if (digits.length() > 3) {
                digits = digits.substring(0, 3);
            }
            if (!newVal.equals(digits)) {
                cvvField.setText(digits);
                cvvField.positionCaret(digits.length());
            }
        });

        // 將「有效期限」與「安全碼」並排
        VBox expiryBox = new VBox(4, new Label("有效期限 (MM/YY)："), expiryField);
        VBox cvvBox = new VBox(4, new Label("安全碼 (CVV)："), cvvField);
        HBox.setHgrow(expiryBox, Priority.ALWAYS);
        HBox.setHgrow(cvvBox, Priority.ALWAYS);
        HBox cardSubRow = new HBox(12, expiryBox, cvvBox);

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #DC2626;");

        Button confirmBtn = new Button("確認付款 (" + totalLabel.getText() + ")");
        confirmBtn.getStyleClass().add("btn-checkout");
        confirmBtn.setMaxWidth(Double.MAX_VALUE);

        confirmBtn.setOnAction(e -> {
            String rawCard = cardField.getText().replaceAll("\\s+", "");
            String expiry = expiryField.getText().trim();
            String cvv = cvvField.getText().trim();

            if (!rawCard.matches("\\d{16}")) {
                errorLabel.setText("錯誤：信用卡卡號必須為 16 碼數字！");
                return;
            }
            if (!expiry.matches("(0[1-9]|1[0-2])/\\d{2}")) {
                errorLabel.setText("錯誤：有效期限格式必須為 MM/YY（月份 01-12）！");
                return;
            }
            if (!cvv.matches("\\d{3}")) {
                errorLabel.setText("錯誤：安全碼必須為 3 碼數字！");
                return;
            }

            String orderId = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            String finalMessage = "感謝您的預訂！\n訂單編號：" + orderId
                    + "\n入住日期：" + checkInPicker.getValue()
                    + "\n入住晚數：" + nightsSpinner.getValue() + " 晚"
                    + "\n實付金額：" + totalLabel.getText();

            // 先清空購物車與重置選項
            cartItems.clear();
            breakfastCheck.setSelected(false);
            memberCheck.setSelected(false);
            updateTotals();

            // 直接在同一個視窗切換成「訂房成功」畫面（100% 不會白畫面）
            Label okTitle = new Label("✅ 訂房成功");
            okTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");

            Label okMsg = new Label(finalMessage);
            okMsg.setWrapText(true);
            okMsg.setStyle("-fx-font-size: 14px; -fx-text-fill: #334155; -fx-line-spacing: 6px;");

            Button closeOkBtn = new Button("確定");
            closeOkBtn.getStyleClass().add("btn-primary");
            closeOkBtn.setPrefWidth(100);
            closeOkBtn.setOnAction(ev -> dialog.close());

            HBox okBtnRow = new HBox(closeOkBtn);
            okBtnRow.setAlignment(Pos.CENTER_RIGHT);

            VBox successBox = new VBox(16, okTitle, okMsg, okBtnRow);
            successBox.setPadding(new Insets(24));
            successBox.setStyle("-fx-background-color: #FFFFFF;");

            dialog.setTitle("訂房成功");
            dialog.getScene().setRoot(successBox);
        });

        VBox box = new VBox(12,
                new Label("應付金額：" + totalLabel.getText()),
                new Label("信用卡卡號："), cardField,
                cardSubRow,
                errorLabel,
                confirmBtn
        );
        box.setPadding(new Insets(20));

        Scene scene = new Scene(box, 400, 320);
        var cssUrl = getClass().getResource("/css/style.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }
        dialog.setScene(scene);
        dialog.showAndWait();
    }

    private Image loadImageSafe(String fileName) {
        String path = "/images/" + fileName;
        var stream = getClass().getResourceAsStream(path);
        if (stream != null) {
            return new Image(stream);
        }
        System.out.println("找不到圖片：" + path);
        return null;
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Stage alertStage = new Stage();
        alertStage.initModality(Modality.APPLICATION_MODAL);
        alertStage.setTitle(title);
        alertStage.setResizable(false);

        Label titleLabel = new Label(type == Alert.AlertType.WARNING ? "⚠️ " + title : "✅ " + title);
        titleLabel.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");

        Label msgLabel = new Label(message);
        msgLabel.setWrapText(true);
        msgLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #334155; -fx-line-spacing: 5px;");

        Button okBtn = new Button("確定");
        okBtn.getStyleClass().add("btn-primary");
        okBtn.setPrefWidth(100);
        okBtn.setOnAction(e -> alertStage.close());

        HBox btnRow = new HBox(okBtn);
        btnRow.setAlignment(Pos.CENTER_RIGHT);

        VBox layout = new VBox(16, titleLabel, msgLabel, btnRow);
        layout.setPadding(new Insets(24));
        layout.setStyle("-fx-background-color: #FFFFFF;");

        Scene scene = new Scene(layout, 360, 240);
        var cssUrl = getClass().getResource("/css/style.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        alertStage.setScene(scene);
        alertStage.showAndWait();
    }

    // 房型資料類別
    public static class Room {
        private final String name, style, desc;
        private final int price;
        private final String bedroomImg, bathroomImg, viewImg, detailImg;

        public Room(String name, String style, int price, String desc,
                    String bedroomImg, String bathroomImg, String viewImg, String detailImg) {
            this.name = name;
            this.style = style;
            this.price = price;
            this.desc = desc;
            this.bedroomImg = bedroomImg;
            this.bathroomImg = bathroomImg;
            this.viewImg = viewImg;
            this.detailImg = detailImg;
        }

        public String getName() { return name; }
        public String getStyle() { return style; }
        public int getPrice() { return price; }
        public String getDesc() { return desc; }
        public String getBedroomImg() { return bedroomImg; }
        public String getBathroomImg() { return bathroomImg; }
        public String getViewImg() { return viewImg; }
        public String getDetailImg() { return detailImg; }
    }

    // 訂房清單項目類別
    public static class BookingItem {
        private final SimpleStringProperty roomName;
        private final SimpleIntegerProperty unitPrice;
        private final SimpleIntegerProperty quantity;

        public BookingItem(String roomName, int unitPrice, int quantity) {
            this.roomName = new SimpleStringProperty(roomName);
            this.unitPrice = new SimpleIntegerProperty(unitPrice);
            this.quantity = new SimpleIntegerProperty(quantity);
        }

        public String getRoomName() { return roomName.get(); }
        public SimpleStringProperty roomNameProperty() { return roomName; }
        public int getUnitPrice() { return unitPrice.get(); }
        public int getQuantity() { return quantity.get(); }
        public SimpleIntegerProperty quantityProperty() { return quantity; }
        public void setQuantity(int quantity) { this.quantity.set(quantity); }
    }

    public static void main(String[] args) {
        // 避免 macOS 硬體加速造成彈出視窗白畫面
        System.setProperty("prism.order", "sw");
        launch(args);
    }
}