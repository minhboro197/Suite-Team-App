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
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Request;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.text.DecimalFormat;
import java.time.Duration;
import java.util.ArrayList;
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
        } catch (S3Exception e){
            System.err.println("S3 Error: " + e.awsErrorDetails().errorMessage());
            throw e;
        }
    }

    public String presignedGetObject(
            String bucketName,
            String objectKey,
            int expirationMinutes
    ){
        AwsBasicCredentials awsCreds = AwsBasicCredentials.create(
                accessKey,
                accessSecret
        );
        try (S3Presigner presigner = S3Presigner.builder()
                .region(Region.AP_SOUTHEAST_1)
                .credentialsProvider(StaticCredentialsProvider.create(awsCreds))
                .build()) {
            GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(objectKey)
                    .build();
            GetObjectPresignRequest getObjectPresignRequest = GetObjectPresignRequest.builder()
                    .signatureDuration(Duration.ofMinutes(expirationMinutes))
                    .getObjectRequest(getObjectRequest)
                    .build();
            PresignedGetObjectRequest presignedGetObjectRequest =
                    presigner.presignGetObject(getObjectPresignRequest);
            return presignedGetObjectRequest.url().toString();
        }catch (S3Exception e){
            System.err.println("S3 Error: " + e.awsErrorDetails().errorMessage());
            throw e;
        }
    }

    private static String formatFileSize(long bytes) {
        // Handle edge cases for 0 or negative values
        if (bytes <= 0) return "0 B";

        // Array of units based on magnitude
        final String[] units = new String[] { "B", "KB", "MB", "GB", "TB", "PB" };

        // Calculate the magnitude (0 = B, 1 = KB, 2 = MB, etc.)
        int digitGroups = (int) (Math.log10(bytes) / Math.log10(1024));

        // Divide the bytes by the appropriate power of 1024 and format
        double size = bytes / Math.pow(1024, digitGroups);

        // Format to 1 decimal place (e.g., "1.5 MB")
        return new DecimalFormat("#,##0.#").format(size) + " " + units[digitGroups];
    }

    public List<FileDetails> getPresignedUrlToListObject(FileRequestDto fileRequestDto){
        AwsBasicCredentials awsCreds = AwsBasicCredentials.create(
                accessKey,
                accessSecret
        );
        List<FileDetails> objects = new ArrayList<>();
        try (S3Client s3Client = S3Client.builder()
                .region(Region.AP_SOUTHEAST_1)
                .credentialsProvider(StaticCredentialsProvider.create(awsCreds))
                .build()) {

            ListObjectsV2Request listRequest = ListObjectsV2Request.builder()
                    .bucket("suiteteam")
                    .prefix(fileRequestDto.getDirectory()) // test whole bucket
                    .build();
            s3Client.listObjectsV2Paginator(listRequest).stream()
                    .flatMap(response -> response.contents().stream())
                    .forEach(s3Object -> {
                        FileDetails fileDetails = new FileDetails();
                        fileDetails.setName(s3Object.key().substring(s3Object.key().lastIndexOf('/') + 1));

                        fileDetails.setSize(formatFileSize(s3Object.size()));
                        fileDetails.setDate(s3Object.lastModified());
                         objects.add(fileDetails);
                    });

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return objects;
    }

}
