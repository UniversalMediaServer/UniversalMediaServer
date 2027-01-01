/*
 * This file is part of Universal Media Server, based on PS3 Media Server.
 *
 * This program is free software; you can redistribute it and/or
 * under the terms of the GNU General Public License as published by the Free
 * Software Foundation; version 2 of the License only.
 *
 * This program is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS
 * FOR A PARTICULAR PURPOSE. See the GNU General Public License for more
 * details.
 *
 * You should have received a copy of the GNU General Public License along with
 * this program; if not, write to the Free Software Foundation, Inc., 51
 * Franklin Street, Fifth Floor, Boston, MA 02110-1301, USA.
 */
package net.pms.network.webplayerserver.servlets;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import net.pms.database.UserDatabase;
import net.pms.iam.Account;
import net.pms.iam.AccountService;
import net.pms.iam.AuthService;
import net.pms.iam.Permissions;
import net.pms.iam.User;
import net.pms.iam.UsernamePassword;
import net.pms.network.webguiserver.GuiHttpServlet;
import net.pms.network.webguiserver.servlets.AccountApiServlet;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * This class handles calls to the internal API.
 */
@WebServlet(name = "AuthApiServlet", urlPatterns = {"/v1/api/auth"}, displayName = "Auth Api Servlet")
public class PlayerAuthApiServlet extends GuiHttpServlet {

