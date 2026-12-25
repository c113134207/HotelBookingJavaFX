package mis.hotelbooking;

import javafx.application.Application;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.Optional;
import java.util.Random;

public class AppHotelBooking extends Application {

    // 定義 4 種截然不同風格與多角度 .jpeg 圖檔的房型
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
                 "sea_bed.jpeg", "sea_bath.jpeg", "sea_view.jpeg", "sea_detail.jpeg")
    };

    private final ObservableList<BookingItem> bookingList = FXCollections.observableArrayList();
    private final TableView<BookingItem> tableView = new TableView<>();
    private final Label lblTotal = new Label("總金額：$0");
    private final CheckBox chkBreakfast = new CheckBox("加購自助早餐 (+$300 / 間)");
    private final CheckBox chkMember = new CheckBox("會員折扣 (9折)");
    private final DatePicker dateCheckIn = new DatePicker(LocalDate.now());
    private int nights = 1;
    private final Label lblNights = new Label("1 晚");

    @Override
    public void start(Stage stage) {
        // --- 左側：房型選單卡片區 ---
        GridPane roomGrid = new GridPane();
        roomGrid.setHgap(15);
        roomGrid.setVgap(15);

        int col = 0, row = 0;
        for (Room r : rooms) {
            VBox card = createRoomCard(r);
            roomGrid.add(card, col, row);
            col++;
            if (col == 2) { col = 0; row++; }
        }

        Label lblMenuTitle = new Label("🏨 房型主題選單（點擊看多角度樣式與預訂）");
        lblMenuTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        VBox leftPane = new VBox(12, lblMenuTitle, roomGrid);
        leftPane.setPrefWidth(520);

        // --- 右側：訂房明細表與操作區 ---
        Label lblOrderTitle = new Label("訂房內容（選取列可增減間數或刪除）");
        lblOrderTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        setupTableView();

        Button btnNightMinus = new Button("-");
        Button btnNightPlus = new Button("+");
        btnNightMinus.setOnAction(e -> {
            if (nights > 1) { nights--; lblNights.setText(nights + " 晚"); updateTotal(); }
        });
        btnNightPlus.setOnAction(e -> {
            nights++; lblNights.setText(nights + " 晚"); updateTotal();
        });
        HBox dateBox = new HBox(10, new Label("入住日:"), dateCheckIn, new Label("天數:"), btnNightMinus, lblNights, btnNightPlus);
        dateBox.setAlignment(Pos.CENTER_LEFT);

        Button btnPlus = new Button("+1 間");
        Button btnMinus = new Button("-1 間");
        Button btnDelete = new Button("刪除");
        btnPlus.setStyle("-fx-background-color: #2c7be5; -fx-text-fill: white; -fx-font-weight: bold;");
        btnMinus.setStyle("-fx-background-color: #2c7be5; -fx-text-fill: white; -fx-font-weight: bold;");
        btnDelete.setStyle("-fx-background-color: #e63757; -fx-text-fill: white; -fx-font-weight: bold;");

        btnPlus.setOnAction(e -> {
            BookingItem selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) { selected.setQty(selected.getQty() + 1); tableView.refresh(); updateTotal(); }
        });
        btnMinus.setOnAction(e -> {
            BookingItem selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                if (selected.getQty() > 1) selected.setQty(selected.getQty() - 1);
                else bookingList.remove(selected);
                tableView.refresh(); updateTotal();
            }
        });
        btnDelete.setOnAction(e -> {
            BookingItem selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) { bookingList.remove(selected); updateTotal(); }
        });
        HBox tableBtnBox = new HBox(10, btnPlus, btnMinus, btnDelete);

        chkBreakfast.setOnAction(e -> updateTotal());
        chkMember.setOnAction(e -> updateTotal());

        lblTotal.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #b83b3b;");

        Button btnCheckout = new Button("確認訂房結帳");
        Button btnClear = new Button("清除重填");
        btnCheckout.setStyle("-fx-background-color: #2d7a47; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 18;");
        btnClear.setStyle("-fx-background-color: #5c6b73; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 18;");

        btnCheckout.setOnAction(e -> handleCheckout());
        btnClear.setOnAction(e -> {
            bookingList.clear(); chkBreakfast.setSelected(false); chkMember.setSelected(false);
            nights = 1; lblNights.setText("1 晚"); updateTotal();
        });
        HBox actionBox = new HBox(12, btnCheckout, btnClear);

        VBox rightPane = new VBox(12, lblOrderTitle, dateBox, tableView, tableBtnBox, chkBreakfast, chkMember, lblTotal, actionBox);
        rightPane.setPrefWidth(440);

        HBox root = new HBox(25, leftPane, rightPane);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #f4f3ef;");
        HBox.setHgrow(rightPane, Priority.ALWAYS);

        ScrollPane scrollPane = new ScrollPane(root);
        scrollPane.setFitToWidth(true);

        Scene scene = new Scene(scrollPane, 1024, 620);
        stage.setTitle("飯店主題訂房與多視角預覽系統");
        stage.setScene(scene);
        stage.show();
    }

    private VBox createRoomCard(Room r) {
        ImageView imgView = new ImageView();
        loadImage(imgView, r.getBedroomImg());
        imgView.setFitWidth(220);
        imgView.setFitHeight(135);
        imgView.setPreserveRatio(true);

        StackPane imgBox = new StackPane(imgView);
        imgBox.setPrefSize(220, 135);
        imgBox.setStyle("-fx-background-color: #e6e4de; -fx-background-radius: 6;");

        Label lblStyle = new Label(r.getStyle());
        lblStyle.setStyle("-fx-font-size: 11px; -fx-text-fill: #7f8c8d; -fx-background-color: #f1f2f6; -fx-padding: 2 6; -fx-background-radius: 4;");
        Label lblName = new Label(r.getName());
        lblName.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        Label lblPrice = new Label("$" + r.getPrice() + " / 晚");
        lblPrice.setStyle("-fx-text-fill: #c0392b; -fx-font-weight: bold; -fx-font-size: 13px;");

        Button btnViewMore = new Button("🔍 查看多角度細節 / 預訂");
        btnViewMore.setStyle("-fx-background-color: #e8f4fd; -fx-text-fill: #2c7be5; -fx-font-size: 11px; -fx-font-weight: bold; -fx-background-radius: 4;");
        btnViewMore.setOnAction(e -> showMultiAngleDetail(r));

        VBox card = new VBox(8, imgBox, lblStyle, lblName, lblPrice, btnViewMore);
        card.setPadding(new Insets(10));
        card.setPrefWidth(240);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 8; -fx-border-color: #dcdad3; -fx-border-radius: 8; -fx-cursor: hand;");

        // 點擊卡片或按鈕，彈出多角度展示與預訂視窗
        card.setOnMouseClicked(e -> showMultiAngleDetail(r));

        return card;
    }

    // 彈出多角度細節視窗 (臥室、浴室湯屋、落地窗景觀、設施)
    private void showMultiAngleDetail(Room r) {
        Stage detailStage = new Stage();
        detailStage.initModality(Modality.APPLICATION_MODAL);
        detailStage.setTitle(r.getName() + " - 多角度實景細節");

        TabPane tabPane = new TabPane();

        // 四個多視角分頁
        tabPane.getTabs().add(createImageTab("🛏️ 臥室全景", r.getBedroomImg()));
        tabPane.getTabs().add(createImageTab("🚿 衛浴/湯屋", r.getBathroomImg()));
        tabPane.getTabs().add(createImageTab("🪟 落地窗觀景", r.getViewImg()));
        tabPane.getTabs().add(createImageTab("🔍 客房設施", r.getDetailImg()));

        Label lblTitle = new Label(r.getName());
        lblTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        Label lblStyle = new Label(r.getStyle() + "  |  " + r.getDesc());
        lblStyle.setStyle("-fx-font-size: 12px; -fx-text-fill: #7f8c8d;");
        lblStyle.setWrapText(true);

        Label lblPrice = new Label("價格: $" + r.getPrice() + " / 晚");
        lblPrice.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #c0392b;");

        Button btnBook = new Button("直接預訂此房型");
        btnBook.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 8 20;");
        btnBook.setOnAction(e -> {
            addRoomToOrder(r);
            detailStage.close();
        });

        HBox bottomBox = new HBox(20, lblPrice, btnBook);
        bottomBox.setAlignment(Pos.CENTER_RIGHT);

        VBox contentBox = new VBox(12, lblTitle, lblStyle, tabPane, bottomBox);
        contentBox.setPadding(new Insets(15));
        contentBox.setStyle("-fx-background-color: #faf9f5;");

        Scene scene = new Scene(contentBox, 620, 480);
        detailStage.setScene(scene);
        detailStage.show();
    }

    private Tab createImageTab(String title, String imgName) {
        Tab tab = new Tab(title);
        tab.setClosable(false);
        ImageView view = new ImageView();
        loadImage(view, imgName);
        view.setFitWidth(560);
        view.setFitHeight(260);
        view.setPreserveRatio(true);

        StackPane pane = new StackPane(view);
        pane.setStyle("-fx-background-color: #222; -fx-background-radius: 4;");
        pane.setPadding(new Insets(5));
        tab.setContent(pane);
        return tab;
    }

    private void loadImage(ImageView view, String imgName) {
        try {
            var url = getClass().getResource("/images/" + imgName);
            if (url == null) {
                System.out.println("找不到圖片：/images/" + imgName);
            } else {
                Image img = new Image(url.toExternalForm());
                view.setImage(img);
                if (img.isError()) {
                    System.out.println("圖片讀取失敗：" + imgName + " -> " + img.getException());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void addRoomToOrder(Room r) {
        for (BookingItem item : bookingList) {
            if (item.getName().equals(r.getName())) {
                item.setQty(item.getQty() + 1);
                tableView.refresh();
                updateTotal();
                return;
            }
        }
        bookingList.add(new BookingItem(r.getName(), r.getPrice(), 1));
        updateTotal();
    }

    @SuppressWarnings("unchecked")
    private void setupTableView() {
        TableColumn<BookingItem, String> colName = new TableColumn<>("房型");
        colName.setCellValueFactory(data -> data.getValue().nameProperty());
        colName.setPrefWidth(150);

        TableColumn<BookingItem, Number> colPrice = new TableColumn<>("單價/晚");
        colPrice.setCellValueFactory(data -> data.getValue().priceProperty());
        colPrice.setPrefWidth(85);

        TableColumn<BookingItem, Number> colQty = new TableColumn<>("間數");
        colQty.setCellValueFactory(data -> data.getValue().qtyProperty());
        colQty.setPrefWidth(65);

        TableColumn<BookingItem, Number> colSub = new TableColumn<>("小計/晚");
        colSub.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getSubtotal()));
        colSub.setPrefWidth(90);

        tableView.getColumns().addAll(colName, colPrice, colQty, colSub);
        tableView.setItems(bookingList);
        tableView.setPrefHeight(230);
    }

    private int calculateTotal() {
        int roomSumPerNight = 0;
        int totalRooms = 0;
        for (BookingItem item : bookingList) {
            roomSumPerNight += item.getSubtotal();
            totalRooms += item.getQty();
        }
        int total = roomSumPerNight * nights;
        if (chkBreakfast.isSelected()) total += totalRooms * 300 * nights;
        if (chkMember.isSelected()) total = (int) (total * 0.9);
        return total;
    }

    private void updateTotal() {
        lblTotal.setText("總金額：$" + calculateTotal() + "（共 " + nights + " 晚）");
    }

    private void handleCheckout() {
        if (bookingList.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("提醒");
            alert.setHeaderText("尚未選擇任何房型");
            alert.setContentText("請先點擊房型卡片觀看細節並加入訂房！");
            alert.showAndWait();
            return;
        }

        int finalAmount = calculateTotal();

        Dialog<ButtonType> payDialog = new Dialog<>();
        payDialog.setTitle("線上刷卡付款");
        payDialog.setHeaderText("應付金額：$" + finalAmount + "\n請輸入信用卡資訊完成訂房");

        ButtonType btnPay = new ButtonType("確認付款", ButtonBar.ButtonData.OK_DONE);
        payDialog.getDialogPane().getButtonTypes().addAll(btnPay, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.setPadding(new Insets(20, 100, 10, 10));

        TextField txtCard = new TextField(); txtCard.setPromptText("16 碼數字（不含空格）");
        TextField txtExp = new TextField(); txtExp.setPromptText("MM/YY，例如 08/28");
        TextField txtCvv = new TextField(); txtCvv.setPromptText("背面 3 碼");

        grid.add(new Label("信用卡卡號："), 0, 0);
        grid.add(txtCard, 1, 0);
        grid.add(new Label("有效期限："), 0, 1);
        grid.add(txtExp, 1, 1);
        grid.add(new Label("安全碼 (CVV)："), 0, 2);
        grid.add(txtCvv, 1, 2);

        payDialog.getDialogPane().setContent(grid);

        Optional<ButtonType> result = payDialog.showAndWait();
        if (result.isPresent() && result.get() == btnPay) {
            String cardNum = txtCard.getText().trim().replaceAll("[\\s-]", "");
            String cvv = txtCvv.getText().trim();

            if (!cardNum.matches("\\d{16}") || !cvv.matches("\\d{3}")) {
                Alert err = new Alert(Alert.AlertType.ERROR);
                err.setTitle("付款失敗");
                err.setHeaderText("信用卡格式不正確");
                err.setContentText("請確認卡號為 16 碼數字、安全碼為 3 碼數字！");
                err.showAndWait();
                return;
            }

            String maskedCard = "****-****-****-" + cardNum.substring(12);
            String orderId = "HT" + LocalDate.now().toString().replace("-", "") + "-" + (100 + new Random().nextInt(900));

            Alert success = new Alert(Alert.AlertType.INFORMATION);
            success.setTitle("飯店訂房系統");
            success.setHeaderText("訂單已完成！");
            success.setContentText(
                "訂單編號：" + orderId + "\n" +
                "入住日期：" + dateCheckIn.getValue() + "（共 " + nights + " 晚）\n" +
                "付款卡號：" + maskedCard + "\n" +
                "已刷卡金額：$" + finalAmount
            );
            success.showAndWait();

            bookingList.clear(); chkBreakfast.setSelected(false); chkMember.setSelected(false);
            nights = 1; lblNights.setText("1 晚"); updateTotal();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}