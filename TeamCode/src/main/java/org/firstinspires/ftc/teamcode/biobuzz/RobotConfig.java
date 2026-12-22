
package org.firstinspires.ftc.teamcode.biobuzz;

public final class RobotConfig {

    // ALLIANCE
    public static final String AUTO_ALLIANCE = "RED";

    // AUTONOMOUS
    public static final boolean AUTO_DRIVE = false;
    public static final boolean AUTO_TURRET = false;

    // HARDWARE
    public static final String CAMERA = "Webcam 1";
    public static final String SERVO = "turret";

    // SAFETY
    public static final boolean ALLOW_BENCH_CENTER = false;
    public static final boolean ALLOW_SMALL_CHECK = true;

    // ENABLED HARDWARE
    public static final boolean ENABLE_TURRET = true;
    public static final boolean ENABLE_WHEELS = false;
    public static final boolean ENABLE_TRANSPORT = false;
    public static final boolean ENABLE_FLOWER = false;

    // CAMERA GEOMETRY
    // Camera faces forward when turret is centered.
    // Camera is mounted level and upright.
    // Camera position relative to the turret pivot
    public static final double CAM_F = 4.92;
    public static final double CAM_L = 0.0;

    // Camera orientation relative to turret forward
    public static final double PITCH = 0.0;
    public static final double YAW = 0.0;

    // Turret pivot offsets
    public static final double PIVOT_F = 0.0;
    public static final double PIVOT_L = 0.0;
    // GOBILDA 3208-0004-0001
    public static final double EXTERNAL_REDUCTION = 2.75;

    // GOBILDA 5-TURN SERVO
    public static final double SHAFT_DEG_PER_US = 0.90;

    // SERVO CENTER
    public static final double CENTER = 0.5;

    // Assumes 1800 degrees shaft travel over
    // the configured normalized PWM range.
    public static final double POSITION_PER_DEG =
            EXTERNAL_REDUCTION / 1800.0;

    // TURRET LIMITS
    public static final double MIN_DEG = -90.0;
    public static final double MAX_DEG = 90.0;

    // MOVEMENT
    public static final double DEG_PER_SEC = 30.0;
    public static final double LOCK_DEG = 2.0;

    // FLOWER
    public static final double ARM_DOWN = 1.0;
    public static final double ARM_UP = 0.0;

    // SHOOTER - DISABLED UNTIL CALIBRATED
    public static final int SHOOTER_SIGN = -1;
    public static final double TICKS_PER_WHEEL_REV = 0;
    public static final double MAX_RPM = 0;
    public static final double TOLERANCE_RPM = 0;

    // SHOOTER DISTANCE TABLES
    public static final double[][] POLLEN = {};
    public static final double[][] NECTAR = {};

    private RobotConfig() {}
}
