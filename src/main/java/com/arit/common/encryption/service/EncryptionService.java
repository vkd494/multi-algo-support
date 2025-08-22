package com.arit.common.encryption.service;

import com.arit.common.encryption.EncryptorFactory;
import com.arit.common.encryption.types.IEncryptor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;

@Service
public class EncryptionService {

//    private static final String JAR_FILE_PATH = "libs/common-utils-0.0.1-SNAPSHOT.jar";

    
    public List<String> getAvailableVersions() {
        return Arrays.asList("1.1", "2.1", "3.1");
    }

    
    public String encrypt(String version, String secretKey, String salt, String textToEncrypt) {
        IEncryptor encryptor = EncryptorFactory.getEncryptor(version, secretKey, salt);
        return encryptor.encrypt(textToEncrypt);
    }

   
    public String decrypt(String version, String secretKey, String salt, String encryptedText) {
        IEncryptor encryptor = EncryptorFactory.getEncryptor(version, secretKey, salt);
        return encryptor.decrypt(encryptedText);
    }

//    // Method to retrieve the JAR file as a Resource for download
//    public Resource getJarFile() throws Exception {
//        Path path = Paths.get(JAR_FILE_PATH);
//        Resource resource = new UrlResource(path.toUri());
//        if (resource.exists() || resource.isReadable()) {
//            return resource;
//        } else {
//            throw new RuntimeException("Unable to read the JAR file.");
//        }
//    }
}
