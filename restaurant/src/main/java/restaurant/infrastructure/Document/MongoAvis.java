package restaurant.infrastructure.Document;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "avis-restaurant")
@CompoundIndex(name = "ux_restaurant_user", def = "{'restaurantId':1, 'userId':1}", unique = true)
@Getter
@Setter
public class MongoAvis {
    @Id
    private String id;
    private String restaurantId;
    private String userId;
    private Object score;
    private String comment;
    private Object createdAt;
    private Object updatedAt;

    // Custom getter to handle score conversion from Object to int
    public int getScore() {
        if (score == null) return 0;
        if (score instanceof Integer) return (Integer) score;
        if (score instanceof String) {
            String scoreStr = (String) score;
            // Handle comma decimal separator (e.g., "4,2" -> 4)
            scoreStr = scoreStr.replace(",", ".");
            try {
                return (int) Double.parseDouble(scoreStr);
            } catch (NumberFormatException e) {
                return 0;
            }
        }
        if (score instanceof Double) return ((Double) score).intValue();
        return 0;
    }

    // Custom getter to handle createdAt conversion from Object to Instant
    public Instant getCreatedAt() {
        if (createdAt == null) return null;
        if (createdAt instanceof Instant) return (Instant) createdAt;
        if (createdAt instanceof String) {
            try {
                String dateStr = (String) createdAt;
                // Handle format like "2024-07-08T10:47:41" by adding Z if no timezone
                if (!dateStr.contains("Z") && !dateStr.contains("+") && dateStr.lastIndexOf("-") < 10) {
                    dateStr = dateStr + "Z"; // Assume UTC if no timezone
                }
                return Instant.parse(dateStr);
            } catch (Exception e) {
                return null;
            }
        }
        return null;
    }

    // Custom getter to handle updatedAt conversion from Object to Instant
    public Instant getUpdatedAt() {
        if (updatedAt == null) return null;
        if (updatedAt instanceof Instant) return (Instant) updatedAt;
        if (updatedAt instanceof String) {
            try {
                String dateStr = (String) updatedAt;
                // Handle format like "2024-07-08T10:47:41" by adding Z if no timezone
                if (!dateStr.contains("Z") && !dateStr.contains("+") && dateStr.lastIndexOf("-") < 10) {
                    dateStr = dateStr + "Z"; // Assume UTC if no timezone
                }
                return Instant.parse(dateStr);
            } catch (Exception e) {
                return null;
            }
        }
        return null;
    }
}
