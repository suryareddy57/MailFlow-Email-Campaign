package com.example.MailFlowEmailCampaign;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CampaignRepository extends JpaRepository<CampaignResult, String> {
	void deleteById(String campaignId);
}
