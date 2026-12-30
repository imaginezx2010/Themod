package dev.thamod.combo;

/** Every message the combo can report. */
public enum ComboStatus {
    SEARCHING("searching", Kind.PROGRESS),
    PEARL_SELECTED("pearl_selected", Kind.PROGRESS),
    PEARL_THROWN("pearl_thrown", Kind.PROGRESS),
    WIND_SELECTED("wind_selected", Kind.PROGRESS),
    WIND_THROWN("wind_thrown", Kind.PROGRESS),
    COMPLETED("completed", Kind.SUCCESS),
    PEARL_MISSING("pearl_missing", Kind.ERROR),
    WIND_MISSING("wind_missing", Kind.ERROR),
    PEARL_COOLDOWN("pearl_cooldown", Kind.ERROR),
    WIND_COOLDOWN("wind_cooldown", Kind.ERROR),
    PEARL_FAILED("pearl_failed", Kind.ERROR),
    WIND_FAILED("wind_failed", Kind.ERROR),
    MOVE_FAILED("move_failed", Kind.ERROR),
    INTERRUPTED("interrupted", Kind.ERROR);

    public enum Kind { PROGRESS, SUCCESS, ERROR }

    private final String key;
    private final Kind kind;

    ComboStatus(String key, Kind kind) {
        this.key = "thamod.status." + key;
        this.kind = kind;
    }

    public String translationKey() {
        return key;
    }

    public Kind kind() {
        return kind;
    }
}
