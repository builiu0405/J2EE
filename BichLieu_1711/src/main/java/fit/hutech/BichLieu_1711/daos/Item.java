package fit.hutech.BichLieu_1711.daos;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Item {
private Long bookId;
private String bookName;
private double price;
private int quantity;
}