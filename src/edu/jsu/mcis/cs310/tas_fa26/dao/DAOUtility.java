
package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Punch;
import edu.jsu.mcis.cs310.tas_fa26.Shift;
import edu.jsu.mcis.cs310.tas_fa26.EventType;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.math.BigDecimal;
import java.math.RoundingMode;

import com.github.cliftonlabs.json_simple.*;

/**
 * <p>Utility class providing static methods for JSON serialization and 
 * complex payroll calculations, such as total minutes and absenteeism.</p>
 *
 * @author Rodney Hicks, Rylee Moore, Chandler Long
 */
public final class DAOUtility {

    // Calculate the total minutes worked.

    /**
     * <p>Calculates the total valid minutes worked in a single day, 
     * accounting for lunch deductions if the threshold is met.</p>
     *
     * @param dailypunchlist a chronologically ordered list of punches for a single day
     * @param shift          the shift schedule defining lunch rules and thresholds
     * @return the total number of valid minutes worked
     */
    public static int calculateTotalMinutes(
            ArrayList<Punch> dailypunchlist, Shift shift) {

        int totalMinutes = 0;
        boolean lunchPunched = false;

        for (int i = 0; i < dailypunchlist.size() - 1; i++) {

            Punch clockIn = dailypunchlist.get(i);
            Punch clockOut = dailypunchlist.get(i + 1);

            if (clockIn.getPunchType() == EventType.CLOCK_IN
                    && clockOut.getPunchType() == EventType.CLOCK_OUT
                    && clockIn.getAdjustedTimeStamp() != null
                    && clockOut.getAdjustedTimeStamp() != null) {

                totalMinutes += (int) Duration.between(
                        clockIn.getAdjustedTimeStamp(),
                        clockOut.getAdjustedTimeStamp()
                ).toMinutes();

                LocalTime outTime =
                        clockOut.getAdjustedTimeStamp().toLocalTime();

                if (!outTime.isBefore(shift.getLunchStart())
                        && !outTime.isAfter(shift.getLunchStop())) {
                    lunchPunched = true;
                }

                if (!lunchPunched
                        && totalMinutes > shift.getLunchThreshold()) {
                    totalMinutes -= shift.getLunchDuration();
                }
            }
        }

        return totalMinutes;
    }

    // Convert an adjusted daily punch list into JSON.

    /**
     * <p>Serializes a list of daily punches into a JSON-formatted string.</p>
     *
     * @param dailyPunchList the list of Punch objects to serialize
     * @return a JSON string representation of the punch data
     */
    public static String getPunchListAsJSON(
            ArrayList<Punch> dailyPunchList) {

        JsonArray records = new JsonArray();

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("EEE MM/dd/yyyy HH:mm:ss");

        for (Punch punch : dailyPunchList) {

            JsonObject punchData = new JsonObject();

            punchData.put(
                    "originaltimestamp",
                    punch.getOriginalTimeStamp()
                            .format(formatter).toUpperCase(Locale.ROOT));

            punchData.put(
                    "badgeid",
                    String.valueOf(punch.getBadge().getId()));

            punchData.put(
                    "adjustedtimestamp",
                    punch.getAdjustedTimeStamp()
                            .format(formatter).toUpperCase(Locale.ROOT));

            punchData.put(
                    "adjustmenttype",
                    punch.getAdjustmentType().toString());

            punchData.put(
                    "terminalid",
                    String.valueOf(punch.getTerminalID()));

            punchData.put(
                    "id",
                    String.valueOf(punch.getID()));

            punchData.put(
                    "punchtype",
                    punch.getPunchType().toString());

            records.add(punchData);
        }

        return Jsoner.serialize(records);
    }

    // Calculate absenteeism for the pay period.

