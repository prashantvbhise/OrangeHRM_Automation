package api;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.StreamSupport;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/** Leave periods, entitlements and holidays, through the admin's API session. */
public final class LeaveApi {

	/** A leave period, e.g. 2026-01-01 to 2026-12-31. */
	public record Period(LocalDate start, LocalDate end) {

		public boolean contains(LocalDate day) {
			return !day.isBefore(start) && !day.isAfter(end);
		}
	}

	private LeaveApi() {
	}

	/** The leave period that today falls in. */
	public static Period currentPeriod() {
		LocalDate today = LocalDate.now();
		return periods().stream().filter(p -> p.contains(today)).findFirst()
				.orElseThrow(() -> new ApiException("No leave period contains " + today));
	}

	public static List<Period> periods() {
		return objects(ApiSession.admin().get("/leave/leave-periods")).stream()
				.map(o -> new Period(LocalDate.parse(o.get("startDate").getAsString()), LocalDate.parse(o.get("endDate").getAsString())))
				.toList();
	}

	/** Gives an employee {@code days} of a leave type for the current leave period. */
	public static void addEntitlement(int empNumber, int leaveTypeId, String days) {
		Period period = currentPeriod();
		ApiSession.admin().post("/leave/leave-entitlements", Map.of(
				"empNumber", empNumber,
				"leaveTypeId", leaveTypeId,
				"fromDate", period.start().toString(),
				"toDate", period.end().toString(),
				"entitlement", days));
	}

	/** The dates of all holidays between the two dates. */
	public static List<LocalDate> holidayDates(LocalDate from, LocalDate to) {
		return objects(ApiSession.admin().get("/leave/holidays?limit=0&fromDate=" + from + "&toDate=" + to)).stream()
				.map(o -> LocalDate.parse(o.get("date").getAsString()))
				.toList();
	}

	/** Holidays between the two dates whose names pass {@code test}, as id and name. */
	public static List<Records.Named> findHolidays(LocalDate from, LocalDate to, java.util.function.Predicate<String> test) {
		return objects(ApiSession.admin().get("/leave/holidays?limit=0&fromDate=" + from + "&toDate=" + to)).stream()
				.map(o -> new Records.Named(o.get("id").getAsInt(), Records.text(o, "name")))
				.filter(h -> test.test(h.name()))
				.toList();
	}

	/** Deletes every holiday called {@code name}, in any leave period; for clean-up. */
	public static void deleteHolidaysNamed(String name) {
		List<Period> periods = periods();
		deleteHolidays(findHolidays(periods.get(0).start(), periods.get(periods.size() - 1).end(), name::equals).stream()
				.map(Records.Named::id).toList());
	}

	public static void deleteHolidays(List<Integer> ids) {
		if (!ids.isEmpty()) {
			ApiSession.admin().delete("/leave/holidays", Map.of("ids", ids));
		}
	}

	private static List<JsonObject> objects(JsonElement data) {
		return StreamSupport.stream(data.getAsJsonArray().spliterator(), false).map(JsonElement::getAsJsonObject).toList();
	}
}
