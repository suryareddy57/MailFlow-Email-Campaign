package com.example.MailFlowEmailCampaign;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "campaign_history")
public class CampaignResult {

	@Id
	private String campaignId;
	private int totalRecipients;
	private int successfulEmails;
	private int failedEmails;
	private double successRate;
	private String message;
	private LocalDateTime campaignDate;
	private String campaignName;

	public CampaignResult() {
	}

	public CampaignResult(int totalRecipients, int successfulEmails, int failedEmails, String message) {

		this.totalRecipients = totalRecipients;
		this.successfulEmails = successfulEmails;
		this.failedEmails = failedEmails;
		this.message = message;
		this.campaignId = UUID.randomUUID().toString();
		this.campaignDate = LocalDateTime.now();

		if (totalRecipients > 0) {
			this.successRate = (successfulEmails * 100.0) / totalRecipients;
		} else {
			this.successRate = 0.0;
		}
	}

	public int getTotalRecipients() {
		return totalRecipients;
	}

	public void setTotalRecipients(int totalRecipients) {
		this.totalRecipients = totalRecipients;
	}

	public int getSuccessfulEmails() {
		return successfulEmails;
	}

	public void setSuccessfulEmails(int successfulEmails) {
		this.successfulEmails = successfulEmails;
	}

	public int getFailedEmails() {
		return failedEmails;
	}

	public void setFailedEmails(int failedEmails) {
		this.failedEmails = failedEmails;
	}

	public double getSuccessRate() {
		return successRate;
	}

	public void setSuccessRate(double successRate) {
		this.successRate = successRate;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public String getCampaignId() {
		return campaignId;
	}

	public void setCampaignId(String campaignId) {
		this.campaignId = campaignId;
	}

	public LocalDateTime getCampaignDate() {
		return campaignDate;
	}

	public void setCampaignDate(LocalDateTime campaignDate) {
		this.campaignDate = campaignDate;
	}

	public String getCampaignName() {
		return campaignName;
	}

	public void setCampaignName(String campaignName) {
		this.campaignName = campaignName;
	}

}
