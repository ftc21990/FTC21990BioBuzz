package org.firstinspires.ftc.teamcode.NewTurretCode;

import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Scheduler;
import com.qualcomm.robotcore.eventloop.opmode.*;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.biobuzz.TrackingCommands;
import static org.firstinspires.ftc.teamcode.biobuzz.RobotConfig.*;

@TeleOp(name="Team BIOBUZZ Pedro + Ivy")
public class TeamBioBuzzTeleOp extends LinearOpMode {
    private RobotHardware robot;
    private boolean feedArmed;

    private void transport(double intake,double outtake){
        robot.intake.setPower(intake);
        robot.outtake.setPower(outtake);
    }

    private void operator(TrackingCommands tracking){
        boolean request=tracking.feedPermit() && gamepad2.a &&
            gamepad2.right_trigger>.5 && !gamepad2.left_bumper && !gamepad2.b;
        if(!request) feedArmed=false;
        else if(!gamepad2.right_bumper) feedArmed=true;
        boolean feed=ENABLE_TRANSPORT && request && feedArmed && gamepad2.right_bumper;
        boolean collect=ENABLE_TRANSPORT && !gamepad2.b && gamepad2.left_trigger>.5 &&
            gamepad2.right_trigger<.1 && !gamepad2.right_bumper;
        if(feed)transport(1,1);
        else if(collect)transport(1,-1);
        else transport(0,0);
        if(ENABLE_FLOWER && !gamepad2.b && !feed){
            if(gamepad2.x)robot.flower.setPosition(ARM_DOWN);
            else if(gamepad2.right_stick_button)robot.flower.setPosition(ARM_UP);
        }
        telemetry.addData("Transport",feed?"FEED":collect?"COLLECT":"OFF");
        telemetry.addData("Feed armed",feedArmed);
        telemetry.addData("Transport / flower enabled","%b / %b",ENABLE_TRANSPORT,ENABLE_FLOWER);
    }

    @Override public void runOpMode(){
        Scheduler.reset();
        robot=new RobotHardware(hardwareMap);
        Follower follower=null;
        TrackingCommands tracking=null;
        try{
            transport(0,0);
            robot.shooter.setPower(0);
            follower=Constants.create(hardwareMap);
            tracking=new TrackingCommands(hardwareMap,robot.shooter);
            telemetry.addLine("Gamepad 1 drives. Gamepad 2 operates mechanisms.");
            telemetry.update();
            waitForStart();
            if(isStopRequested())return;
            Scheduler.schedule(tracking.command(follower,gamepad2,telemetry));
            while(opModeIsActive()){
                double scale=gamepad1.left_bumper ? 0.3 : 1.0;
                follower.manual(-gamepad1.left_stick_y*scale,
                    gamepad1.left_stick_x*scale,gamepad1.right_stick_x*scale);
                follower.update();
                Scheduler.execute();
                operator(tracking);
                telemetry.update();
            }
        }finally{
            transport(0,0);
            robot.shooter.setPower(0);
            if(follower!=null){follower.stop();follower.update();}
            Scheduler.reset();
            if(tracking!=null)tracking.close();
        }
    }
}
