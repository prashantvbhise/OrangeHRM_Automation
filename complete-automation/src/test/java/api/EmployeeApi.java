package api;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.StreamSupport;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import data.Employee;

/** Employees and their logins, through the admin's API session. */
public final class EmployeeApi {

	/** An employee as the API lists them. */
	public record Listed(int empNumber, String employeeId, String firstName, String lastName) {
	}

	/** The ESS (employee) user role. */
	private static final int ESS_ROLE = 2;

	private EmployeeApi() {
	}

	/** Adds the employee, and their ESS login if they have login details. Returns their empNumber. */
	public static int create(Employee employee) {
		JsonObject created = ApiSession.admin().post("/pim/employees", Map.of(
				"firstName", employee.getFirstName(),
				"middleName", employee.getMiddleName() == null ? "" : employee.getMiddleName(),
				"lastName", employee.getLastName(),
				"employeeId", employee.getEmployeeId())).getAsJsonObject();
		int empNumber = created.get("empNumber").getAsInt();
		if (employee.hasLoginDetails()) {
			ApiSession.admin().post("/admin/users", Map.of(
					"username", employee.getUsername(),
					"password", employee.getPassword(),
					"status", employee.isLoginEnabled(),
					"userRoleId", ESS_ROLE,
					"empNumber", empNumber));
		}
		return empNumber;
	}

	/** Current and past employees whose name or employee ID contains {@code text}. */
	public static List<Listed> search(String text) {
		JsonElement data = ApiSession.admin().get("/pim/employees?limit=0&includeEmployees=currentAndPast&nameOrId=" + ApiSession.encode(text));
		return StreamSupport.stream(data.getAsJsonArray().spliterator(), false)
				.map(JsonElement::getAsJsonObject)
				.map(o -> new Listed(o.get("empNumber").getAsInt(), Records.text(o, "employeeId"),
						Records.text(o, "firstName"), Records.text(o, "lastName")))
				.toList();
	}

	/** The empNumber of the employee with this employee ID, if there is one. */
	public static Optional<Integer> findEmpNumber(String employeeId) {
		return search(employeeId).stream().filter(e -> e.employeeId().equals(employeeId)).map(Listed::empNumber).findFirst();
	}

	/** Deletes employees by empNumber. Deleting an employee also deletes their login, leave and other records. */
	public static void delete(List<Integer> empNumbers) {
		if (!empNumbers.isEmpty()) {
			ApiSession.admin().delete("/pim/employees", Map.of("ids", empNumbers));
		}
	}

	/** Deletes the employee with this employee ID, if there is one; for clean-up. */
	public static void deleteIfPresent(String employeeId) {
		findEmpNumber(employeeId).ifPresent(empNumber -> delete(List.of(empNumber)));
	}
}
