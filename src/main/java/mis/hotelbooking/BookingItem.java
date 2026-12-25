package mis.hotelbooking;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;

public class BookingItem {
    private final SimpleStringProperty name;
    private final SimpleIntegerProperty price;
    private final SimpleIntegerProperty qty;

    public BookingItem(String name, int price, int qty) {
        this.name = new SimpleStringProperty(name);
        this.price = new SimpleIntegerProperty(price);
        this.qty = new SimpleIntegerProperty(qty);
    }

    public String getName() { return name.get(); }
    public SimpleStringProperty nameProperty() { return name; }

    public int getPrice() { return price.get(); }
    public SimpleIntegerProperty priceProperty() { return price; }

    public int getQty() { return qty.get(); }
    public void setQty(int qty) { this.qty.set(qty); }
    public SimpleIntegerProperty qtyProperty() { return qty; }

    public int getSubtotal() { return price.get() * qty.get(); }
}