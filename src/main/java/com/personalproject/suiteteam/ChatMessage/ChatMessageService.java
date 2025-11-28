package com.personalproject.suiteteam.ChatMessage;

import com.personalproject.suiteteam.Team.Team;
import com.personalproject.suiteteam.Team.TeamRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.time.Duration;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatMessageService {
    @Value("${app.access-key}")
    private String accessKey;
    @Value("${app.access-secret}")
    private String accessSecret;

    private final ChatMessageRepository chatMessageRepository;
    private final TeamRepository teamRepository;
    private final RedisTemplate<String, Object> redisTemplate;

    public ChatMessage save(ChatMessage chatMessage){
        // Check team exists
        Team team = teamRepository.findById(chatMessage.getTeamId())
                .orElseThrow(() -> new IllegalArgumentException("Team not found with id: " + chatMessage.getTeamId()));
        return chatMessageRepository.save(chatMessage);

    }
    public List<ChatMessage> saveAll(List<ChatMessage> chatMessages){
        return chatMessageRepository.saveAll(chatMessages);
    }
    public List<ChatMessage> getAllMessagesForTeam(Integer teamId){
        List<ChatMessage> chatMessages = chatMessageRepository.findAllByTeamIdOrderBySentAt(teamId);
        String cacheKey = "chat:messages:" + teamId;
        List<Object> objects = redisTemplate.opsForList().range(cacheKey,0,-1);
        if (objects != null && !objects.isEmpty()) {
            List<ChatMessage> messages = objects.stream()
                    .map(o -> (ChatMessage) o)
                    .toList();
            chatMessages.addAll(messages);
        }
        return chatMessages;
    }

    public String generatePresignedUploadUrl(
            String bucketName,
            String objectKey,
            int expirationMinutes) {

        AwsBasicCredentials awsCreds = AwsBasicCredentials.create(
                accessKey,
                accessSecret
        );

        // Create S3Presigner
        try (S3Presigner presigner = S3Presigner.builder()
                .region(Region.AP_SOUTHEAST_1)
                .credentialsProvider(StaticCredentialsProvider.create(awsCreds))
                .build()) {

            // Create PutObjectRequest
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(objectKey)
                    .build();

            // Create presign request
            PutObjectPresignRequest presignRequest = PutObjectPresignRequest.builder()
                    .signatureDuration(Duration.ofMinutes(expirationMinutes))
                    .putObjectRequest(putObjectRequest)
                    .build();

            // Generate presigned URL
            PresignedPutObjectRequest presignedRequest =
                    presigner.presignPutObject(presignRequest);

            return presignedRequest.url().toString();
        }
    }
}
