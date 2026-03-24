package restaurant.infrastructure.mapper;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.stereotype.Component;
import org.springframework.data.domain.Pageable;
import restaurant.domain.model.Product;
import restaurant.domain.model.Supplement;
import restaurant.domain.model.Ingredient;
import restaurant.infrastructure.Document.MongoProduct;

import java.util.List;
import java.util.stream.Collectors;


public class ProductMapper {

    public static MongoProduct toMongo(Product domain) {
        if (domain == null) return null;

        MongoProduct mongo = new MongoProduct();
        mongo.setId(domain.getId());
        mongo.setRestaurantId(domain.getRestaurantId());
        mongo.setName(domain.getName());
        mongo.setPricePreCom(domain.getPricePreCom());
        mongo.setPricePostCom(domain.getPricePostCom());
        mongo.setDescription(domain.getDescription());
        mongo.setImageUrl(domain.getImageUrl());
        mongo.setAvailability(domain.getAvailability());
        mongo.setStatus(domain.getStatus());
        mongo.setCreatedby(domain.getCreatedby());
        mongo.setPreptime(domain.getPreptime());
        mongo.setPromotionId(domain.getPromotionId());
        mongo.setAverageRating(domain.getAverageRating());
        mongo.setReviewCount(domain.getReviewCount());

        // DBRef fields
        mongo.setCategory(CategoryMapper.toMongo(domain.getCategory()));
        mongo.setSupplements(domain.getSupplements() != null
                ? domain.getSupplements().stream()
                .map(SupplementMapper::toMongo)
                .collect(Collectors.toList())
                : null);
        mongo.setIngredients(domain.getIngredients() != null
                ? domain.getIngredients().stream()
                .map(IngredientMapper::toMongo)
                .collect(Collectors.toList())
                : null);

        // Raw ID fields for compatibility
        mongo.setCategoryId(domain.getCategory() != null ? domain.getCategory().getId() : null);
        mongo.setSupplementIds(domain.getSupplements() != null
                ? domain.getSupplements().stream().map(Supplement::getId).collect(Collectors.toList())
                : null);
        mongo.setIngredientIds(domain.getIngredients() != null
                ? domain.getIngredients().stream().map(Ingredient::getId).collect(Collectors.toList())
                : null);

        return mongo;
    }

    public static  Product toDomain(MongoProduct mongo) {
        if (mongo == null) return null;

        Product domain = new Product();
        domain.setId(mongo.getId());
        domain.setRestaurantId(mongo.getRestaurantId());
        domain.setName(mongo.getName());
        domain.setPricePreCom(mongo.getPricePreCom());
        domain.setPricePostCom(mongo.getPricePostCom());
        domain.setDescription(mongo.getDescription());
        domain.setImageUrl(mongo.getImageUrl());
        domain.setAvailability(mongo.getAvailability());
        domain.setStatus(mongo.getStatus());
        domain.setCreatedby(mongo.getCreatedby());
        domain.setPreptime(mongo.getPreptime());
        domain.setPromotionId(mongo.getPromotionId());
        domain.setAverageRating(mongo.getAverageRating());
        domain.setReviewCount(mongo.getReviewCount());

        // DBRef fields
        domain.setCategory(CategoryMapper.toDomain(mongo.getCategory()));
        domain.setSupplements(mongo.getSupplements() != null
                ? mongo.getSupplements().stream()
                .map(SupplementMapper::toDomain)
                .collect(Collectors.toList())
                : null);
        domain.setIngredients(mongo.getIngredients() != null
                ? mongo.getIngredients().stream()
                .map(IngredientMapper::toDomain)
                .collect(Collectors.toList())
                : null);

        // Raw ID fields (copied back just in case)
        domain.setCategoryId(mongo.getCategoryId());
        domain.setSupplementIds(mongo.getSupplementIds());
        domain.setIngredientIds(mongo.getIngredientIds());

        return domain;
    }

    public static Page<Product> toDomainPage(Page<MongoProduct> mongoPage, Pageable pageable) {
        List<Product> domainList = mongoPage.getContent()
                .stream()
                .map(ProductMapper::toDomain)
                .collect(Collectors.toList());

        return new PageImpl<>(domainList, pageable, mongoPage.getTotalElements());
    }
}
