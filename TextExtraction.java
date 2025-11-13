package com.example;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.s3.model.GetObjectRequest;
import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.AmazonSQSClientBuilder;
import com.amazonaws.services.sqs.model.DeleteMessageRequest;
import com.amazonaws.services.sqs.model.Message;
import com.amazonaws.services.sqs.model.ReceiveMessageRequest;
import com.amazonaws.services.textract.AmazonTextract;
import com.amazonaws.services.textract.AmazonTextractClientBuilder;
import com.amazonaws.services.textract.model.AnalyzeDocumentRequest;
import com.amazonaws.services.textract.model.AnalyzeDocumentResult;
import com.amazonaws.services.textract.model.Block;

import java.io.FileWriter;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.List;

public class TextExtraction {

    public static void main(String[] args) {
        AmazonS3 s3Client = AmazonS3ClientBuilder.defaultClient();
        AmazonSQS sqsClient = AmazonSQSClientBuilder.defaultClient();
        AmazonTextract textractClient = AmazonTextractClientBuilder.defaultClient();

        String bucketName = "cs643-sp25-project1";
        String queueUrl = "https://sqs.us-east-1.amazonaws.com/397779943644/SQSQueue";
        String outputFileName = "/home/ec2-user/output.txt";

        try (FileWriter writer = new FileWriter(outputFileName, true)) {
            while (true) {
                ReceiveMessageRequest receiveMessageRequest = new ReceiveMessageRequest(queueUrl)
                        .withMaxNumberOfMessages(5);
                List<Message> messages = sqsClient.receiveMessage(receiveMessageRequest).getMessages();

                if (!messages.isEmpty()) {
                    Message message = messages.get(0);
                    String imageIndex = message.getBody();

                    System.out.println("Received message: " + imageIndex);

                    if (imageIndex.equals("-1")) {
                        System.out.println("Finished processing all images.");
                        break;
                    }

                    try {
                        int index = Integer.parseInt(imageIndex.split("\\.")[0]); // Extract and parse the numeric part
                        String imageName = imageIndex; // Use the original image name

                        System.out.println("Processing image: " + imageName);

                        GetObjectRequest request = new GetObjectRequest(bucketName, imageName);
                        S3Object s3Object = s3Client.getObject(request);
                        InputStream objectData = s3Object.getObjectContent();
                        byte[] imageBytes = new byte[(int) s3Object.getObjectMetadata().getContentLength()];
                        objectData.read(imageBytes);
                        ByteBuffer imageBuffer = ByteBuffer.wrap(imageBytes);

                        AnalyzeDocumentRequest analyzeDocumentRequest = new AnalyzeDocumentRequest()
                                .withDocument(
                                        new com.amazonaws.services.textract.model.Document().withBytes(imageBuffer))
                                .withFeatureTypes("FORMS");
                        AnalyzeDocumentResult analyzeDocumentResult = textractClient
                                .analyzeDocument(analyzeDocumentRequest);
                        List<Block> blocks = analyzeDocumentResult.getBlocks();

                        StringBuilder extractedText = new StringBuilder();
                        for (Block block : blocks) {
                            if (block.getBlockType().equals("LINE")) { // We only want lines of text
                                extractedText.append(block.getText()).append(" ");
                            }
                        }

                        String text = extractedText.toString().trim();

                        if (!text.isEmpty()) {
                            writer.write(imageName + ": " + text + "\n");
                            writer.flush();
                            System.out.println("Processed " + imageName + ": " + text);
                        } else {
                            System.out.println("No text extracted from " + imageName);
                        }
                    } catch (NumberFormatException e) {
                        System.err.println("Error parsing image index: " + e.getMessage());
                    } catch (Exception e) {
                        System.err.println("Error processing " + imageIndex + ": " + e.getMessage());
                    } finally {
                        sqsClient.deleteMessage(new DeleteMessageRequest(queueUrl, message.getReceiptHandle()));
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error writing to output file: " + e.getMessage());
        }

        System.out.println("Finished processing all images.");

        // Close connections
        s3Client.shutdown();
        sqsClient.shutdown();
        textractClient.shutdown();
    }
}