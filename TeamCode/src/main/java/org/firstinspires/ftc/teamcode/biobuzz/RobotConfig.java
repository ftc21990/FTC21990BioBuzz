package org.firstinspires.ftc.teamcode.biobuzz;

public final class RobotConfig {
    public static final String AUTO_ALLIANCE="RED";
    public static final boolean AUTO_DRIVE=false, AUTO_TURRET=false;
    private RobotConfig() {}
    public static final String CAMERA="Webcam 1", SERVO="turret";
    // Set these independently after checking hardware. No writes by default.
    public static final boolean ALLOW_BENCH_CENTER=false, ALLOW_SMALL_CHECK=false;
    public static final boolean ENABLE_TURRET=false, ENABLE_WHEELS=false;
    // Upright rotating camera. CAM relative to pivot in rotating frame, PIVOT relative to Pedro origin (inches).
    // Positive forward, left, up tilt, and counterclockwise yaw.
    public static final double CAM_F=0, CAM_L=0, PITCH=0, YAW=0;
    public static final double PIVOT_F=0, PIVOT_L=0;
    // External servo-shaft turns per turret turn. Confirm stock gearing before use.
    public static final double EXTERNAL_REDUCTION=2.75, SHAFT_DEG_PER_US=0.90;
    // Replace with measured values on your actual PWM settings. Signed slope.
    public static final double CENTER=0.5, POSITION_PER_DEG=Double.NaN;
    public static final double MIN_DEG=-15, MAX_DEG=15, DEG_PER_SEC=30;
    public static final double LOCK_DEG=2.0; // starting tolerance, verify on field
    // Confirm against your Hardware constructor and actual gear train.
    public static final boolean ENABLE_TRANSPORT=false, ENABLE_FLOWER=false;
    public static final double ARM_DOWN=1, ARM_UP=0;
    public static final int SHOOTER_SIGN=-1;
    public static final double TICKS_PER_WHEEL_REV=0, MAX_RPM=0, TOLERANCE_RPM=0;
    // Rows are {horizontal inches from pivot, measured wheel RPM}.
    public static final double[][] POLLEN={}, NECTAR={};
}





