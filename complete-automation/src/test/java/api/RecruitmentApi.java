package api;

import java.util.List;
import java.util.Map;
import java.util.stream.StreamSupport;

import com.google.gson.JsonElement;

/** Vacancies and candidates, through the admin's API session. */
public final class RecruitmentApi {

	/** A candidate as the API lists them. */
	public record ListedCandidate(int id, String firstName, String lastName, String email) {
	}

	private RecruitmentApi() {
	}

	/** Adds an active vacancy for one position and returns its id. */
	public static int createVacancy(String name, int jobTitleId, int hiringManagerEmpNumber) {
		return Records.create(RecordType.VACANCIES, Map.of(
				"name", name,
				"jobTitleId", jobTitleId,
				"employeeId", hiringManagerEmpNumber,
				"numOfPositions", 1,
				"description", "Created by automated test",
				"status", true,
				"isPublished", false)).get("id").getAsInt();
	}

	public static List<ListedCandidate> candidates() {
		return StreamSupport.stream(ApiSession.admin().get("/recruitment/candidates?limit=0").getAsJsonArray().spliterator(), false)
				.map(JsonElement::getAsJsonObject)
				.map(o -> new ListedCandidate(o.get("id").getAsInt(), Records.text(o, "firstName"),
						Records.text(o, "lastName"), Records.text(o, "email")))
				.toList();
	}

	public static void deleteCandidates(List<Integer> ids) {
		if (!ids.isEmpty()) {
			ApiSession.admin().delete("/recruitment/candidates", Map.of("ids", ids));
		}
	}
}
