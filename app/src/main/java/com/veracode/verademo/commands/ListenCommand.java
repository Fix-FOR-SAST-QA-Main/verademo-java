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

public class ListenCommand implements BlabberCommand {
	private static final Logger logger = LogManager.getLogger("VeraDemo:ListenCommand");

	private Connection connect;

	private String username;

	public ListenCommand(Connection connect, String username) {
		super();
		this.connect = connect;
		this.username = username;
	}

	@Override
	public void execute(String blabberUsername) {
		String sqlQuery = "INSERT INTO listeners (blabber, listener, status) values (?, ?, 'Active');";
		try {
			logger.info("Executing query: " + URLEncoder.encode(sqlQuery, "UTF-8"));
		} catch (UnsupportedEncodingException e1) {
			logger.info("Executing query: INSERT INTO listeners");
		}
		try (PreparedStatement action = connect.prepareStatement(sqlQuery)) {
			action.setString(1, blabberUsername);
			action.setString(2, username);
			action.execute();

			sqlQuery = "SELECT blab_name FROM users WHERE username = ?";
			try {
				logger.info("Executing query: " + URLEncoder.encode(sqlQuery, "UTF-8") + " with username: " + URLEncoder.encode(Objects.toString(blabberUsername, ""), "UTF-8"));
			} catch (UnsupportedEncodingException e1) {
				logger.info("Executing query: SELECT blab_name FROM users");
			}
			try (PreparedStatement selectStatement = connect.prepareStatement(sqlQuery)) {
				selectStatement.setString(1, blabberUsername);
				try (ResultSet result = selectStatement.executeQuery()) {
					result.next();

					/* START EXAMPLE VULNERABILITY */
					String event = username + " started listening to " + blabberUsername + " (" + result.getString(1) + ")";
					sqlQuery = "INSERT INTO users_history (blabber, event) VALUES (?, ?)";
					try {
						logger.info("Executing query: " + URLEncoder.encode(sqlQuery, "UTF-8") + " with blabber: " + URLEncoder.encode(Objects.toString(username, ""), "UTF-8") + " and event: " + URLEncoder.encode(Objects.toString(event, ""), "UTF-8"));
					} catch (UnsupportedEncodingException e1) {
						logger.info("Executing query: INSERT INTO users_history");
					}
					try (PreparedStatement insertStatement = connect.prepareStatement(sqlQuery)) {
						insertStatement.setString(1, username);
						insertStatement.setString(2, event);
						insertStatement.execute();
					}
					/* END EXAMPLE VULNERABILITY */
				}
			}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

}
