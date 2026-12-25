package mis.hotelbooking;

public class Room {
    private final String name;
    private final String style;       // 房間風格
    private final int price;
    private final String desc;        // 房間特色描述
    
    // 多角度圖片檔名
    private final String bedroomImg;  // 臥室全景
    private final String bathroomImg; // 衛浴空間
    private final String viewImg;     // 落地窗景觀
    private final String detailImg;   // 設施細節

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

    // Getters
    public String getName() { return name; }
    public String getStyle() { return style; }
    public int getPrice() { return price; }
    public String getDesc() { return desc; }
    public String getBedroomImg() { return bedroomImg; }
    public String getBathroomImg() { return bathroomImg; }
    public String getViewImg() { return viewImg; }
    public String getDetailImg() { return detailImg; }
}