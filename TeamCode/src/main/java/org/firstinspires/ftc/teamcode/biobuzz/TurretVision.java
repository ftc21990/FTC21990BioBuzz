package org.firstinspires.ftc.teamcode.biobuzz;

import android.util.Size;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.robotcore.external.navigation.*;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.*;
import java.util.List;

final class TurretVision {

    final AprilTagProcessor tags = new AprilTagProcessor.Builder()
            .setTagLibrary(AprilTagGameDatabase.getBioBuzzTagLibrary())
            .setOutputUnits(DistanceUnit.INCH, AngleUnit.DEGREES)
            .build();

    final VisionPortal portal;
    boolean seen;
    String status = "Waiting for frames";

    TurretVision(HardwareMap hw) {
        tags.setDecimation(1);

        portal = new VisionPortal.Builder()
                .setCamera(hw.get(WebcamName.class, RobotConfig.CAMERA))
                .setCameraResolution(new Size(640, 480))
                .addProcessor(tags)
                .build();
    }

    void sample(TargetTracker tracker, String alliance) {
        List<AprilTagDetection> frame = tags.getFreshDetections();
        if (frame == null) return;

        seen = false;
        status = "No matching upside-down cell";
        AprilTagClusterDetection candidate = null;

        for (AprilTagDetection d : frame) {
            if (!(d instanceof AprilTagClusterDetection) || d.ftcPose == null)
                continue;

            AprilTagClusterDetection c = (AprilTagClusterDetection) d;

            if (!c.metadata.name.startsWith(alliance))
                continue;

            // Upside-down camera: an upright target may appear near 180 degrees.
            double roll = Math.abs(c.ftcPose.roll);
            boolean upright = roll < 70 || Math.abs(180 - roll) < 70;

            if (!upright) {
                if (c.metadata.name.equals(tracker.cell))
                    tracker.clear();
                continue;
            }

            if (candidate != null) {
                tracker.clear();
                status = "Ambiguous cells";
                return;
            }

            candidate = c;
        }

        if (candidate == null) {
            tracker.centeredFrames = 0;
            return;
        }

        TargetTracker.Pose p =
                tracker.at(candidate.frameAcquisitionNanoTime);

        if (p == null) {
            status = "Waiting for matching pose";
            return;
        }

        seen = true;
        status = candidate.metadata.name + " "
                + candidate.percentClusterFound + "%";

        tracker.observe(
                p,
                candidate.metadata.name,
                candidate.ftcPose.x,
                candidate.ftcPose.y,
                candidate.ftcPose.z
        );
    }
}