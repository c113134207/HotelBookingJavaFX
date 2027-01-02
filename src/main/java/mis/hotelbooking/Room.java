package mis.hotelbooking;

public class Room {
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