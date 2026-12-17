package api;

import java.io.IOException;
import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import config.ConfigReader;

/**
 * A signed-in session with OrangeHRM's REST API (/api/v2), the same API its web pages call. It signs in over plain
 * HTTP, like the login form does, so it is separate from the browser: tests use it to set up data quickly and clean
 * it up reliably, whoever the browser is signed in as. One session per thread, for the admin from the config.
 * If the session expires (the demo site resets now and then), it signs in again and repeats the call once.
 */
public final class ApiSession {

	private static final ThreadLocal<ApiSession> ADMIN = new ThreadLocal<>();
	private static final Pattern LOGIN_TOKEN = Pattern.compile(":token=\"&quot;([^&]+)&quot;\"");
	private static final Gson GSON = new Gson();
	private static final Duration TIMEOUT = Duration.ofSeconds(60);

	private final String appUrl;
	private final String username;
	private final String password;
	private HttpClient http;

	private ApiSession(String username, String password) {
		this.appUrl = ConfigReader.get("base.url").replaceAll("/auth/login.*$", "");
		this.username = username;
		this.password = password;
	}

	/** This thread's admin session, signed in on first use. */
	public static ApiSession admin() {
		if (ADMIN.get() == null) {
			ADMIN.set(new ApiSession(ConfigReader.get("admin.username"), ConfigReader.get("admin.password")));
		}
		return ADMIN.get();
	}

	/** GET {@code path} (under /api/v2, with any query string) and return the response's "data". */
	public JsonElement get(String path) {
		return send("GET", path, null);
	}

	/** POST {@code body} (turned into JSON) to {@code path} and return the response's "data". */
	public JsonElement post(String path, Object body) {
		return send("POST", path, body);
	}

	public JsonElement put(String path, Object body) {
		return send("PUT", path, body);
	}

	/** DELETE with a body, the way OrangeHRM deletes records in bulk: {"ids": [...]}. */
	public JsonElement delete(String path, Object body) {
		return send("DELETE", path, body);
	}

	/** Encodes a value for a query string. */
	public static String encode(String value) {
		return URLEncoder.encode(value, StandardCharsets.UTF_8);
	}

	private JsonElement send(String method, String path, Object body) {
		if (http == null) {
			signIn();
		}
		HttpResponse<String> response = exchange(method, path, body);
		if (response.statusCode() == 401 || isLoginPage(response)) {
			signIn();
			response = exchange(method, path, body);
		}
		if (response.statusCode() >= 300) {
			throw new ApiException(method + " " + path + " failed with HTTP " + response.statusCode() + ": " + shorten(response.body()));
		}
		try {
			JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
			return json.get("data");
		} catch (RuntimeException e) {
			throw new ApiException(method + " " + path + " returned something other than JSON: " + shorten(response.body()), e);
		}
	}

	private HttpResponse<String> exchange(String method, String path, Object body) {
		HttpRequest.BodyPublisher publisher = body == null
				? HttpRequest.BodyPublishers.noBody()
				: HttpRequest.BodyPublishers.ofString(GSON.toJson(body));
		HttpRequest request = HttpRequest.newBuilder(URI.create(appUrl + "/api/v2" + path))
				.timeout(TIMEOUT)
				.header("Accept", "application/json")
				.header("Content-Type", "application/json")
				.method(method, publisher)
				.build();
		return call(request);
	}

	/** Signs in the way the login form does: read the form's token, then post it with the credentials. */
	private void signIn() {
		http = HttpClient.newBuilder().cookieHandler(new CookieManager()).connectTimeout(TIMEOUT)
				.followRedirects(HttpClient.Redirect.NEVER).build();
		String loginPage = call(HttpRequest.newBuilder(URI.create(appUrl + "/auth/login")).timeout(TIMEOUT).GET().build()).body();
		Matcher token = LOGIN_TOKEN.matcher(loginPage);
		if (!token.find()) {
			throw new ApiException("No sign-in token on " + appUrl + "/auth/login");
		}
		String form = "_token=" + encode(token.group(1)) + "&username=" + encode(username) + "&password=" + encode(password);
		HttpResponse<String> response = call(HttpRequest.newBuilder(URI.create(appUrl + "/auth/validate"))
				.timeout(TIMEOUT)
				.header("Content-Type", "application/x-www-form-urlencoded")
				.POST(HttpRequest.BodyPublishers.ofString(form))
				.build());
		String location = response.headers().firstValue("Location").orElse("");
		if (response.statusCode() != 302 || location.contains("/auth/login")) {
			throw new ApiException("API sign-in as " + username + " failed (HTTP " + response.statusCode() + ", to " + location + ")");
		}
	}

	private HttpResponse<String> call(HttpRequest request) {
		try {
			return http.send(request, HttpResponse.BodyHandlers.ofString());
		} catch (IOException e) {
			throw new ApiException(request.method() + " " + request.uri() + " failed: " + e, e);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new ApiException(request.method() + " " + request.uri() + " was interrupted", e);
		}
	}

	// An expired session redirects to the login page instead of answering 401
	private static boolean isLoginPage(HttpResponse<String> response) {
		return response.statusCode() == 302 && response.headers().firstValue("Location").orElse("").contains("/auth/login");
	}

	private static String shorten(String text) {
		return text.length() > 500 ? text.substring(0, 500) + "..." : text;
	}
}
