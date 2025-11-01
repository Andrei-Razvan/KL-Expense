package uk.lset.lambda;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.CognitoUserPoolPostConfirmationEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PostConfirmationHandler implements RequestHandler<CognitoUserPoolPostConfirmationEvent, CognitoUserPoolPostConfirmationEvent> {

    private static final Logger logger = LoggerFactory.getLogger(PostConfirmationHandler.class);
    private static final ObjectMapper mapper = new ObjectMapper();

    //create SQS client in Lambda region
    private final SqsClient sqsClient = SqsClient.builder()
            .region(Region.of(System.getenv().getOrDefault("AWS_REGION", "us-east-1"))).build();

    Map<String, String> payload = new HashMap<>();


    @Override
    public CognitoUserPoolPostConfirmationEvent handleRequest(CognitoUserPoolPostConfirmationEvent event, Context context) {
        try {

            if (!"PostConfirmation_ConfirmSignUp".equals(event.getTriggerSource())) {
                logger.info("Skipping post confirmation for source: {}", event.getTriggerSource());
                return event;
            }
            //Queue URL- env var for lambda
            String queueUrl = System.getenv("QUEUE_URL");
            if (queueUrl == null || queueUrl.isBlank()) {
                logger.error("SQS_URL environment variable not set");
                return event; //return event to Cognito
            }


            payload = getMap(event);

            String body = mapper.writeValueAsString(payload);

            //send message in SQS
            SendMessageRequest.Builder requestBuilder = SendMessageRequest.builder()
                    .queueUrl(queueUrl).messageBody(body)
                    .messageGroupId("PostConfirmation_ConfirmSignUp")
                    .messageDeduplicationId(UUID.randomUUID().toString());
            if (queueUrl.endsWith(".fifo")) {
                requestBuilder = requestBuilder.messageGroupId("user-signups")
                        .messageDeduplicationId(event.getUserName());
            }
            sqsClient.sendMessage(requestBuilder.build());
            logger.info("PostConfirmationHandler sent message: {}", payload.get("email"));
        }catch (Exception e) {
            logger.error("PostConfirmationHandler error: {}", e.getMessage(),e);
        }
        return event;
    }

    private static Map<String, String> getMap(CognitoUserPoolPostConfirmationEvent event) {
        Map<String, String> attributes = event.getRequest().getUserAttributes();
        String email = attributes.get("email");
        String firstName = attributes.get("given_name");
        String lastName = attributes.get("family_name");
        String verifiedEmail = attributes.get("email_verified");

        //payload for queue

        Map<String, String> payload = new HashMap<>();
        payload.put("username", event.getUserName());
        payload.put("email", email);
        payload.put("firstName", firstName);
        payload.put("lastName", lastName);
        payload.put("verifiedEmail", verifiedEmail);
        return payload;
    }
}
