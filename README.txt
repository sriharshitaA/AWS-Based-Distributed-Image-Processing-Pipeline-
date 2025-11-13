IMPORTANT

please rename the pom_face.xml to pom.xml and pom_text.xml to pom.xml before compiling and executing



YOUTUBE LINK OF COMPILATION & EXECUTION

Go to "https://youtu.be/oK_a5CvWgJw" for the step by step process on execution.

STEPS TO RUN THE APPLICATION

Creation - steps 1 to 9
Execution - steps 10 to 15

1. open AWS lab and start a session.
2. Get the AWS CLI credentials every time, for compiling the application as the keys expire every time you end the session.
3. Create EC2 instances one for face recognition which uses AWS Rekognition service and the other one is for extracting the text using AWS Textract.
4. While creating make sure to put these 2 instances under the same security group and also choose Linux AMI for both, enable HTTP and other options to make sure only you can access those instances.
5. Go to the EC2 instances created before and connect to one of them to get started(using the scp command after choosing "connect" on one of the instances).
6. To connect open the command prompt and run as an administrator for each instance seperately.
7. After connecting copy the SSH Client key to connect the CLI to the instances.
8.After successfully connecting, we can export the keys from AWS CLI in AWS details in the labs(step 2).
9.Create an SQS for storing the images from AWS Rekognition and giving out the index to the AWS Textract.
10.Download the Apache maven. Set the Environment variables for $M2_HOME and the $JAVA_HOME. Go to the folder "face-detection-project" and "text-extraction-project" to get started, face-detection-project will have the java code for the FaceDetection application which also contains the dependencies required stored in the pom.xml file. Similarly, the TextExtraction is the java code for the Text Extraction and appending to output.txt .
11.Now start with the command "mvn clean package" or "mvn clean compile"(can use either one) which cleans the environment and starts converting the source code into byte code.
12.Start with the first step which is Face Detection for the Maven project to be compiled use the command "mvn exec:java -Dexec.mainClass=com.example.FaceDetection" which goes to the com.example which is the Maven project fetches the FaceDetection.java and compiles it efficiently or just run the jar file which is created by specifying the manifest in your pom.xml file.
13. We will be able to see the results of compilation and the data is being sent to the SQS(created in step 9).
14.Now for the Text Extraction step, do the same with "mvn exec:java -Dexec.mainClass=com.example.TextExtraction" which does the same compilation and gets the data from the SQS and appends the results to the output.txt file.
15.Now to see the results type "cat /home/ec2-user/output.txt" the extracted text with the face is displayed as text.

