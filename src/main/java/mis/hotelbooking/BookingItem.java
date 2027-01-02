package mis.hotelbooking;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;

public class BookingItem {
    private final SimpleStringProperty roomName;
    private final SimpleIntegerProperty unitPrice;
    private final SimpleIntegerProperty quantity;

    public BookingItem(String roomName, int unitPrice, int quantity) {
        this.roomName = new SimpleStringProperty(roomName);
        this.unitPrice = new SimpleIntegerProperty(unitPrice);
        this.quantity = new SimpleIntegerProperty(quantity);
    }

    // 負責計算此房型在小計（單價 × 間數 × 晚數）
    public int calculateSubtotal(int nights) {
        return unitPrice.get() * quantity.get() * nights;
    }

    public String getRoomName() { return roomName.get(); }
    public SimpleStringProperty roomNameProperty() { return roomName; }
    public int getUnitPrice() { return unitPrice.get(); }
    public int getQuantity() { return quantity.get(); }
    public SimpleIntegerProperty quantityProperty() { return quantity; }
    public void setQuantity(int quantity) { this.quantity.set(quantity); }
}