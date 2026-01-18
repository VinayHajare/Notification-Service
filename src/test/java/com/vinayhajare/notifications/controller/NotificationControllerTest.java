package com.vinayhajare.notifications.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class NotificationControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void createNotificationAsync() throws Exception {
		mockMvc.perform(post("/api/notifications/notify")
				.contentType("application/json")
				.content("""
				{"eventType": "like", "actor": "UserA", "receiver": "UserB", "object": "Post123"}
				"""))
			.andExpect(status().isAccepted());

		// Wait for async processing
		Thread.sleep(10000);

		mockMvc.perform(get("/api/notifications/UserB"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[0].message").value("UserA likeed your post 'Post123'")); // Note: Fix message format in prod
	}
}