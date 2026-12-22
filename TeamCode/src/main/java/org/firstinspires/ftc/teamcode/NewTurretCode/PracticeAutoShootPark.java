package org.firstinspires.ftc.teamcode.NewTurretCode;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.pedro.Constants;

import org.firstinspires.ftc.teamcode.biobuzz.TrackingCommands;
import static org.firstinspires.ftc.teamcode.biobuzz.RobotConfig.*;

@Autonomous(name="PracticeAutoShootPark",group="Practice")
public class PracticeAutoShootPark extends LinearOpMode {
    private Follower follower;


    private final PoseFactory poseFactory = PoseFactory.degrees();
    private final Pose start = poseFactory.of(58.7571, 8.1969, 90);
    private final Pose point1 = poseFactory.of(10.6316, 95.3974, 90);
    private final Pose point1Control1 = poseFactory.of(9.8343, 53.1438, 0);

    private TrackingCommands tracker;
    private String result="";
    private int checks;
    private long began, locked;
    private boolean passed, finished;
    private Command check(){
        return Command.build().setStart(()->{
            began=System.nanoTime();locked=0;passed=false;checks++;
        }).setExecute(()->{
            long now=System.nanoTime();
            if(!tracker.autoAligned()) locked=0;
            else if(locked==0) locked=now;
            else if(now-locked>=250000000L) passed=true;
        }).setDone(()->passed || System.nanoTime()-began>=2500000000L)
          .setEnd(reason->result+=" #"+checks+(passed?" aligned":" missed"));
    }

    private Command route(){
        if(!AUTO_DRIVE)return sequential(check(),instant(()->finished=true));
        return sequential(check(), follow(follower,path1()),
            instant(()->finished=true));
    }

    @Override public void runOpMode(){
        Scheduler.reset();
        follower=Constants.create(hardwareMap);
        follower.setPose(start);
        tracker=TrackingCommands.practice(hardwareMap);
        try{
            telemetry.addData("Path drive enabled",AUTO_DRIVE);
            telemetry.addData("Turret enabled",AUTO_TURRET && ENABLE_TURRET);
            telemetry.addData("Alliance",AUTO_ALLIANCE);
            telemetry.update();
            waitForStart();
            if(isStopRequested())return;
            resetRuntime();
            schedule(route());
            while(opModeIsActive() && getRuntime()<29){
                if(!finished){
                    follower.update();
                    tracker.practiceLoop(follower,telemetry);
                    Scheduler.execute();
                    if(finished){follower.stop();follower.update();}
                }
                telemetry.addData("Checks",result);
                telemetry.addData("Route",finished?"Done":AUTO_DRIVE?"Practice path":"Stationary");
                telemetry.update();
                idle();
            }
        }finally{
            Scheduler.reset();
            follower.stop();follower.update();
            tracker.close();
        }
    }

    public Path path1() {
        return Paths.curve(start, point1Control1, point1).linear(start, point1);
    }
}
