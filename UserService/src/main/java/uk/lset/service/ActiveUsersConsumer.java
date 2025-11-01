package uk.lset.service;


import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.Message;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageRequest;
import uk.lset.config.SqsProperties;
import uk.lset.request.NewUserRequest;

import java.util.List;

@Service
public class ActiveUsersConsumer {

   Logger logger = LoggerFactory.getLogger(ActiveUsersConsumer.class);

    private final SqsClient sqsClient;
    private final String queueUrl;
    private final ObjectMapper objectMapper;
    private final UsersService usersService;


    public ActiveUsersConsumer(SqsClient sqsClient, SqsProperties sqsProperties , UsersService usersService) {
        this.sqsClient = sqsClient;
        this.queueUrl = sqsProperties.getQueueUrl();
        this.objectMapper = new ObjectMapper();
        this.usersService = usersService;
    }

    @Scheduled(fixedRate = 5000)
    public void pollMessage(){
        ReceiveMessageRequest receiveMessageRequest = ReceiveMessageRequest.builder()
                .queueUrl(queueUrl)
                .waitTimeSeconds(10)
                .maxNumberOfMessages(10)
                .build();

        List<Message> messages = sqsClient.receiveMessage(receiveMessageRequest).messages();
        logger.info("Received {} messages", messages.size());
        for (Message message : messages) {
            try {
                NewUserRequest newUserRequest = objectMapper.readValue(message.body(), NewUserRequest.class);
                usersService.addUser(newUserRequest);
                sqsClient.deleteMessage(builder -> builder
                        .queueUrl(queueUrl)
                        .receiptHandle(message.receiptHandle()));
            } catch (Exception e) {
                logger.error("Failed to process message {}: {}", message.messageId(), e.getMessage(), e);
            }
        }
    }
}
