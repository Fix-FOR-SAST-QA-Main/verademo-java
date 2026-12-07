package com.veracode.verademo.utils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.util.Base64;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;

import com.fasterxml.jackson.databind.ObjectMapper;

public class UserFactory {
	private static final String COOKIE_NAME = "user";

	private static final Logger logger = LogManager.getLogger("VeraDemo:UserFactory");

	public static User createFromRequest(HttpServletRequest req) {
		Cookie cookie = getCookieFromRequestByName(req, COOKIE_NAME);

		if (cookie == null) {
			logger.info("No user cookie");
			return null;
		}

		if (cookie.getValue().isEmpty()) {
			logger.info("User cookie is empty");
			return null;
		}

		try {
			// Decode the Base64 encoded JSON string
			byte[] decodedBytes = Base64.getDecoder().decode(cookie.getValue());
			String jsonString = new String(decodedBytes, StandardCharsets.UTF_8);

			// Parse JSON to UserData object using Jackson
			ObjectMapper mapper = new ObjectMapper();
			UserData userData = mapper.readValue(jsonString, UserData.class);

			// Create User object from UserData
			Timestamp dateCreated = new Timestamp(userData.dateCreated);
			Timestamp lastLogin = userData.lastLogin != null ? new Timestamp(userData.lastLogin) : null;

			User user = new User(userData.userName, userData.passwordHash, dateCreated, lastLogin,
								 userData.blabName, userData.realName);

			// Set the hint if present
			if (userData.hint != null) {
				user.setPasswordHint(userData.hint);
			}

			return user;

		} catch (IOException e) {
			logger.error("Failed to deserialize user from cookie", e);
			e.printStackTrace();
		} catch (Exception e) {
			logger.error("Unexpected error deserializing user", e);
			e.printStackTrace();
		}

		return null;
	}

	private static Cookie getCookieFromRequestByName(HttpServletRequest req, String username) {
		if (req == null) {
			logger.info("No request");
			return null;
		}

		Cookie[] cookies = req.getCookies();

		if (cookies == null) {
			logger.info("No cookies");
			return null;
		}

		for (int i = 0; i < cookies.length; i++) {
			if (cookies[i].getName().equals(username)) {
				return cookies[i];
			}
		}
		return null;
	}

	public static HttpServletResponse updateInResponse(User user, HttpServletResponse response) {
		try {
			// Create UserData object from User
			UserData userData = new UserData();
			userData.userName = user.getUserName();
			userData.passwordHash = user.getPassword();
			userData.hint = user.getPasswordHint();
			userData.dateCreated = user.getDateCreated().getTime();
			userData.lastLogin = user.getLastLogin() != null ? user.getLastLogin().getTime() : null;
			userData.blabName = user.getBlabName();
			userData.realName = user.getRealName();

			// Serialize to JSON using Jackson
			ObjectMapper mapper = new ObjectMapper();
			String jsonString = mapper.writeValueAsString(userData);

			// Encode JSON as Base64
			byte[] jsonBytes = jsonString.getBytes(StandardCharsets.UTF_8);
			String encodedValue = Base64.getEncoder().encodeToString(jsonBytes);

			Utils.setCookie(response, COOKIE_NAME, encodedValue);
		} catch (Exception e) {
			logger.error("Failed to serialize user to cookie", e);
			e.printStackTrace();
		}

		return response;
	}

	// Simple data transfer object for JSON serialization
	static class UserData {
		public String userName;
		public String passwordHash;
		public String hint;
		public Long dateCreated;
		public Long lastLogin;
		public String blabName;
		public String realName;
	}
}
