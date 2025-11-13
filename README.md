Spring Boot File Upload API (AES + MD5) - Local MongoDB
=====================================================

Run prerequisites:
- Java 17
- Maven 3.x
- MongoDB running locally (MongoDB Compass can connect to mongodb://localhost:27017)

Quick start:
1. Start MongoDB locally (default port 27017).
2. Build & run:
   cd file-upload-api
   mvn clean package
   mvn spring-boot:run
   # or run the generated jar: java -jar target/file-upload-api-1.0.0.jar

Endpoints:
- POST /api/files/upload  (form-data: file, template=payments|invoice|transactions)
- GET  /api/files/view/{template}  (returns first rows as CSV lines)
- GET  /api/files/download/{template}  (returns decrypted original file)

Notes:
- AES key and IV are in application.properties for demo convenience. Change them before production.
- Uploads saved to folder: uploads/
- Metadata stored in MongoDB collection: file_metadata