    /**
     * <p>Calculates the absenteeism percentage for an employee over a full pay period.</p>
     *
     * @param punchlist a chronologically ordered list of punches for the pay period
     * @param s         the assigned shift schedule defining required hours
     * @return the calculated absenteeism percentage
     */
    public static BigDecimal calculateAbsenteeism(
            ArrayList<Punch> punchlist, Shift s) {

        int dailyMinutes = s.getShiftDuration() - s.getLunchDuration();
        int scheduledMinutes = dailyMinutes * 5;

        int workedMinutes = 0;

        HashSet<LocalDate> lunchDays = new HashSet<>();

        for (int i = 0; i < punchlist.size() - 1; i++) {

            Punch clockIn = punchlist.get(i);
            Punch clockOut = punchlist.get(i + 1);

            if (clockIn.getPunchType() == EventType.CLOCK_IN
                    && clockOut.getPunchType() == EventType.CLOCK_OUT
                    && clockIn.getAdjustedTimeStamp() != null
                    && clockOut.getAdjustedTimeStamp() != null) {

                workedMinutes += (int) Duration.between(
                        clockIn.getAdjustedTimeStamp(),
                        clockOut.getAdjustedTimeStamp()
                ).toMinutes();

                LocalDate workDate =
                        clockIn.getAdjustedTimeStamp().toLocalDate();

                LocalDateTime lunchStart =
                        LocalDateTime.of(workDate, s.getLunchStart());

                LocalDateTime lunchStop =
                        LocalDateTime.of(workDate, s.getLunchStop());

                if (!clockIn.getAdjustedTimeStamp().isAfter(lunchStart)
                        && !clockOut.getAdjustedTimeStamp()
                                .isBefore(lunchStop)) {

                    lunchDays.add(workDate);
                }
            }
        }

        // Subtract lunch for days worked through lunch.
        workedMinutes -= lunchDays.size() * s.getLunchDuration();

        BigDecimal missedMinutes =
                BigDecimal.valueOf(scheduledMinutes - workedMinutes);

        return missedMinutes
                .multiply(BigDecimal.valueOf(100))
                .divide(
                        BigDecimal.valueOf(scheduledMinutes),
                        2,
                        RoundingMode.HALF_UP);
    }

    // Encode a pay-period punch list and totals as JSON.

    /**
     * <p>Serializes a pay period punch list, total minutes, and absenteeism data into a single JSON string.</p>
     *
     * @param punchlist the list of Punch objects for the pay period
     * @param shift     the assigned shift schedule
     * @return a JSON string containing the punch list and calculated payroll totals
     */
    public static String getPunchListPlusTotalsAsJSON(
            ArrayList<Punch> punchlist, Shift shift) {

        HashMap<String, Object> json = new HashMap<>();

        ArrayList<HashMap<String, String>> records =
                new ArrayList<>();

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("EEE MM/dd/yyyy HH:mm:ss");

        // Copy each punch into a map of string values.
        for (Punch punch : punchlist) {

            HashMap<String, String> punchData = new HashMap<>();

            punchData.put(
                    "originaltimestamp",
                    punch.getOriginalTimeStamp()
                            .format(formatter).toUpperCase(Locale.ROOT));

            punchData.put(
                    "badgeid",
                    String.valueOf(punch.getBadge().getId()));

            punchData.put(
                    "adjustedtimestamp",
                    punch.getAdjustedTimeStamp()
                            .format(formatter).toUpperCase(Locale.ROOT));

            punchData.put(
                    "adjustmenttype",
                    punch.getAdjustmentType().toString());

            punchData.put(
                    "terminalid",
                    String.valueOf(punch.getTerminalID()));

            punchData.put(
                    "id",
                    String.valueOf(punch.getID()));

            punchData.put(
                    "punchtype",
                    punch.getPunchType().toString());

            records.add(punchData);
        }

        // Add the punches and totals to the outer JSON object.
        json.put("punchlist", records);

        json.put(
                "totalminutes",
                String.valueOf(
                        calculateTotalMinutes(punchlist, shift)));

        json.put(
                "absenteeism",
                calculateAbsenteeism(punchlist, shift)
                        .setScale(2, RoundingMode.HALF_UP)
                        .toPlainString() + "%");

        return Jsoner.serialize(json);
    }
}

