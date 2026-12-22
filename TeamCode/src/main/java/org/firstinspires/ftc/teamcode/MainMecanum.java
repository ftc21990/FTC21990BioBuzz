package org.firstinspires.ftc.teamcode;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

@TeleOp(name = "MainMecanum (Blocks to Java)", group = "Robot")
public class MainMecanum extends LinearOpMode {

    // Shown on the Driver Station so you can confirm the newest code is the one running.
    private static final String CODE_VERSION = "encoder-shoot v2 (non-blocking)";

    // ---- Shooter tuning ----
    // Fraction of the motor's max ticks/sec to spin the shooter at (same 35% as the old setPower(0.35)).
    private static final double SHOOTER_POWER = 0.2
    ;
    // Set this to a number (ticks/sec) to override the automatic target above. 0 = automatic.
    private static final double SHOOTER_TARGET_TPS = 0;
    // The shooter counts as "up to speed" at this fraction of the target velocity.
    private static final double SHOOTER_READY_FRACTION = 0.95;
    // How far the outtake encoder must travel while feeding a game piece. TUNE THIS.
    private static final int FEED_TICKS = 2000;
    // Safety nets so a missing/unplugged encoder can never leave the shooter running forever.
    private static final double SPINUP_TIMEOUT_SEC = 3.0;
    private static final double FEED_TIMEOUT_SEC = 3.0;

    private enum ShootState { IDLE, SPINUP, FEED }

    private DcMotor backleft;
    private DcMotor frontleft;
    private DcMotorEx shooter;
    private DcMotor intake;
    private Servo flower;
    private DcMotor frontright;
    private DcMotor backright;
    private IMU imu_IMU;
    private DcMotor outtake;

    // Manual intake/outtake toggle flags (were local variables before).
    private int i = 0;
    private int o = 0;

    // Shot state machine
    private ShootState shootState = ShootState.IDLE;
    private final ElapsedTime shootTimer = new ElapsedTime();
    private double shooterTargetVelocity = 0;
    private int feedStartTicks = 0;
    private int feedTicksTravelled = 0;
    // Results of the most recent shot, kept on screen so you can read them after it finishes.
    private String spinupResult = "-";
    private String feedResult = "-";

    /**
     * This OpMode illustrates how to program your robot to drive field relative. This means
     * that the robot drives the direction you push the joystick regardless of the current orientation of the robot.
     *
     * This OpMode assumes that you have four mecanum wheels each on its own motor named:
     *  front_left_motor, front_right_motor, back_left_motor, back_right_motor
     *
     * and that the left motors are flipped such that when they turn clockwise the wheel moves backwards
     */
    @Override
    public void runOpMode() {

        backleft = hardwareMap.get(DcMotor.class, "backleft");
        frontleft = hardwareMap.get(DcMotor.class, "frontleft");
        shooter = hardwareMap.get(DcMotorEx.class, "shooter");
        intake = hardwareMap.get(DcMotor.class, "intake");
        flower = hardwareMap.get(Servo.class, "flower");
        frontright = hardwareMap.get(DcMotor.class, "frontright");
        backright = hardwareMap.get(DcMotor.class, "backright");
        imu_IMU = hardwareMap.get(IMU.class, "imu");
        outtake = hardwareMap.get(DcMotor.class, "outtake");

        // Put initialization blocks here.
        backleft.setDirection(DcMotor.Direction.REVERSE);
        frontleft.setDirection(DcMotor.Direction.REVERSE);
        intake.setDirection(DcMotor.Direction.REVERSE);
        flower.setPosition(0);
        shooter.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);

        // This uses RUN_USING_ENCODER to be more accurate.   If you don't have the encoder wires, you should remove these
        frontleft.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        frontright.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        backleft.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        backright.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        shooter.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        // Create a RevHubOrientationOnRobot object for use with an IMU in a REV Robotics Control
        // Hub or Expansion Hub, specifying the hub's orientation on the robot via the direction
        // that the REV Robotics logo is facing and the direction that the USB ports are facing.
        imu_IMU.initialize(new IMU.Parameters(new RevHubOrientationOnRobot(RevHubOrientationOnRobot.LogoFacingDirection.UP, RevHubOrientationOnRobot.UsbFacingDirection.FORWARD)));

