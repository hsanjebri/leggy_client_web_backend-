package restaurant.infrastructure.service;

import lombok.AllArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import restaurant.domain.model.Story;
import restaurant.domain.repository.StoryRepository;
import restaurant.domain.service.CloudinaryService;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Component
@AllArgsConstructor
public class StoryCleanupScheduler {

    private final StoryRepository storyRepository;
    private final CloudinaryService cloudinaryService;

    @Scheduled(fixedRate = 30000) // every 30 seconds for test
    public void cleanupExpiredStories() {
        Instant cutoff = Instant.now().minusSeconds(86400);
        List<Story> expired = storyRepository.findByUploadedAtBefore(cutoff);

        for (Story story : expired) {
            if (story.getS3Key().contains("/stories/")) {
                cloudinaryService.deleteByPublicIdAuto(story.getS3Key());

                storyRepository.deleteById(story.getId());
                System.out.println("✅ Deleted expired story: " + story.getId());
            }
        }
    }
}
