package com.arit.common.encryption.contoller;

import com.arit.common.encryption.config.EncryptionFilePathsConfig;
import com.arit.common.encryption.service.EncryptionService;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/api/encryption")
public class EncryptionController {

	private final EncryptionService encryptionService;
	
	private final EncryptionFilePathsConfig filePathsConfig;

//	private static final String JAR_FILE_PATH = "libs/common-utils-0.0.1-SNAPSHOT.jar";
//	
//	private static final String JAR_FILE_PATH_DOTNET = "libs/CommEncDecLib 1.dll";
//	
//	private static final String ZIP_FILE_PATH_TYPESCRIPT = "libs/SecurityBuildFile.zip";

	public EncryptionController(EncryptionService encryptionService, EncryptionFilePathsConfig filePathsConfig) {
		this.encryptionService = encryptionService;
		this.filePathsConfig = filePathsConfig;
	}

	@GetMapping("/versions")
	public ResponseEntity<List<String>> getAvailableVersions() {
		return ResponseEntity.ok(encryptionService.getAvailableVersions());
	}

	@PostMapping("/encrypt")
	public ResponseEntity<Map<String, String>> doEncrypt(@RequestBody Map<String, String> request) {
		String version = request.get("version");
		String secretKey = request.get("secretKey");
		String salt = request.get("salt");
		String textToEncrypt = request.get("text");

		if (version == null || secretKey == null || salt == null || textToEncrypt == null) {
			return ResponseEntity.badRequest()
					.body(Map.of("error", "All fields (version, secretKey, salt, text) are required."));
		}

		String encryptedText = encryptionService.encrypt(version, secretKey, salt, textToEncrypt);
		return ResponseEntity.ok(Map.of("encryptedText", encryptedText));
	}

	@PostMapping("/decrypt")
	public ResponseEntity<Map<String, String>> doDecrypt(@RequestBody Map<String, String> request) {
		String version = request.get("version");
		String secretKey = request.get("secretKey");
		String salt = request.get("salt");
		String encryptedText = request.get("encryptedText");

		if (version == null || secretKey == null || salt == null || encryptedText == null) {
			return ResponseEntity.badRequest()
					.body(Map.of("error", "All fields (version, secretKey, salt, encryptedText) are required."));
		}

		String decryptedText = encryptionService.decrypt(version, secretKey, salt, encryptedText);
		return ResponseEntity.ok(Map.of("decryptedText", decryptedText));
	}

//	@GetMapping("/download-jar")
//	public ResponseEntity<Resource> downloadJar() {
//		Resource resource = new FileSystemResource(JAR_FILE_PATH);
//		return ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM)
//				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"common-utils-0.0.1-SNAPSHOT.jar\"")
//				.body(resource);
//	}
//	
//	@GetMapping("/download-dll")
//	public ResponseEntity<Resource> downloaddll(){
//		Resource resource = new FileSystemResource(JAR_FILE_PATH_DOTNET);
//		return ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM)
//				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\" CommEncDecLib 1.dll\"")
//				.body(resource);
//	}
//	
//	@GetMapping("/download-zip")
//	public ResponseEntity<Resource> downloadzip(){
//		Resource resource = new FileSystemResource(ZIP_FILE_PATH_TYPESCRIPT);
//		return ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM)
//				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\" SecurityBuildFile.zip\"")
//				.body(resource);
//	}
	
	@GetMapping("/download-jar")
	public ResponseEntity<Resource> downloadJar() {
		return downloadFile(filePathsConfig.getJar(), "common-utils-0.0.1-SNAPSHOT.jar");
	}

	@GetMapping("/download-dll")
	public ResponseEntity<Resource> downloadDll() {
		return downloadFile(filePathsConfig.getDll(), "CommEncDecLib 1.dll");
	}

	@GetMapping("/download-zip")
	public ResponseEntity<Resource> downloadZip() {
		return downloadFile(filePathsConfig.getZip(), "SecurityBuildFile.zip");
	}
	
	private ResponseEntity<Resource> downloadFile(String path, String filename) {
		Resource resource = new FileSystemResource(path);
		if (!resource.exists()) {
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM)
				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"").body(resource);
	}
}