        telemetry.addData("Code version", CODE_VERSION);
        telemetry.update();
        waitForStart();

        if (opModeIsActive()) {
            // Put run blocks here.
            while (opModeIsActive()) {
                // Edge-triggered buttons are read every loop so presses made during a shot
                // are used up and don't fire later.
                boolean xPressed = gamepad2.xWasPressed();
                boolean shootPressed = gamepad2.rightTriggerWasPressed();

                // Shooting runs in the background: start it, then advance it one step per loop.
                // Nothing in here waits, so driving below keeps working the whole time.
                if (shootPressed) {
                    startShot();
                }
                updateShot();

                // While a shot is running the shooter owns the intake/outtake motors,
                // so the manual intake controls are ignored until it finishes.
                boolean shooting = (shootState != ShootState.IDLE);
                if (!shooting) {
                    if (xPressed) {
                        if (i == 0) {
                            intake.setPower(0.8);
                            outtake.setPower(0.5);
                            i = 1;
                        } else {
                            intake.setPower(0);
                            outtake.setPower(0);
                            i = 0;
                        }
                    }
                    if (gamepad2.a) {
                        if (o == 0) {
                            intake.setPower(1);
                            outtake.setPower(-1);
                            o = 1;
                        } else {
                            intake.setPower(0);
                            outtake.setPower(0);
                            o = 0;
                        }
                    }
                    if (gamepad2.y) {
                        if (o == 0) {
                            intake.setPower(-1);
                            o = 1;
                        } else {
                            intake.setPower(0);
                            o = 0;
                        }
                    }
                }

                if (gamepad1.a) {
                    flower.setPosition(1);
                }
                if (gamepad1.b) {
                    flower.setPosition(0);
                }

                drive(-gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x);

                telemetry.addData("Code version", CODE_VERSION);
                telemetry.addData("Shooter velocity (t/s)", shooter.getVelocity());
                telemetry.addData("Outtake position (ticks)", outtake.getCurrentPosition());
                addShotTelemetry();
                telemetry.update();
            }
        }
    }

    /**
     * Begins a shot: starts the shooter at its target velocity and moves to the SPINUP state.
     * Returns immediately. Ignored if a shot is already running.
     */
    private void startShot() {
        if (shootState != ShootState.IDLE) {
            return;
        }
        spinupResult = "-";
        feedResult = "-";
        feedTicksTravelled = 0;

        shooterTargetVelocity = (SHOOTER_TARGET_TPS > 0)
                ? SHOOTER_TARGET_TPS
                : SHOOTER_POWER * shooter.getMotorType().getAchieveableMaxTicksPerSecond();

        if (shooterTargetVelocity <= 0) {
            spinupResult = "ABORTED: target velocity is 0 - set SHOOTER_TARGET_TPS";
            feedResult = "not run";
            return;
        }

        shooter.setVelocity(shooterTargetVelocity);
        shootTimer.reset();
        shootState = ShootState.SPINUP;
    }

    /**
     * Advances the shot by one step. Call once per loop; it never waits.
     *   SPINUP: ends when the shooter ENCODER velocity reaches the target (or times out and aborts).
     *   FEED:   ends when the outtake ENCODER has moved FEED_TICKS (or times out).
     */
    private void updateShot() {
        if (shootState == ShootState.SPINUP) {
            double velocity = shooter.getVelocity();
            if (velocity >= shooterTargetVelocity * SHOOTER_READY_FRACTION) {
                spinupResult = String.format("velocity reached (%.0f t/s) after %.2f s", velocity, shootTimer.seconds());
                feedStartTicks = outtake.getCurrentPosition();
                intake.setPower(1);
                outtake.setPower(-1);
                shootTimer.reset();
                shootState = ShootState.FEED;
            } else if (shootTimer.seconds() >= SPINUP_TIMEOUT_SEC) {
                spinupResult = String.format("TIMEOUT - only reached %.0f of %.0f t/s", velocity, shooterTargetVelocity);
                feedResult = "not run";
                stopShot();
            }
        } else if (shootState == ShootState.FEED) {
            feedTicksTravelled = Math.abs(outtake.getCurrentPosition() - feedStartTicks);
            if (feedTicksTravelled >= FEED_TICKS) {
                feedResult = String.format("ticks reached (%d/%d) after %.2f s", feedTicksTravelled, FEED_TICKS, shootTimer.seconds());
                stopShot();
            } else if (shootTimer.seconds() >= FEED_TIMEOUT_SEC) {
                feedResult = String.format("TIMEOUT - only %d/%d ticks (is the outtake encoder plugged in?)", feedTicksTravelled, FEED_TICKS);
                stopShot();
            }
        }
    }

    /**
     * Stops the shooter, intake and outtake and returns to IDLE.
     * Also clears the manual toggle flags so they match the motors (which are now all off).
     */
    private void stopShot() {
        shooter.setPower(0);
        intake.setPower(0);
        outtake.setPower(0);
        i = 0;
        o = 0;
        shootState = ShootState.IDLE;
    }

    /**
     * Live shot info while shooting, plus how the last shot's two phases ended.
     */
    private void addShotTelemetry() {
        telemetry.addData("Shot state", shootState);
        if (shootState == ShootState.SPINUP) {
            telemetry.addData("Velocity / target (t/s)", "%.0f / %.0f", shooter.getVelocity(), shooterTargetVelocity);
        } else if (shootState == ShootState.FEED) {
            telemetry.addData("Feed ticks", "%d / %d", feedTicksTravelled, FEED_TICKS);
        }
        telemetry.addData("Last spin-up", spinupResult);
        telemetry.addData("Last feed", feedResult);
    }

    /**
     * This takes field relative, converts to field relative and drives the robot
     */
    private void drive_relative(float forward_relative, float right_relative, float rotate_relative) {
        double theta;
        double r;

        theta = Math.atan2(forward_relative, right_relative) / Math.PI * 180;
        r = Math.sqrt(forward_relative * forward_relative + right_relative * right_relative);
        theta = AngleUnit.DEGREES.normalize(theta - imu_IMU.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES));
        drive((float) (r * Math.sin(theta / 180 * Math.PI)), (float) (r * Math.cos(theta / 180 * Math.PI)), rotate_relative);
    }

    /**
     * Thanks to FTC16072 for sharing this code!
     */
    private void drive(float forward, float right, float rotate) {
        double maxPower;
        float frontLeftPower;
        float frontRightPower;
        float backRightPower;
        float backLeftPower;
        double maxSpeed;

        maxPower = 1;
        frontLeftPower = forward + right + rotate;
        frontRightPower = forward - (right + rotate);
        backRightPower = forward + (right - rotate);
        backLeftPower = forward - (right - rotate);
        // This is needed to make sure we don't pass > 1.0 to any wheel.
        // It allows us to keep all of the motors in proportion to what they should
        // be and not get clipped
        maxPower = Math.max(maxPower, Math.abs(frontLeftPower));
        maxPower = Math.max(maxPower, Math.abs(frontRightPower));
        maxPower = Math.max(maxPower, Math.abs(backLeftPower));
        maxPower = Math.max(maxPower, Math.abs(backRightPower));
        // Change maxSpeed to be less than 1 for outreaches.  Do NOT change to be greater than 1
        maxSpeed = 0.75;
        frontleft.setPower(maxSpeed * (frontLeftPower / maxPower));
        frontright.setPower(maxSpeed * (frontRightPower / maxPower));
        backleft.setPower(maxSpeed * (backLeftPower / maxPower));
        backright.setPower(maxSpeed * (backRightPower / maxPower));
    }
}