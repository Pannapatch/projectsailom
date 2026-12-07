
package model;

public abstract class Room {

    private String name;
    private int crewCount;
    private double protectionTime;
    private double initialProtectionTime;
    private double criticalTime;
    private RoomStatus status;

    private static final double CRITICAL_DURATION =
            GameConfig.CRITICAL_DURATION;

    public Room(String name, int crewCount, double initialProtectionTime) {

        setName(name);
        setCrewCount(crewCount);
        setInitialProtectionTime(initialProtectionTime);

        this.protectionTime = initialProtectionTime;
        this.criticalTime = CRITICAL_DURATION;
        this.status = RoomStatus.SECURE;
    }

    public void applyProtection(double seconds) {
        if (seconds <= 0) {
            throw new IllegalArgumentException(
                    "Protection time must be positive");
        }

        if (status == RoomStatus.BREACHED) {
            return;
        }

        setProtectionTime(getProtectionTime() + seconds);
        setCriticalTime(CRITICAL_DURATION);
        setStatus(RoomStatus.SECURE);
    }

    public void update(double elapsedSeconds) {
        if (elapsedSeconds < 0) {
            throw new IllegalArgumentException(
                    "Elapsed time cannot be negative");
        }

        if (elapsedSeconds == 0 ||
                status == RoomStatus.BREACHED) {
            return;
        }

        double remainingTime = elapsedSeconds;

        if (status == RoomStatus.SECURE) {

            if (remainingTime < protectionTime) {
                protectionTime -= remainingTime;
                return;
            }

            remainingTime -= protectionTime;
            protectionTime = 0;
            status = RoomStatus.CRITICAL;
        }

        if (status == RoomStatus.CRITICAL) {

            if (remainingTime >= criticalTime) {
                criticalTime = 0;
                status = RoomStatus.BREACHED;
            } else {
                criticalTime -= remainingTime;
            }
        }
    }

    // Getters

    public String getName() {
        return name;
    }

    public int getCrewCount() {
        return crewCount;
    }

    public double getProtectionTime() {
        return protectionTime;
    }

    public double getInitialProtectionTime() {
        return initialProtectionTime;
    }

    public double getCriticalTime() {
        return criticalTime;
    }

    public RoomStatus getStatus() {
        return status;
    }

    // Setters

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Room name cannot be null or blank");
        }

        this.name = name;
    }

    public void setCrewCount(int crewCount) {
        if (crewCount <= 0) {
            throw new IllegalArgumentException(
                    "Crew count must be positive");
        }

        this.crewCount = crewCount;
    }

    public void setProtectionTime(double protectionTime) {
        if (protectionTime < 0) {
            throw new IllegalArgumentException(
                    "Protection time cannot be negative");
        }

        if (status == RoomStatus.BREACHED && protectionTime > 0) {
            throw new IllegalStateException(
                    "Cannot restore a breached room");
        }

        this.protectionTime = protectionTime;
    }

    public void setInitialProtectionTime(double initialProtectionTime) {
        if (initialProtectionTime <= 0) {
            throw new IllegalArgumentException(
                    "Initial protection time must be positive");
        }

        this.initialProtectionTime = initialProtectionTime;
    }

    public void setCriticalTime(double criticalTime) {
        if (criticalTime < 0) {
            throw new IllegalArgumentException(
                    "Critical time cannot be negative");
        }

        this.criticalTime = criticalTime;
    }

    public void setStatus(RoomStatus status) {
        if (status == null) {
            throw new IllegalArgumentException(
                    "Room status cannot be null");
        }

        if (this.status == RoomStatus.BREACHED &&
                status != RoomStatus.BREACHED) {
            throw new IllegalStateException(
                    "Cannot restore a breached room");
        }

        if (status == RoomStatus.SECURE && protectionTime <= 0) {
            throw new IllegalStateException(
                    "A secure room must have protection time remaining");
        }

        if (status == RoomStatus.CRITICAL && criticalTime <= 0) {
            throw new IllegalStateException(
                    "A critical room must have critical time remaining");
        }

        this.status = status;
    }
    public void reset() {
        protectionTime = initialProtectionTime;
        criticalTime = CRITICAL_DURATION;
        status = RoomStatus.SECURE;

        resetAdditionalState();
    }

    protected void resetAdditionalState(){}
}
