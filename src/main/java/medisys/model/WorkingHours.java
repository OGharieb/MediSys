package medisys.model;

import java.io.Serializable;
import java.time.LocalTime;

public class WorkingHours implements Serializable {
    private final LocalTime start;
    private final LocalTime end;

    public WorkingHours(LocalTime start, LocalTime end) {
        if (start == null || end == null) {
            throw new IllegalArgumentException("Start and end times cannot be null");
        }
        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("End time must be after start time");
        }
        this.start = start;
        this.end = end;
    }
    public LocalTime getStart() {
        return start;
    }

    public LocalTime getEnd() {
        return end;
    }

    public boolean includes(LocalTime time) {
        return !time.isBefore(start) && !time.isAfter(end);
    }

    // Helper for loading "09:00-15:00" from a file later
    public static WorkingHours parse(String text) {
        String[] parts = text.trim().split("-");
        LocalTime startTime = LocalTime.parse(parts[0].trim());
        LocalTime endTime = LocalTime.parse(parts[1].trim());
        return new WorkingHours(startTime, endTime);
    }

    @Override
    public String toString() {
        return start + "-" + end;
    }
}

    