	private static final Logger LOGGER = LoggerFactory.getLogger(PlayerAuthApiServlet.class);

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		try {
			var path = req.getPathInfo();
			switch (path) {
				case "/session" -> {
					JsonObject jObject = new JsonObject();
					jObject.addProperty("authenticate", AuthService.isPlayerEnabled());
					jObject.addProperty("player", true);
					jObject.addProperty("serverName", CONFIGURATION.getServerName());
					Account account = AuthService.getPlayerAccountLoggedIn(req);
					if (account != null && account.havePermission(Permissions.WEB_PLAYER_BROWSE)) {
						jObject.add("account", AccountApiServlet.accountToJsonObject(account));
					}
					if (AuthService.isPlayerShowUserChoice()) {
						JsonArray jUsers = new JsonArray();
						for (User user : AccountService.getAllUsersWithPermission(Permissions.WEB_PLAYER_BROWSE, false)) {
							jUsers.add(userToJsonObject(user));
						}
						jObject.add("users", jUsers);
					}
					respond(req, resp, jObject.toString(), 200, "application/json");
				}
				default -> {
					LOGGER.trace("AuthApiServlet request not available : {}", path);
					respondNotFound(req, resp);
				}
			}
		} catch (RuntimeException e) {
			LOGGER.error("RuntimeException in AuthApiServlet: {}", e.getMessage());
			respond(req, resp, null, 500, "application/json");
		}
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		try {
			var path = req.getPathInfo();
			switch (path) {
				case "/login" -> {
					String loginDetails = getBodyAsString(req);
					UsernamePassword data = GSON.fromJson(loginDetails, UsernamePassword.class);
					Connection connection = UserDatabase.getConnectionIfAvailable();
					if (connection != null) {
						Account account = AccountService.getAccountByUsername(connection, data.getUsername());
						if (account != null) {
							LOGGER.info("Got user from db: {}", account.getUsername());
							AccountService.checkUserUnlock(connection, account.getUser());
							if (AccountService.isUserLocked(account.getUser())) {
								respond(req, resp, "{\"retrycount\": \"0\", \"lockeduntil\": \"" + (account.getUser().getLoginFailedTime() + AccountService.LOGIN_FAIL_LOCK_TIME) + "\"}", 401, "application/json");
							} else if (AccountService.validatePassword(data.getPassword(), account.getUser().getPassword())) {
								if (account.havePermission(Permissions.WEB_PLAYER_BROWSE)) {
									AccountService.setUserLogged(connection, account.getUser());
									String token = AuthService.signJwt(account.getUser().getId(), req.getRemoteAddr());
									Cookie tokenCookie = AuthService.getAuthCookie(token, req.isSecure());
									resp.addCookie(tokenCookie);
									JsonObject jObject = new JsonObject();
									jObject.add("token", new JsonPrimitive(token));
									JsonElement jElement = GSON.toJsonTree(account);
									JsonObject jAccount = jElement.getAsJsonObject();
									jAccount.getAsJsonObject("user").remove("password");
									jAccount.getAsJsonObject("user").remove("pinCode");
									jObject.add("account", jAccount);
									respond(req, resp, jObject.toString(), 200, "application/json");
								} else {
									respondUnauthorized(req, resp);
								}
							} else {
								AccountService.setUserLoginFailed(connection, account.getUser());
								respond(req, resp, "{\"retrycount\": \"" + (AccountService.MAX_LOGIN_FAIL_BEFORE_LOCK - account.getUser().getLoginFailedCount()) + "\", \"lockeduntil\": \"0\"}", 401, "application/json");
							}
						} else {
							respondUnauthorized(req, resp);
						}
						UserDatabase.close(connection);
					} else {
						LOGGER.error("User database not available");
						respondInternalServerError(req, resp);
					}
				}
				case "/loginpin" -> {
					if (AuthService.isPlayerEnabled() && AuthService.isPlayerShowUserChoice()) {
						JsonObject post = getJsonObjectFromBody(req);
						if (post != null && post.has("id") && post.has("pin")) {
							int id = post.get("id").getAsInt();
							if (id == Integer.MAX_VALUE) {
								/**
								 * @see https://github.com/UniversalMediaServer/UniversalMediaServer/security/advisories/GHSA-m24j-rpwx-x9qw
								 */
								LOGGER.debug("Blocked loginpin request for the fake admin ID");
								respondUnauthorized(req, resp);
								return;
							}

							Connection connection = UserDatabase.getConnectionIfAvailable();
							if (connection != null) {
								String pin = post.get("pin").getAsString();
								Account account = AccountService.getAccountByUserId(id);
								if (account != null) {
									AccountService.checkUserUnlock(connection, account.getUser());
									if (AccountService.isUserLocked(account.getUser())) {
										respond(req, resp, "{\"retrycount\": \"0\", \"lockeduntil\": \"" + (account.getUser().getLoginFailedTime() + AccountService.LOGIN_FAIL_LOCK_TIME) + "\"}", 401, "application/json");
									} else if (
										!(
											AuthService.isPlayerAllowEmptyPin() &&
											StringUtils.isBlank(account.getUser().getPinCode()) &&
											StringUtils.isBlank(pin)
										) && (
											account.getUser().getPinCode() == null ||
											!account.getUser().getPinCode().equals(pin)
										)
									) {
										AccountService.setUserLoginFailed(connection, account.getUser());
										respond(req, resp, "{\"retrycount\": \"" + (AccountService.MAX_LOGIN_FAIL_BEFORE_LOCK - account.getUser().getLoginFailedCount()) + "\", \"lockeduntil\": \"0\"}", 401, "application/json");
									} else if (account.havePermission(Permissions.WEB_PLAYER_BROWSE) && account.getUser().isLibraryHidden()) {
										respondUnauthorized(req, resp);
									} else {
										AccountService.setUserLogged(connection, account.getUser());
										String token = AuthService.signJwt(account.getUser().getId(), req.getRemoteAddr());
										Cookie tokenCookie = AuthService.getAuthCookie(token, req.isSecure());
										resp.addCookie(tokenCookie);
										JsonObject jObject = new JsonObject();
										jObject.add("token", new JsonPrimitive(token));
										JsonElement jElement = GSON.toJsonTree(account);
										JsonObject jAccount = jElement.getAsJsonObject();
										jAccount.getAsJsonObject("user").remove("password");
										jAccount.getAsJsonObject("user").remove("pinCode");
										jObject.add("account", jAccount);
										respond(req, resp, jObject.toString(), 200, "application/json");
									}
								} else {
									respondUnauthorized(req, resp);
								}
								UserDatabase.close(connection);
							} else {
								LOGGER.error("User database not available");
								respondInternalServerError(req, resp);
							}
						} else {
							respondBadRequest(req, resp);
						}
					} else {
						respondForbidden(req, resp);
					}
				}
				case "/refresh" -> {
					Account account = AuthService.getPlayerAccountLoggedIn(req);
					if (account != null && account.havePermission(Permissions.WEB_PLAYER_BROWSE)) {
						String token = AuthService.signJwt(account.getUser().getId(), req.getRemoteAddr());
						Cookie tokenCookie = AuthService.getAuthCookie(token, req.isSecure());
						resp.addCookie(tokenCookie);
						respond(req, resp, "{\"token\": \"" + token + "\"}", 200, "application/json");
					} else {
						respondUnauthorized(req, resp);
					}
				}
				default -> {
					LOGGER.trace("AccountApiServlet request not available : {}", path);
					respondNotFound(req, resp);
				}
			}
		} catch (RuntimeException e) {
			LOGGER.error("RuntimeException in AccountApiServlet: {}", e.getMessage());
			respondInternalServerError(req, resp);
		}
	}

	private static JsonObject userToJsonObject(User user) {
		JsonObject jUser = new JsonObject();
		jUser.add("id", new JsonPrimitive(user.getId()));
		jUser.add("username", new JsonPrimitive(user.getUsername()));
		jUser.add("displayName", new JsonPrimitive(user.getDisplayName()));
		jUser.add("avatar", GSON.toJsonTree(user.getAvatar()));
		if (!StringUtils.isBlank(user.getPinCode())) {
			jUser.add("login", new JsonPrimitive("pin"));
		} else if (AuthService.isPlayerAllowEmptyPin()) {
			jUser.add("login", new JsonPrimitive("none"));
		} else {
			jUser.add("login", new JsonPrimitive("pass"));
		}
		return jUser;
	}

}
