package com.veracode.verademo.commands;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Objects;

import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;

public class IgnoreCommand implements BlabberCommand {
	private static final Logger logger = LogManager.getLogger("VeraDemo:IgnoreCommand");

	private Connection connect;

	private String username;

	public IgnoreCommand(Connection connect, String username) {
		super();
		this.connect = connect;
		this.username = username;
	}

	@Override
	public void execute(String blabberUsername) {
		String sqlQuery = "DELETE FROM listeners WHERE blabber=? AND listener=?;";
		logger.info(sqlQuery);
		PreparedStatement action;
		try {
			action = connect.prepareStatement(sqlQuery);

			action.setString(1, blabberUsername);
			action.setString(2, username);
			action.execute();

			// Fix CWE-89: Use PreparedStatement with parameterized query
			sqlQuery = "SELECT blab_name FROM users WHERE username = ?";
			// Fix CWE-404: Use try-with-resources to ensure Statement and ResultSet are closed
			try (Statement sqlStatement = connect.createStatement();
			     PreparedStatement selectStmt = connect.prepareStatement(sqlQuery)) {

				// Fix CWE-117: Sanitize user input before logging
				String safeBlabberUsername = URLEncoder.encode(Objects.toString(blabberUsername, ""), "UTF-8");
				logger.info("SELECT blab_name FROM users WHERE username = " + safeBlabberUsername);

				selectStmt.setString(1, blabberUsername);
				try (ResultSet result = selectStmt.executeQuery()) {
					result.next();

					/* START EXAMPLE VULNERABILITY - NOW FIXED */
					String event = username + " is now ignoring " + blabberUsername + " (" + result.getString(1) + ")";
					// Fix CWE-89: Use PreparedStatement with parameterized query
					String insertQuery = "INSERT INTO users_history (blabber, event) VALUES (?, ?)";

					// Fix CWE-117: Sanitize user input before logging
					String safeEvent = URLEncoder.encode(Objects.toString(event, ""), "UTF-8");
					logger.info("INSERT INTO users_history (blabber, event) VALUES (username, " + safeEvent + ")");

					try (PreparedStatement insertStmt = connect.prepareStatement(insertQuery)) {
						insertStmt.setString(1, username);
						insertStmt.setString(2, event);
						insertStmt.execute();
					}
					/* END EXAMPLE VULNERABILITY - NOW FIXED */
				}
			}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (UnsupportedEncodingException e) {
			// UTF-8 is always supported, this should never happen
			e.printStackTrace();
		}
	}

}
