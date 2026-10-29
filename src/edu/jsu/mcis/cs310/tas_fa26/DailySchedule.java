
package edu.jsu.mcis.cs310.tas_fa26;

import java.time.Duration;
import java.time.LocalTime;
import java.util.Map;

/**
 * <p>Represents the schedule parameters for a shift.</p>
 *
 * @author Chandler Long
 */
public class DailySchedule {
    
    private LocalTime shiftStart;
    private LocalTime shiftStop;
    private LocalTime lunchStart;
    private LocalTime lunchStop;
    private Integer roundInterval;
    private Integer gracePeriod;
    private Integer dockPenalty;
    private Integer lunchThreshold;
    private Integer shiftDuration;
    private Integer lunchDuration;

    /**
     * <p>Constructs a new DailySchedule instance by parsing configuration values from a map.</p>
     *
     * @param values a map containing shift schedule parameters as strings
     */
    public DailySchedule(Map<String, String> values) {
        this.shiftStart = LocalTime.parse(values.get("shiftStart"));
        this.shiftStop = LocalTime.parse(values.get("shiftStop"));
        this.roundInterval = Integer.valueOf(values.get("roundInterval"));
        this.gracePeriod = Integer.valueOf(values.get("gracePeriod"));
        this.dockPenalty = Integer.valueOf(values.get("dockPenalty"));
        this.lunchStart = LocalTime.parse(values.get("lunchStart"));
        this.lunchStop = LocalTime.parse(values.get("lunchStop"));
        this.lunchThreshold = Integer.valueOf(values.get("lunchThreshold"));
        
        this.shiftDuration = calculateDuration(this.shiftStart, this.shiftStop);
        this.lunchDuration = calculateDuration(this.lunchStart, this.lunchStop);
    }

    /**
     * <p>Calculates the duration in minutes between two times, adjusting for midnight crossover.</p>
     *
     * @param start the starting time
     * @param stop  the stopping time
     * @return the total duration in minutes
     */
    private Integer calculateDuration(LocalTime start, LocalTime stop) {
        long minutes = Duration.between(start, stop).toMinutes();
        if (minutes < 0) {
            minutes += 24 * 60;
        }
        return (int) minutes;
    }

    /**
     * <p>Retrieves the scheduled start time of the shift.</p>
     *
     * @return the shift start time
     */
    public LocalTime getShiftStart() {
        return shiftStart;
    }

    /**
     * <p>Retrieves the scheduled stop time of the shift.</p>
     *
     * @return the shift stop time
     */
    public LocalTime getShiftStop() {
        return shiftStop;
    }

    /**
     * <p>Retrieves the scheduled start time of the lunch break.</p>
     *
     * @return the lunch start time
     */
    public LocalTime getLunchStart() {
        return lunchStart;
    }

    /**
     * <p>Retrieves the scheduled stop time of the lunch break.</p>
     *
     * @return the lunch stop time
     */
    public LocalTime getLunchStop() {
        return lunchStop;
    }

    /**
     * <p>Retrieves the rounding interval applied to punches.</p>
     *
     * @return the rounding interval in minutes
     */
    public Integer getRoundInterval() {
        return roundInterval;
    }

    /**
     * <p>Retrieves the grace period allowed before applying penalties.</p>
     *
     * @return the grace period in minutes
     */
    public Integer getGracePeriod() {
        return gracePeriod;
    }

    /**
     * <p>Retrieves the docking penalty applied for late arrivals or early departures.</p>
     *
     * @return the docking penalty in minutes
     */
    public Integer getDockPenalty() {
        return dockPenalty;
    }

    /**
     * <p>Retrieves the threshold required to trigger lunch break deductions.</p>
     *
     * @return the lunch threshold in minutes
     */
    public Integer getLunchThreshold() {
        return lunchThreshold;
    }

    /**
     * <p>Retrieves the calculated duration of the total shift (excluding lunch break adjustments).</p>
     *
     * @return the shift duration in minutes
     */
    public Integer getShiftDuration() {
        return shiftDuration;
    }

    /**
     * <p>Retrieves the calculated duration of the lunch break.</p>
     *
     * @return the lunch duration in minutes
     */
    public Integer getLunchDuration() {
        return lunchDuration;
    }
}