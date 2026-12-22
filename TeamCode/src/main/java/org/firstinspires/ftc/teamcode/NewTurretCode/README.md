# Four-hour mentoring lab | rotating camera
Use this version instead of the older fixed-camera add-on. Never mix the two. No autonomous files need editing. This package assumes your team has RobotHardware with accessible shooter, intake, outtake and flower as in AutoShootPark and NewAutoPath. Build before operating. No autonomous start pose is applied in TeleOp.

## Time boxes and handoffs
- 0-30 min. One student owns Gradle and integration, one pair handles mechanical fit, another logs observations and checks hardware names. Pick one robot operator. Run the camera-only test first. Do not run two OpModes at once.
- 30-90 min. With a mentor, verify servo position mode and disengage the drive gear with power off. Enable ALLOW_BENCH_CENTER alone. In Servo Bench, gamepad 2 LB + Y requests midpoint. Wait for stop, power off and align the turret forward before engaging the gear. Disable that flag. Secure camera and anchor a slack USB loop clear of the gear and ball path. Verify clearance both ways. Zero travel margin means stop here.
- 90-135 min. With midpoint and small travel verified, enable ALLOW_SMALL_CHECK alone. In Small Angle Check, gamepad 2 Y centers. Hold A to command 0.51, release to return. Measure the signed turret change from 0.50. Left positive viewed from above. POSITION_PER_DEG = 0.01 divided by signed measured degrees. Repeat and stop if inconsistent or near zero. Disable the check. Limit travel to the verified range. Do not assume +/-15 is safe.
- 135-195 min. Enter camera and pivot offsets. First test with all flags off and turret forward. Then enable only ENABLE_TURRET after checking center and slope. With drivetrain stationary, Y initializes once, hold A to track. Start a few degrees off. If error grows, release A and check the sign. Try both sides. Confirm no hunting and no cable tension.
- 195-240 min. Test slow strafing, slow chassis rotation, a covered camera, wrong alliance and reacquisition. Record error, FPS and failures. Save known-good values. Leave wheel and transport flags off if time runs short.

## Teacher check
Ask students why the same target appears to move when the camera pans. The tracker interpolates the estimated turret orientation at capture time, rotates camera offsets about the pivot, then uses Pedro to predict the target from the current pivot. Visual error checks three centered observations. A command cannot tell whether the servo slipped or stalled. Avoid rapid motion. Release A to hold, B clears the track. No automatic blind sweep. If no target, turn the chassis or use the manual jog. No encoder means no verified mechanical angle.

## Team integration
This replaces the previous add-on. Keep existing RobotHardware, pedro/Constants and autonomous files. Remove the earlier BioBuzzTeleOp.java if you installed it, since TrackingCommands now accepts robot.shooter. Copy the new biobuzz package as a unit. Do not copy tests into TeamCode. The turret is mapped separately as a positional Servo named turret when enabled. Camera Only never constructs RobotHardware.

New gamepad 2 controls after calibration:
- ENABLE_FLOWER permits X down and right stick click up. Verify 1 down and 0 up against your actual servo limits first.
- ENABLE_TRANSPORT permits LT collect (intake positive, outtake negative). Both triggers released stops transport.
- After calibration hold A + RT for spin request. Check aim visually. When RPM stable and Feed armed appear, hold RB to feed (both positive). Release RB to stop feeding. Re-arm by releasing RB when stable if speed drops. B overrides while held. Servo stays at last position. No automatic ball release.
- Keep ENABLE_WHEELS off while the encoder is absent or unverified. No fixed power fallback. Test collecting and the arm separately. Prior autonomous timings and power do not determine measured RPM.
- No true turret feedback. Use an upright turret-mounted camera. The servo angle is estimated from the rate-limited command at frame time.

# BIOBUZZ | Pedro + Ivy
Targets public Pedro Quickstart revhub 3.0.2, FTC SDK 12.0.0, Ivy pedro 1.1.1.
https://pedropathing.com/docs/pathing/guide/teleop-usage
https://pedropathing.com/docs/ivy
https://ftc-docs.firstinspires.org/en/latest/tech_tips/tech-tips/tech-tip-apriltag-clusters/tech-tip-apriltag-clusters.html

## Install
Copy TeamTeamBioBuzzTeleOp.java and the biobuzz folder into TeamCode/src/main/java/org/firstinspires/ftc/teamcode/ alongside pedro. Keep your tuned pedro/Constants.java. If your team moved Constants, adjust the import in TeamBioBuzzTeleOp. If absent, add this line inside dependencies in the root build.dependencies.gradle and sync Gradle:

    implementation 'com.pedropathing.ivy:pedro:1.1.1'

