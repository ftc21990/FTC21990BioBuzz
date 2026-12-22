package org.firstinspires.ftc.teamcode.biobuzz;

import com.qualcomm.robotcore.eventloop.opmode.*;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.PwmControl;
import static org.firstinspires.ftc.teamcode.biobuzz.RobotConfig.*;

@TeleOp(name="BIOBUZZ Small Angle Check")
public class SmallAngleCheck extends LinearOpMode {
    @Override public void runOpMode(){
        telemetry.addLine("Only after mechanical centering and clearance check.");
        telemetry.addData("Enabled",ALLOW_SMALL_CHECK);
        telemetry.update();
        waitForStart();
        if(!ALLOW_SMALL_CHECK || isStopRequested())return;
        Servo servo=hardwareMap.get(Servo.class,SERVO);
        boolean ready=false;
        while(opModeIsActive()){
            // Read the configured range only. Never change PWM settings here.
            if(servo instanceof PwmControl){
                PwmControl.PwmRange r=((PwmControl)servo).getPwmRange();
                double span=r.usPulseUpper-r.usPulseLower;
                telemetry.addData("PWM us","%.0f to %.0f",r.usPulseLower,r.usPulseUpper);
                if(span>0 && EXTERNAL_REDUCTION>0 && SHAFT_DEG_PER_US>0){
                    double slope=EXTERNAL_REDUCTION/(span*SHAFT_DEG_PER_US);
                    telemetry.addData("Unsigned nominal position/deg","%.8f",slope);
                    telemetry.addData("Expected step magnitude deg","%.2f",0.01/slope);
                }
            } else telemetry.addLine("PWM unavailable - use measured step");
            if(gamepad2.y && !gamepad2.a)ready=true;
            if(ready){
                double p=gamepad2.a ? 0.51 : 0.50;
                servo.setPosition(p);
                telemetry.addData("Command",p);
            }else telemetry.addLine("Y to center, then hold A for 0.51. Release to return.");
            telemetry.update();
            sleep(30);
        }
    }
}

