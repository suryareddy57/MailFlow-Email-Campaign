package com.example.MailFlowEmailCampaign;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Component;

@Component
public class CsvReader {

	public List<Recipient> readRecipients(InputStream inputStream) throws Exception {
		List<Recipient> recipients = new ArrayList<>();
		Set<String> emailSet = new HashSet<>();

		try (Reader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);

				CSVParser parser = CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).get()
						.parse(reader)) {
			Set<String> headers = new HashSet<>();

			for (String header : parser.getHeaderMap().keySet()) {
				headers.add(header.trim().toLowerCase());
			}

			if (!headers.contains("name") || !headers.contains("email")) {
				throw new IllegalArgumentException("CSV must contain name and email columns");
			}

			for (CSVRecord record : parser) {

				String name = record.get("name").trim();
				String email = record.get("email").trim();

				if (!name.isEmpty() && !email.isEmpty()) {

					if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
						continue;
					}

					if (emailSet.contains(email.toLowerCase())) {
						continue;
					}

					Recipient recipient = new Recipient(name, email);
					recipients.add(recipient);

					emailSet.add(email.toLowerCase());

				}
			}

		}
		return recipients;

	}

}
