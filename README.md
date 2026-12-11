# HotelHub – Advanced Software Engineering

Individual project: Yazan Hijazi (12401471).

Java 17+ implementation based on the supplied final-project PDF and starter ZIP. The original legacy code is preserved in `legacy-hotel/`; the two SDK source files are copied without modification. No external dependency is required for the console application.

## Build and run

Open a terminal in the project directory (the directory containing `rooms.txt`). Verify `java -version` and `javac -version` are 17 or later.

**Windows (PowerShell or CMD):**

```powershell
.\run.bat
.\run.bat --acceptance
```

**Linux/macOS:**

```sh
./run.sh
./run.sh --acceptance
```

**Maven alternative (requires Maven installed):**

```sh
mvn package
java -jar target/hotelhub-1.0.0.jar
java -jar target/hotelhub-1.0.0.jar --acceptance
```

The plain javac build and acceptance command were tested; Maven is provided as an alternative but was not available in the verification environment. Run from the project root so the room/config files are found.

## Demo

1. Manager → Set demo date → `2027-03-10`.
2. Receptionist → Create booking: Ahmad, ahmad@mail.com, optional phone, REGULAR, room 101, `2027-03-10` through `2027-03-13`, no extras. Expected total 174.00.
3. Pay the booking ID (normally 1), then check in.
4. Return to Manager and set demo date to `2027-03-13`. Return to Receptionist and check out.
5. Undo and redo the checkout before housekeeping cleans the room. Inspect the task list, then clean the room.
6. Manager → Monthly report → `2027-03`; output is printed and exported to `report-2027-03.txt`.
7. Main menu option 4 runs all Appendix A scenarios in isolated fixtures. It does not change the interactive hotel's data.

The active payment adapter initially comes from `hotel.properties` (PAYFAST or GLOBALPAY). The manager can switch adapters or pricing strategies at runtime. The clock is adjustable for demonstrations. Simulated email/SMS and SDK payments do not contact any real services. All in-memory data is lost on exit.

## Project layout

- `model`: entities, immutable value objects, room/status types and booking builder.
- `factory`: overridable room creation methods and configurable loader.
- `pricing`: price and refund strategies, extras decorators.
- `payment`: adapter interface, two adapters, receipt and service.
- `state`: lifecycle states and allowed actions.
- `notification`: observer publisher and listeners, audit interface.
- `repository`: focused contracts and in-memory implementations.
- `service`: booking, housekeeping, reporting and injectable demo clock.
- `command`: receptionist actions and undo/redo stacks.
- `error`: domain exceptions.
- `Main`, `ConsoleMenu`, `AcceptanceScenarios`: composition root, UI and executable tests.
- `docs`: PDF design document and UML sources and rendered previews.

## Interpretation and known limitations

- A reservation interval is half-open, so adjacent stays are allowed. Cancelled/no-show bookings do not reserve dates. The report counts pending and other reserving bookings in occupancy, using the overlap with the selected month. Revenue is net retained booking payments: for the arrival month, add all paid booking totals (including cancellations and no-shows) and subtract the associated refunds, even when the refund was issued in a different month. This booking-arrival convention avoids excluding receipts while subtracting their refunds. The specification lists only confirmed/checked-in/checked-out states; this is a documented interpretation to avoid subtracting refunds from excluded payments. This is not a cash-flow report.
- Paid creation cannot be undone because payment is external to the four required commands. A cancellation with a positive paid refund cannot be undone. A checkout cannot be undone after its room is cleaned; undo/redo never pretends an external refund can be reversed.
- Notifications and persistence are demonstrations, not production infrastructure. Roles are menu categories, not authentication.
- `docs/uml/*.puml` are editable PlantUML source. The PNG previews and PDF diagrams use the student-supplied monochrome PlantUML renderings. Diagrams 09 and 13 have been replaced with the student-supplied updated PlantUML renderings, showing BookingAction and the report test helper. Part C includes the corresponding PlantUML diagram with each pattern justification. All declared Java types are represented by name in the UML sources; the diagrams show selected important members rather than exhaustive signatures. UML lists important members, not every trivial accessor/constructor.

## Verification

`acceptance-output.txt` contains the actual executed test output: all 24 required scenarios and 15 extra checks passed (39 total). The original SDK files were compared byte-for-byte against the starter. The legacy program was also compiled and run.

## Submission and AI usage

Individual project with instructor permission as reported by the student. The student reports that Part D was waived and only repository upload is required; no change-impact report or change-specific tags are included. The student supplied the requirements and rendered the PlantUML diagrams. ChatGPT assisted substantially with implementation, simplification, legacy analysis, UML source, testing and documentation. The PDF records this assistance. The student should review the permitted scope and understand the code before submission. Some mutual package dependencies remain in the design; no full architectural refactor is claimed.

Upload this folder to your GitHub repository after reviewing it. No Git history or hosted repository has been fabricated.
