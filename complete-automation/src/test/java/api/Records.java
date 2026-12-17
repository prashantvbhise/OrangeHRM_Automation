package api;

import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.StreamSupport;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/** Lists, creates and deletes the records of a {@link RecordType} through the admin's API session. */
public final class Records {

	/** A record's id and name. */
	public record Named(int id, String name) {
	}

	private Records() {
	}

	/** Every record of the type. */
	public static List<Named> list(RecordType type) {
		JsonElement data = ApiSession.admin().get(type.path() + "?limit=0");
		return StreamSupport.stream(data.getAsJsonArray().spliterator(), false)
				.map(JsonElement::getAsJsonObject)
				.map(o -> new Named(o.get("id").getAsInt(), text(o, type.nameField())))
				.toList();
	}

	/** The records whose name passes {@code test}. */
	public static List<Named> find(RecordType type, Predicate<String> test) {
		return list(type).stream().filter(r -> test.test(r.name())).toList();
	}

	/** The id of the record called {@code name}; fails if there is none. */
	public static int idOf(RecordType type, String name) {
		return find(type, name::equals).stream().findFirst()
				.orElseThrow(() -> new ApiException(type + " has no record named '" + name + "'"))
				.id();
	}

	/** Creates a record from {@code body} (the fields its add form sends) and returns the new record. */
	public static JsonObject create(RecordType type, Map<String, ?> body) {
		return ApiSession.admin().post(type.path(), body).getAsJsonObject();
	}

	public static void delete(RecordType type, List<Integer> ids) {
		if (!ids.isEmpty()) {
			ApiSession.admin().delete(type.path(), Map.of("ids", ids));
		}
	}

	/** Deletes every record called {@code name}, if any; for clean-up. Returns how many there were. */
	public static int deleteNamed(RecordType type, String name) {
		List<Integer> ids = find(type, name::equals).stream().map(Named::id).toList();
		delete(type, ids);
		return ids.size();
	}

	static String text(JsonObject object, String field) {
		JsonElement value = object.get(field);
		return value == null || value.isJsonNull() ? "" : value.getAsString();
	}
}
