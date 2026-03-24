package user.domain.value;


import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class OrderLocationDTO {
    private String orderId;
    private String livreurId;
    private String latitude;
    private String longitude;


}
