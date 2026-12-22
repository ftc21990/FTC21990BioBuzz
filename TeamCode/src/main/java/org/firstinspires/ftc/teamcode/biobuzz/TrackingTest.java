package org.firstinspires.ftc.teamcode.biobuzz;

import com.qualcomm.robotcore.eventloop.opmode.*;
import org.firstinspires.ftc.vision.apriltag.*;

@TeleOp(name="BIOBUZZ Camera Only")
public class TrackingTest extends LinearOpMode {
    @Override public void runOpMode(){
        TurretVision vision=new TurretVision(hardwareMap);
        try{
            waitForStart();
            while(opModeIsActive()){
                telemetry.addData("Camera",vision.portal.getCameraState());
                telemetry.addData("FPS",vision.portal.getFps());
                for(AprilTagDetection d:vision.tags.getDetections()){
                    if(!(d instanceof AprilTagClusterDetection) || d.ftcPose==null)continue;
                    AprilTagClusterDetection c=(AprilTagClusterDetection)d;
                    telemetry.addData(c.metadata.name,"%d%% | bearing %.1f | roll %.1f | range %.1f in",
                        c.percentClusterFound,d.ftcPose.bearing,d.ftcPose.roll,d.ftcPose.range);
                }
                telemetry.update();sleep(40);
            }
        }finally{vision.portal.close();}
    }
}
