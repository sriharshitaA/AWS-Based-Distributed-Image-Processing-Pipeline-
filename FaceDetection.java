package com.example;

import com.amazonaws.services.rekognition.AmazonRekognition;
import com.amazonaws.services.rekognition.AmazonRekognitionClientBuilder;
import com.amazonaws.services.rekognition.model.DetectFacesRequest;
import com.amazonaws.services.rekognition.model.DetectFacesResult;
import com.amazonaws.services.rekognition.model.FaceDetail;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.s3.model.GetObjectRequest;
import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.AmazonSQSClientBuilder;
import com.amazonaws.services.sqs.model.SendMessageRequest;

import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.List;

public class FaceDetection {

    public static void main(String[] args) {

        AmazonS3 s3Client = AmazonS3ClientBuilder.defaultClient();
        AmazonRekognition rekognitionClient = AmazonRekognitionClientBuilder.defaultClient();
        AmazonSQS sqsClient = AmazonSQSClientBuilder.defaultClient();

        String bucketName = "cs643-sp25-project1";
        String queueUrl = "https://sqs.us-east-1.amazonaws.com/397779943644/SQSQueue";

        for (int image = 1; image <= 10; image++) {

            String imageName = image + ".jpg";

            try {
                GetObjectRequest request = new GetObjectRequest(bucketName, imageName);
                S3Object s3Object = s3Client.getObject(request);
                InputStream objectData = s3Object.getObjectContent();

                byte[] imageBytes = new byte[(int) s3Object.getObjectMetadata().getContentLength()];
                objectData.read(imageBytes);
                ByteBuffer imageBuffer = ByteBuffer.wrap(imageBytes);

                DetectFacesRequest detectFacesRequest = new DetectFacesRequest()
                        .withImage(new com.amazonaws.services.rekognition.model.Image().withBytes(imageBuffer));
                DetectFacesResult detectFacesResult = rekognitionClient.detectFaces(detectFacesRequest);
                List<FaceDetail> faceDetails = detectFacesResult.getFaceDetails();

                for (FaceDetail face : faceDetails) {
                    if (face.getConfidence().floatValue() > 75) {
                        sqsClient.sendMessage(new SendMessageRequest(queueUrl, imageName));
                        System.out.println("Face Detected in " + imageName + ". Sent to SQS");
                        break;
                    }
                }
            } catch (Exception e) {
                System.err.println("Error processing " + imageName + ": " + e.getMessage());
            }
        }

        // Send a message to indicate completion
        sqsClient.sendMessage(new SendMessageRequest(queueUrl, "-1"));
        System.out.println("Finished processing images. Sent -1 to SQS.");

        s3Client.shutdown();
        rekognitionClient.shutdown();
        sqsClient.shutdown();
    }
}