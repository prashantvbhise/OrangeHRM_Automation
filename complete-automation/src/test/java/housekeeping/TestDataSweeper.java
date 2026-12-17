package housekeeping;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import api.BuzzApi;
import api.EmployeeApi;
import api.LeaveApi;
import api.OrganizationApi;
import api.RecordType;
import api.Records;
import api.RecruitmentApi;
import data.TestDataFactory;
import utils.TestDataUtil;

/**
 * Deletes data these tests left behind on the shared demo site, when a test's own clean-up failed (the site was
 * slow, or reset in the middle of the test). It deletes only records named the way these tests name them (see
 * TestDataUtil.isTestName, TestDataFactory.isTestEmployee and isTestCandidate), never anyone else's.
 *
 * Records named by TestDataUtil.uniqueName carry their creation time, and are deleted only once older than
 * {@code minAge}, so a run going on elsewhere keeps its data. Employees and candidates carry no time, so they are
 * deleted whatever their age: don't sweep while another run of these tests is going against the same site.
 *
 * Each kind of record is swept on its own: one that fails (e.g. a KPI still used by a review) is reported and the
 * sweep carries on.
 */
public final class TestDataSweeper {

	/** What one sweep did: a line per kind of record deleted, and a line per failure. */
	public record Result(List<String> deleted, List<String> failures) {

		public int deletedCount() {
			return deleted.stream().mapToInt(line -> Integer.parseInt(line.substring(0, line.indexOf(' ')))).sum();
		}

		@Override
		public String toString() {
			StringBuilder text = new StringBuilder("Test data sweep: deleted " + deletedCount() + " records");
			deleted.forEach(line -> text.append("\n  ").append(line));
			failures.forEach(line -> text.append("\n  FAILED ").append(line));
			return text.toString();
		}
	}

	private final Duration minAge;
	private final List<String> deleted = new ArrayList<>();
	private final List<String> failures = new ArrayList<>();

	public TestDataSweeper(Duration minAge) {
		this.minAge = minAge;
	}

	/** Sweeps everything, in an order where records go before what they refer to. */
	public Result sweep() {
		// Feed items, candidates and vacancies first: they refer to employees and job titles
		sweep("Buzz posts", () -> {
			List<Integer> ids = BuzzApi.findShares(this::isOldTestName);
			ids.forEach(BuzzApi::deleteShare);
			return ids.size();
		});
		sweep("candidates", () -> {
			List<Integer> ids = RecruitmentApi.candidates().stream()
					.filter(c -> TestDataFactory.isTestCandidate(c.lastName(), c.email()))
					.map(RecruitmentApi.ListedCandidate::id).toList();
			RecruitmentApi.deleteCandidates(ids);
			return ids.size();
		});
		sweep(RecordType.VACANCIES);
		sweep("employees", () -> {
			// The API's search matches part of a name, so "Auto" finds every test employee (and others' too)
			List<Integer> ids = EmployeeApi.search("Auto").stream()
					.filter(e -> TestDataFactory.isTestEmployee(e.lastName(), e.employeeId()))
					.map(EmployeeApi.Listed::empNumber).toList();
			EmployeeApi.delete(ids);
			return ids.size();
		});
		sweep(RecordType.TRACKERS);
		sweep(RecordType.KPIS);
		sweep(RecordType.PROJECTS);
		sweep(RecordType.CUSTOMERS);
		sweep(RecordType.CLAIM_EVENTS);
		sweep(RecordType.EXPENSE_TYPES);
		sweep(RecordType.LEAVE_TYPES);
		sweep("holidays", () -> {
			List<LeaveApi.Period> periods = LeaveApi.periods();
			LocalDate from = periods.get(0).start();
			LocalDate to = periods.get(periods.size() - 1).end();
			List<Integer> ids = LeaveApi.findHolidays(from, to, this::isOldTestName).stream().map(Records.Named::id).toList();
			LeaveApi.deleteHolidays(ids);
			return ids.size();
		});
		for (RecordType type : List.of(RecordType.EMPLOYMENT_STATUSES, RecordType.JOB_CATEGORIES, RecordType.NATIONALITIES,
				RecordType.SKILLS, RecordType.EDUCATIONS, RecordType.LICENSES, RecordType.LANGUAGES, RecordType.MEMBERSHIPS,
				RecordType.LOCATIONS, RecordType.PAY_GRADES, RecordType.JOB_TITLES)) {
			sweep(type);
		}
		sweep("organization units", () -> {
			int count = 0;
			// One at a time, reading the tree again each time: deleting a unit also deletes the units under it
			for (Records.Named unit = nextOldUnit(); unit != null; unit = nextOldUnit()) {
				OrganizationApi.deleteUnit(unit.id());
				count++;
			}
			return count;
		});
		return new Result(List.copyOf(deleted), List.copyOf(failures));
	}

	private Records.Named nextOldUnit() {
		return OrganizationApi.units().stream().filter(u -> isOldTestName(u.name())).findFirst().orElse(null);
	}

	private void sweep(RecordType type) {
		sweep(type.name().toLowerCase().replace('_', ' '), () -> {
			List<Integer> ids = Records.find(type, this::isOldTestName).stream().map(Records.Named::id).toList();
			Records.delete(type, ids);
			return ids.size();
		});
	}

	private void sweep(String what, Supplier<Integer> step) {
		try {
			int count = step.get();
			if (count > 0) {
				deleted.add(count + " " + what);
			}
		} catch (RuntimeException e) {
			failures.add(what + ": " + e.getMessage());
		}
	}

	/** A test's name, created at least minAge ago. Names without a time stamp (probes') count as old. */
	private boolean isOldTestName(String name) {
		return TestDataUtil.isTestName(name)
				&& TestDataUtil.createdAt(name).map(created -> created.isBefore(LocalDateTime.now().minus(minAge))).orElse(true);
	}
}
