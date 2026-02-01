public class CartItem {
    private Item item;
    private int quantity;

    public CartItem(Item item, int quantity) {
        this.item = item;
        this.quantity = quantity;
    }

    public int getItemTotal() {
        return item.getPrice() * quantity;
    }

    public void display() {
        System.out.println(item.getName() + " x " + quantity + " = Rs." + getItemTotal());
        }

    public String getDetails() {
        return item.getName() + " x " + quantity + " = Rs." + getItemTotal();
    }

    public Item getItem() {
        return item;
    }

    public Object getQuantity() {
        return quantity;
    }
}
