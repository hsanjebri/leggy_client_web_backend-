package restaurant.domain.model;

import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class Ingredient extends BaseAuditDomain {

    private String id;

    private String name;

    private Category category;
    private String createdby;
    private String restaurantId;
    private String productId;

    public String getCategoryId() {
        return category != null ? category.getId() : null;
    }

}
