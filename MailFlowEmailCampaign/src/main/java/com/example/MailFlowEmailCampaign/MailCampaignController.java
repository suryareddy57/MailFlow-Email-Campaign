package com.example.MailFlowEmailCampaign;

import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/api/campaign")
public class MailCampaignController {

	private EmailCampaignService emailCampaignService = null;
	private CsvReader csvReader = new CsvReader();

	public MailCampaignController(EmailCampaignService emailCampaignService, CsvReader csvReader) {
		this.emailCampaignService = emailCampaignService;
		this.csvReader = csvReader;
	}

	@Operation(summary = "Send Personalized Email Campaign", description = "Upload a CSV file containing recipient names and email addresses, provide an email subject and message, and send personalized emails to all valid recipients.")
	@PostMapping(value = "/send", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public CampaignResult sendCampaign(@RequestParam("file") MultipartFile file,
			@RequestParam(value = "subject", required = false) String subject,
			@RequestParam(value = "message", required = false) String message) throws Exception {

		if (file.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Please upload a CSV file");
		}

		String fileName = file.getOriginalFilename();

		if (fileName == null || !fileName.toLowerCase().endsWith(".csv")) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only CSV files are allowed");
		}

		if (subject == null || subject.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email subject is required");
		}

		if (message == null || message.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email message is required");
		}

		List<Recipient> recipients = csvReader.readRecipients(file.getInputStream());

		if (recipients.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No valid recipients found in CSV file");
		}

		return emailCampaignService.sendCampaign(recipients, subject, message);
	}

	@Operation(summary = "Get All Campaigns", description = "Retrieve all previously created email campaigns from the MySQL database.")
	@GetMapping("/history")
	public List<CampaignResult> getCampaignHistory() {
		return emailCampaignService.getCampaignHistory();
	}

	@Operation(summary = "Get Campaign by ID", description = "Retrieve the details of a specific email campaign using its unique campaign ID.")
	@GetMapping("/history/{campaignId}")
	public ResponseEntity<?> getCampaignById(@PathVariable String campaignId) {
		return emailCampaignService.getCampaignById(campaignId).<ResponseEntity<?>>map(ResponseEntity::ok).orElseGet(
				() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Campaign not found")));
	}

	@Operation(summary = "Delete Campaign", description = "Delete an existing email campaign permanently from the MySQL database using its campaign ID.")
	@DeleteMapping("/history/{campaignId}")
	public ResponseEntity<Map<String, String>> deleteCampaign(@PathVariable String campaignId) {
		boolean deleted = emailCampaignService.deleteCampaign(campaignId);

		if (!deleted) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Campaign not found"));
		}

		return ResponseEntity.ok(Map.of("message", "Campaign deleted successfully"));
	}

	@Operation(summary = "Update Campaign Name", description = "Update the name of an existing email campaign using its campaign ID.")
	@PutMapping("/history/{campaignId}")
	public ResponseEntity<?> updateCampaignName(@PathVariable String campaignId,
			@RequestParam(required = false) String campaignName) {

		if (campaignName == null || campaignName.isBlank()) {
			return ResponseEntity.badRequest().body(Map.of("message", "Campaign name is required"));
		}

		return emailCampaignService.updateCampaignName(campaignId, campaignName)
				.<ResponseEntity<?>>map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
						.body(Map.of("message", "Campaign not found")));
	}

	@Operation(summary = "Get Campaign History with Pagination", description = "Retrieve campaign history page by page by specifying the page number and page size.")
	@GetMapping("/history/page")
	public Page<CampaignResult> getCampaignHistoryWithPagination(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "5") int size) {

		PageRequest pageable = PageRequest.of(page, size);

		return emailCampaignService.getCampaignHistory(pageable);
	}

	@Operation(summary = "Get Sorted Campaign History", description = "Retrieve campaign history sorted by a selected field in ascending or descending order.")
	@GetMapping("/history/sort")
	public List<CampaignResult> getSortedCampaignHistory(@RequestParam(defaultValue = "campaignDate") String sortBy,
			@RequestParam(defaultValue = "desc") String direction) {

		return emailCampaignService.getSortedCampaignHistory(sortBy, direction);
	}

	@ExceptionHandler(ResponseStatusException.class)
	public ResponseEntity<Map<String, String>> handleException(ResponseStatusException ex) {
		return ResponseEntity.status(ex.getStatusCode()).body(Map.of("message", ex.getReason()));
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<Map<String, String>> handleCsvException(IllegalArgumentException ex) {
		return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
	}
}
