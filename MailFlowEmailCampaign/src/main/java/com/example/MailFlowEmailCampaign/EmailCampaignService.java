package com.example.MailFlowEmailCampaign;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailCampaignService {

	private final JavaMailSender mailSender;
	private final CampaignRepository campaignRepository;

	@Value("${spring.mail.username}")
	private String senderEmail;

	public EmailCampaignService(JavaMailSender mailSender, CampaignRepository campaignRepository) {
		this.mailSender = mailSender;
		this.campaignRepository = campaignRepository;
	}

	public CampaignResult sendCampaign(List<Recipient> recipients, String subject, String emailTemplate) {

		int success = 0;
		int failed = 0;

		for (Recipient recipient : recipients) {

			try {
				SimpleMailMessage message = new SimpleMailMessage();

				message.setTo(recipient.getEmail());
				message.setFrom("Personalized Email Campaign <" + senderEmail + ">");
				message.setSubject(subject);

				String emailBody = emailTemplate.replace("{name}", recipient.getName());

				message.setText(emailBody);

				mailSender.send(message);

				success++;
			} catch (Exception e) {
				failed++;
				System.out.println("Failed to send email to: " + recipient.getEmail());
			}
		}

		String resultMessage;

		if (failed == 0) {
			resultMessage = "All emails sent successfully";
		} else if (success == 0) {
			resultMessage = "All emails failed to send";
		} else {
			resultMessage = "Campaign completed with some failures";
		}

		CampaignResult result = new CampaignResult(recipients.size(), success, failed, resultMessage);

		campaignRepository.save(result);

		return result;

	}

	public List<CampaignResult> getCampaignHistory() {
		return campaignRepository.findAll();
	}

	public Optional<CampaignResult> getCampaignById(String campaignId) {
		return campaignRepository.findById(campaignId);
	}

	public boolean deleteCampaign(String campaignId) {

		if (!campaignRepository.existsById(campaignId)) {
			return false;
		}

		campaignRepository.deleteById(campaignId);

		return true;
	}

	public Optional<CampaignResult> updateCampaignName(String campaignId, String campaignName) {

		Optional<CampaignResult> optionalCampaign = campaignRepository.findById(campaignId);

		if (optionalCampaign.isEmpty()) {
			return Optional.empty();
		}

		CampaignResult campaign = optionalCampaign.get();

		campaign.setCampaignName(campaignName);

		CampaignResult updatedCampaign = campaignRepository.save(campaign);

		return Optional.of(updatedCampaign);
	}

	public Page<CampaignResult> getCampaignHistory(Pageable pageable) {
		return campaignRepository.findAll(pageable);
	}

	public List<CampaignResult> getSortedCampaignHistory(String sortBy, String direction) {

		Set<String> allowedFields = Set.of("campaignId", "campaignName", "campaignDate", "totalRecipients",
				"successfulEmails", "failedEmails", "successRate");

		if (!allowedFields.contains(sortBy)) {
			throw new IllegalArgumentException("Invalid sorting field: " + sortBy);
		}

		if (!direction.equalsIgnoreCase("asc") && !direction.equalsIgnoreCase("desc")) {

			throw new IllegalArgumentException("Direction must be asc or desc");
		}

		Sort sort;

		if (direction.equalsIgnoreCase("desc")) {
			sort = Sort.by(sortBy).descending();
		} else {
			sort = Sort.by(sortBy).ascending();
		}

		return campaignRepository.findAll(sort);
	}
}