Build TeamCode. Camera must be named Webcam 1 or change RobotConfig.CAMERA. Use a single camera owner. Camera Only runs without initializing any motors. Team BIOBUZZ Pedro + Ivy enables the drivetrain immediately at START. The turret and wheel flags default off. Your existing RobotHardware constructor runs at init. Check its startup behavior. The new code zeros shooter, intake and outtake even with flags off.

## First session
1. Run BIOBUZZ Camera Only. With camera upright on the rotating turret, check FPS, cluster name, roll, range and bearing from both field halves. Position it so tags remain visible. Keep the lens and scoring direction parallel in yaw or measure YAW.
2. In RobotConfig measure CAM_F and CAM_L in inches from the pivot along the turret axes. Measure PIVOT_F and PIVOT_L from Pedro's pose origin along chassis axes. Positive forward and left. PITCH is upward tilt in degrees, YAW positive left. Zero camera roll assumed. Confirm Pedro's position, heading and pod configuration. Test with robot stationary first.
3. Run BIOBUZZ Pedro Team BIOBUZZ Pedro + Ivy. Gamepad 1 left stick drives, right X turns, LB slows. Gamepad 2 D-pad left/right selects red/blue and up/down selects POLLEN/NECTAR. With outputs disabled compare indicated distance and angle with actual field measurements. Positive angles turn left. Move sideways and turn slowly. Confirm the goal stays in place. Do not reset Pedro pose during tracking.
4. Tracking needs three consistent observations, roll magnitude under 70 degrees and capture times bracketing Pedro samples. No matching pose means check the camera timestamp clock, FPS and loop timing. After 180 ms without a verified observation, wheels stop being commanded to speed. After 450 ms tracking holds its last servo command. A moving HIVE or unseen tip can invalidate the estimate sooner. Release controls during tipping.
5. Have the team verify servo position mode, center and clearance before enabling. CENTER is the measured forward servo command. POSITION_PER_DEG is change in normalized servo position divided by measured change in signed turret degrees, including reduction. MIN_DEG and MAX_DEG must lie within tested cable and mechanical limits. The provided +/-15 degrees and 30 deg/s are placeholders. Y sends the center command directly once per run and can cause immediate motion. Start at verified center. Enable only after calibration.
6. Hold gamepad 2 A to track. LB + right stick X manually jogs instead. Release A to hold. Hold B to clear tracking and stop wheel commands. This does not disable servo holding power or the drivetrain. The code chooses the nearest equivalent reachable angle, holding if a return over 180 degrees would be needed. With no legal angle, turn the chassis. This is command-based estimation. A three-wire servo cannot confirm physical alignment or a stall.
7. Flywheel.java uses encoder velocity. The existing robot.shooter must support DcMotorEx. Verify SHOOTER_SIGN and TICKS_PER_WHEEL_REV. Include external gearing. Set a verified ceiling MAX_RPM and positive TOLERANCE_RPM. Enter at least two rows per game piece in ascending distance order, e.g. {{distanceA,rpmA},{distanceB,rpmB}} using your measured numbers. Use horizontal distance from turret pivot to opening. Outside the table, speed is disabled. Set ENABLE_WHEELS only after calibration. Keep game pieces out during initial spin checks. With A tracking and Y centering already complete, hold gamepad 2 RT to request speed. Release RT to stop. RPM stable means all encoder velocities stayed in tolerance for 250 ms. It does not confirm aim. This assumes stationary scoring and has no motion lead.

## Add to an existing iterative TeleOp instead
Import org.firstinspires.ftc.teamcode.biobuzz.TrackingCommands and com.pedropathing.ivy.Scheduler.
Field: private TrackingCommands tracking;
init(): Scheduler.reset(); once before scheduling anything, then tracking = new TrackingCommands(hardwareMap, robot.shooter);
start(): Scheduler.schedule(tracking.command(follower, gamepad2, telemetry));
loop(): keep your existing drive controls, then follower.update(); Scheduler.execute(); telemetry.update(); each once, in order.
stop(): tracking.close(); Scheduler.reset();
Keep a single follower. Remove duplicate servo, motor and camera writers. Copy the operator and transport methods and feedArmed field. Call operator(tracking) immediately after Scheduler.execute(). Zero transport and shooter in finally. Remap gamepad2 in TrackingCommands if necessary. Reserve the same tracking object with requiring(tracking) for any conflicting Ivy command. For LinearOpMode, schedule after waitForStart and close in finally.

## Optional desktop tests
From this extracted folder, before changing camera defaults, with a JDK:
    javac -d classes biobuzz/RobotConfig.java biobuzz/TargetTracker.java tests/MathChecks.java
    java -cp classes org.firstinspires.ftc.teamcode.biobuzz.MathChecks
These checks cover geometry, timing and interpolation. They do not exercise FTC hardware or Android.


