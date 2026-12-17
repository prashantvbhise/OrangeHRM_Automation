package api;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/** The Buzz newsfeed, through the admin's API session. A feed item is a "share": a post, or a share of one. */
public final class BuzzApi {

	private static final int PAGE = 50;

	private BuzzApi() {
	}

	/** The share ids of feed items whose text passes {@code test}, newest first. Reads the whole feed. */
	public static List<Integer> findShares(Predicate<String> test) {
		List<Integer> ids = new ArrayList<>();
		for (int offset = 0;; offset += PAGE) {
			JsonArray page = ApiSession.admin()
					.get("/buzz/feed?limit=" + PAGE + "&offset=" + offset + "&sortOrder=DESC&sortField=share.createdAtUtc")
					.getAsJsonArray();
			for (JsonElement item : page) {
				JsonObject share = item.getAsJsonObject();
				if (test.test(Records.text(share, "text"))) {
					ids.add(share.get("id").getAsInt());
				}
			}
			if (page.size() < PAGE) {
				return ids;
			}
		}
	}

	/** Deletes a feed item; deleting a post also deletes its comments and likes. */
	public static void deleteShare(int shareId) {
		ApiSession.admin().delete("/buzz/shares/" + shareId, null);
	}
}
