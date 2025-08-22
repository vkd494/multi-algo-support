$(document).ready(function() {
	// Function to check if Java is selected
	/*function isJavaSelected() {
		return $("#languageDropdown").val() === "Java17";
	}*/
	function getBackendUrl() {
		let version = $("#languageDropdown").val();
		switch (version) {
			case "Java17":
				return "http://localhost:8080";
			case "Java1.8":
				return "http://localhost:8086";
			case "Java21":
				return "http://localhost:8083";
			default:
				return null;
		}
	}



	$("#encryptBtn").click(function() {
		let backendUrl = getBackendUrl();
		if (!backendUrl) return;

		/*if (!isJavaSelected()) {
			alert("Please select 'Java' to proceed.");
			return;
		}*/
		let requestData = {
			version: $("#versionDropdown").val(),
			text: $("#plainText").val(),
			secretKey: $("#encryptKeyInput").val(),
			salt: $("#encryptSaltInput").val()
		};

		$.ajax({
			url: backendUrl + "/api/encryption/encrypt",
			type: "POST",
			contentType: "application/json",
			data: JSON.stringify(requestData),
			success: function(response) {
				$("#encryptedText").val(response.encryptedText);
				if (response && response.encryptedText) {
					$("#encryptedText").val(response.encryptedText);
				} else {
					alert("Encryption successful but response format is incorrect.");
				}
			},
			error: function(xhr, status, error) {
				console.error("Encryption Error:", status, error);
				alert("Encryption failed! Please check the input and try again.");
			}
		});
	});

	$("#decryptBtn").click(function() {
		/*if (!isJavaSelected()) {
			alert("Please select 'Java' to proceed.");
			return;
		}*/
		let backendUrl = getBackendUrl();
		if (!backendUrl) return;

		let requestData = {
			version: $("#versionDropdown").val(),
			encryptedText: $("#cipherText").val(),
			secretKey: $("#decryptKeyInput").val(),
			salt: $("#decryptSaltInput").val()
		};

		$.ajax({
			url: backendUrl + "/api/encryption/decrypt",
			type: "POST",
			contentType: "application/json",
			data: JSON.stringify(requestData),
			success: function(response) {
				$("#decryptedText").val(response.decryptedText);
			},
			error: function(xhr, status, error) {
				console.error("Decryption Error:", status, error);
				alert("Decryption failed! Please check the input and try again.");
			}
		});
	});

	// Handle JAR download
	$("#languageDropdown").change(function() {
		if ($(this).val() === "Java17") {
			$("#downloadJar").click(function() {
				let backendUrl = getBackendUrl();
				if (!backendUrl) return;
				window.location.href = backendUrl + "/api/encryption/download-jar";
			});
		}
	});

	$("#languageDropdown").change(function() {
		let backendUrl = getBackendUrl();
		if (!backendUrl) return;

		$.ajax({
			url: backendUrl + "/api/encryption/versions",
			type: "GET",
			success: function(data) {
				let dropdown = $("#versionDropdown");
				dropdown.empty();
				$.each(data, function(index, value) {
					dropdown.append($("<option></option>").text(value).val(value));
				});
			},
			error: function(xhr, status, error) {
				console.error("Error fetching versions:", status, error);
				alert("Failed to load versions.");
			}
		});
	});
});





