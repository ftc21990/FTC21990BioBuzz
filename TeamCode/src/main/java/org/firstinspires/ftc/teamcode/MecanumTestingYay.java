/*
package org.firstinspires.ftc.teamcode;

import com.pedropathing.follower.Follower;
import com.pedropathing.geometry.Pose;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.pedroPathing.Constants;

*/
/**
 * Test OpMode: the turret aims at a field point using Pedro Pathing's pose.
 * Push the robot around by hand and the turret should keep pointing at the target.
 *
 * Controls (gamepad 1):
 *   A                  : toggle odometry auto-aim on/off
 *   Left/Right bumper  : previous / next aim target
 *   B                  : re-set the robot's pose to the START pose (robot must be placed there)
 *   Right stick X      : rotate turret manually (when auto-aim is off)
 *   D-pad up           : turret to 0 deg (when auto-aim is off)
 *
 * Pedro coordinates: inches, heading in radians, 0 = facing +X, counter-clockwise positive.
 *
 * Pedro cannot detect where the robot starts. You tell it with setStartingPose(), and the
 * robot must be physically placed at that pose (same spot, same facing) before pressing INIT.
 *//*

@TeleOp(name = "BioBuzz Turret Test", group = "Turret")
public class BioBuzzTurretTest extends LinearOpMode {

    // ---------------- CONFIG ----------------
    // Where the robot is placed at the start, in Pedro field coordinates (inches).
    // Estimated from your field screenshot (robot at bottom of field, facing up/+Y).
    // Verify with a tape measure: the aim is only as accurate as this pose.
    private static final double START_X = 57.0;
    private static final double START_Y = 9.5;
    private static final double START_HEADING_DEG = 90.0;

    private static class AimTarget {
        final String name;
        final double x;
        final double y;

        AimTarget(String name, double x, double y) {
            this.name = name;
            this.x = x;
            this.y = y;
        }
    }

    // Aim points in Pedro field coordinates (inches). ESTIMATED from your field screenshot
    // (about +/- 4 in). Replace with exact numbers from the game manual / field drawings,
    // and delete the ones you don't need. Note the hives are seesaws, so a cell moves a bit
    // when its hive tips.
    private static final AimTarget[] TARGETS = {
            new AimTarget("Red hive, upper cell", 58.8, 89.5),
            new AimTarget("Red hive, lower cell", 58.8, 59.5),
            new AimTarget("Blue hive, upper cell", 85.2, 84.5),
            new AimTarget("Blue hive, lower cell", 85.2, 54.5),
    };

    // If true, start from the pose the last Autonomous saved in PoseStorage (when there is one).
    private static final boolean USE_SAVED_POSE = false;
    // ----------------------------------------

    private static final double MANUAL_DEG_PER_SEC = 120.0;
    private static final double DEADBAND = 0.05;

    @Override
    public void runOpMode() throws InterruptedException {
        Pose startPose = new Pose(START_X, START_Y, Math.toRadians(START_HEADING_DEG));

        Follower follower = Constants.createFollower(hardwareMap);
        if (USE_SAVED_POSE && PoseStorage.lastPose != null) {
            follower.setStartingPose(PoseStorage.lastPose);
        } else {
            follower.setStartingPose(startPose);
        }

        BioBuzzTurret turret = new BioBuzzTurret(hardwareMap);

        boolean autoAim = true;
        int targetIndex = 0;
        boolean lastA = false;
        boolean lastB = false;
        boolean lastLeftBumper = false;
        boolean lastRightBumper = false;
        ElapsedTime loopTimer = new ElapsedTime();

        telemetry.addLine("Robot at START pose and turret at 0 deg (forward)? Press START.");
        telemetry.update();

        waitForStart();
        loopTimer.reset();

        while (opModeIsActive()) {
            double dt = loopTimer.seconds();
            loopTimer.reset();

            follower.update();
            Pose pose = follower.getPose();

            // Toggle auto-aim on a new press of A
            boolean a = gamepad1.a;
            if (a && !lastA) {
                autoAim = !autoAim;
            }
            lastA = a;

            // Re-set the pose to the START pose on a new press of B
            boolean b = gamepad1.b;
            if (b && !lastB) {
                follower.setStartingPose(startPose);
            }
            lastB = b;

            // Cycle the aim target with the bumpers
            boolean leftBumper = gamepad1.left_bumper;
            boolean rightBumper = gamepad1.right_bumper;
            if (rightBumper && !lastRightBumper) {
                targetIndex = (targetIndex + 1) % TARGETS.length;
            }
            if (leftBumper && !lastLeftBumper) {
                targetIndex = (targetIndex - 1 + TARGETS.length) % TARGETS.length;
            }
            lastRightBumper = rightBumper;
            lastLeftBumper = leftBumper;

            AimTarget target = TARGETS[targetIndex];

            if (autoAim) {
                turret.aimAtFieldPoint(pose.getX(), pose.getY(), pose.getHeading(),
                        target.x, target.y);
            } else {
                double stick = gamepad1.right_stick_x;
                if (Math.abs(stick) > DEADBAND) {
                    // Negative so pushing right turns clockwise (negative angle)
                    turret.adjustTargetDeg(-stick * MANUAL_DEG_PER_SEC * dt);
                }
                if (gamepad1.dpad_up) {
                    turret.setTargetDeg(0.0);
                }
            }

            turret.update(dt);

            telemetry.addData("Auto-aim", autoAim);
            telemetry.addData("Aim target", "%s (%.1f, %.1f)", target.name, target.x, target.y);
            telemetry.addData("Robot X / Y (in)", "%.1f / %.1f", pose.getX(), pose.getY());
            telemetry.addData("Heading (deg)", "%.1f", Math.toDegrees(pose.getHeading()));
            telemetry.addData("Target angle (deg)", "%.1f", turret.getTargetDeg());
            telemetry.addData("Commanded angle (deg)", "%.1f", turret.getCommandedDeg());
            telemetry.addData("At target", turret.atTarget());
            telemetry.update();
        }
    }
}*/
