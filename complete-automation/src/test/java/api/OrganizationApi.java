package api;

import java.util.List;
import java.util.stream.StreamSupport;

import com.google.gson.JsonElement;

/** Organization units (Admin > Organization > Structure), through the admin's API session. */
public final class OrganizationApi {

	private OrganizationApi() {
	}

	/** Every unit in the tree, the organization itself included. */
	public static List<Records.Named> units() {
		return StreamSupport.stream(ApiSession.admin().get("/admin/subunits").getAsJsonArray().spliterator(), false)
				.map(JsonElement::getAsJsonObject)
				.map(o -> new Records.Named(o.get("id").getAsInt(), Records.text(o, "name")))
				.toList();
	}

	/** Deletes every unit called {@code name} (its name alone, without the unit id), and the units under them. */
	public static void deleteUnitsNamed(String name) {
		units().stream().filter(u -> u.name().equals(name)).map(Records.Named::id).toList().forEach(OrganizationApi::deleteUnit);
	}

	/** Deletes a unit and every unit under it. */
	public static void deleteUnit(int id) {
		ApiSession.admin().delete("/admin/subunits/" + id, null);
	}
}