/*$(document).ready(function() {

	function isDotNetSelected() {
		return $("#languageDropdown").val() === ".NET";
	}

	$("#encryptBtn").click(function() {
		if (!isDotNetSelected()) {
			return;
		}
		let requestData = {
			version: $("#versionDropdown").val(),
			textToEncrypt: $("#plainText").val(),
			secretKey: $("#encryptKeyInput").val(),
			salt: $("#encryptSaltInput").val()
		};

		$.ajax({
			url: "https://apimdev.anandrathi.com:6442/api/EncryptDecrypt/encrypt",
			type: "POST",
			contentType: "application/json",
			data: JSON.stringify(requestData),
			success: function(response) {
				console.log(response);
				$("#encryptedText").val(response.encryptedText);
			},
			error: function(xhr, status, error) {
				console.error("Error:", error);
				alert("Encryption failed! " + xhr.responseText);
			}
		});
	});
*/
$(document).ready(function() {

	function isDotNetSelected() {
		return $("#languageDropdown").val() === ".NET";
	}

	$("#encryptBtn").click(function() {
		if (!isDotNetSelected()) {
			return;
		}

		let requestData = {
			version: $("#versionDropdown").val(),
			textToEncrypt: $("#plainText").val(),
			secretKey: $("#encryptKeyInput").val(),
			salt: $("#encryptSaltInput").val()
		};

		$.ajax({
			url: "https://apimdev.anandrathi.com:6442/api/EncryptDecrypt/encrypt",
			type: "POST",
			contentType: "application/json",
			data: JSON.stringify(requestData),
			dataType: "text", // Expect plain text response
			success: function(response) {
				console.log("Encryption successful:", response);

				// Directly use response since it's a plain string
				if (response) {
					$("#encryptedText").val(response);
				} else {
					alert("Encryption successful but response format is incorrect.");
				}
			},
			error: function(xhr, status, error) {
				console.error("Error:", xhr.status, error);
				alert("Encryption failed! " + (xhr.responseText || "Unknown error"));
			}
		});
	});


	$("#decryptBtn").click(function() {
		if (!isDotNetSelected()) {
			/*alert("Please select '.NET' to proceed.");*/
			return;
		}
		let requestData = {
			version: $("#versionDropdown").val(),
			encryptedText: $("#encryptedText").val(),
			secretKey: $("#encryptKeyInput").val(),
			salt: $("#encryptSaltInput").val()
		};

		$.ajax({
			url: "https://apimdev.anandrathi.com:6442/api/EncryptDecrypt/decrypt",
			type: "POST",
			contentType: "application/json",
			data: JSON.stringify(requestData),
			dataType: "text", // Expect plain text response
			success: function(response) {
				console.log("Decryption successful:", response);

				// Directly use response since it's a plain string
				if (response) {
					$("#decryptedText").val(response);
				} else {
					alert("Decryption successful but response format is incorrect.");
				}
			},
			error: function(xhr, status, error) {
				console.error("Error:", xhr.status, error);
				alert("Decryption failed! " + (xhr.responseText || "Unknown error"));
			}
		});
	});

	$("#languageDropdown").change(function() {
		if ($(this).val() === ".NET") {
			$("#downloadJar").click(function() {
				window.location.href = "/api/encryption/download-dll";
			});
		}
	});

	// Handle Version Fetching only when .NET is selected
	$("#languageDropdown").change(function() {
		if (isDotNetSelected()) {
			$.get("/api/encryption/versions", function(data) {
				let dropdown = $("#versionDropdown");
				dropdown.empty();
				$.each(data, function(index, value) {
					dropdown.append($("<option></option>").text(value).val(value));
				});
			});
		} else {
			$("#versionDropdown").empty();
		}
	});
});

/*$(document).ready(function() {

	function isTypeScriptSelected() {
		return $("#languageDropdown").val() === "TypeScript/Js";
	}
	$("#downloadJar").click(function() {
		window.location.href = "/api/encryption/download-zip";
	});
});*/

$(document).ready(function() {

	$("#languageDropdown").change(function() {
		if ($(this).val() === "TypeScript/Js") {
			alert("Only the library can be downloaded. Encryption and decryption are not supported yet.");
			$("#encryptBtn, #decryptBtn").prop("disabled", true);
			$("#downloadJar").click(function() {
				window.location.href = "/api/encryption/download-zip";
			});
		} else {
			// Enable Encrypt and Decrypt buttons when another language is selected
			$("#encryptBtn, #decryptBtn").prop("disabled", false);
		}
		/*$("#downloadJar").click(function() {
			window.location.href = "/api/encryption/download-zip";
		});*/
	});
});
$("#languageDropdown").change(function() {
	$("#plainText, #encryptKeyInput, #encryptSaltInput, #encryptedText").val("");
	$("#cipherText, #decryptKeyInput, #decryptSaltInput, #decryptedText").val("");
});
