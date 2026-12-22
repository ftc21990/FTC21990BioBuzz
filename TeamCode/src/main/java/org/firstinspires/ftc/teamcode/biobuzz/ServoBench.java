package org.firstinspires.ftc.teamcode.biobuzz;

import com.qualcomm.robotcore.eventloop.opmode.*;
import com.qualcomm.robotcore.hardware.Servo;
import static org.firstinspires.ftc.teamcode.biobuzz.RobotConfig.*;

@TeleOp(name="BIOBUZZ Servo Bench - gear disengaged")
public class ServoBench extends LinearOpMode {
    @Override public void runOpMode(){
        telemetry.addLine("Position mode only. Disengage drive gear before powering.");
        telemetry.addData("Bench enabled", ALLOW_BENCH_CENTER);
        telemetry.update();
        waitForStart();
        if(!ALLOW_BENCH_CENTER || isStopRequested())return;
        Servo servo=hardwareMap.get(Servo.class,SERVO);
        boolean centered=false;
        while(opModeIsActive()){
            if(!centered && gamepad2.y){
                telemetry.addLine("Button pressed");
                telemetry.update();
                servo.setPosition(0.5);
                centered=true;
            }
            telemetry.addLine(centered?"Sent midpoint. Wait for motion to stop.":"Gamepad 2 LB + Y sends midpoint");
            telemetry.update();
            sleep(30);
        }
    }
}
