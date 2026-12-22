
package org.firstinspires.ftc.teamcode.NewTurretCode;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.groups.Groups.repeat;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.paths.interpolator.Interpolator;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.pedro.Constants;

import org.firstinspires.ftc.teamcode.biobuzz.TrackingCommands;
import static org.firstinspires.ftc.teamcode.biobuzz.RobotConfig.*;

@Autonomous(name="PracticeNewAutoPath",group="Practice")
public class PracticeNewAutoPath extends LinearOpMode {

    private Follower follower;


    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(58.7571, 8.1969, 90);
    private final Pose point1 = poseFactory.of(29.7016, 8.6274, 180);
    private final Pose point1Control1 = poseFactory.of(60.1754, 19.2187, 0);
    private final Pose point2Start = poseFactory.of(29.7016, 8.6274, 180);
    private final Pose point2 = poseFactory.of(14.5, 7.45, 180);
    private final Pose point3Start = poseFactory.of(14.5, 7.45, 180);
    private final Pose point3 = poseFactory.of(16.6074, 7.45, 180);
    private final Pose point4Start = poseFactory.of(16.6074, 7.45, 180);
    private final Pose point4 = poseFactory.of(9.5, 7.45, 180);
    private final Pose point5Start = poseFactory.of(9.5, 7.45, 180);
    private final Pose point5 = poseFactory.of(61.91, 132.26, 270);
    private final Pose point5Control1 = poseFactory.of(26.5337, 42.3732, 0);
    private final Pose point5Control2 = poseFactory.of(45.8819, 97.5224, 0);
    private final Pose point5Control3 = poseFactory.of(4.0988, 124.7369, 0);
    private final Pose point5Control4 = poseFactory.of(50.6718, 100.2291, 0);
    private final Pose point6 = poseFactory.of(47.4, 127, 90);
    private final Pose point6Control1 = poseFactory.of(62.3682, 88.75, 0);
    private final Pose point6Control2 = poseFactory.of(45.0272, 106.0358, 0);
    private final Pose point6Segment1Start = poseFactory.of(47.4, 127, -90);
    private final Pose point6Segment1End = poseFactory.of(47.4, 127, 90);
    private final Pose point6Segment2Heading = poseFactory.of(47.4, 127, 90);
    private final Pose point7 = poseFactory.of(61.91, 132.26, 270);
    private final Pose point7Control1 = poseFactory.of(44.2517, 105.6867, 0);
    private final Pose point7Control2 = poseFactory.of(62.7544, 89.4972, 0);
    private final Pose point7Segment1Heading = poseFactory.of(61.91, 132.26, 90);
    private final Pose point7Segment2Start = poseFactory.of(61.91, 132.26, 90);
    private final Pose point7Segment2End = poseFactory.of(61.91, 132.26, 270);
    private final Pose point8Start = poseFactory.of(61.91, 132.26, 270);
    private final Pose point8 = poseFactory.of(10.6316, 95.3974, 0);
    private final Pose point8Control1 = poseFactory.of(45.327, 97.9129, 0);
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
            follow(follower,path2()),follow(follower,path3()),follow(follower,path4()),
            waitMs(1000),follow(follower,path5()),check(),follow(follower,path6()),
            waitMs(3000),follow(follower,path7()),check(),follow(follower,path8()),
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

    public Path path2() {
        return Paths.line(point2Start, point2).linear(point2Start, point2).with(Constants.foresightConfig.maxPathSpeed.at(0.5));
    }

    public Path path3() {
        return Paths.line(point3Start, point3).linear(point3Start, point3);
    }

    public Path path4() {
        return Paths.line(point4Start, point4).linear(point4Start, point4);
    }

    public Path path5() {
        return Paths.curve(point5Start, point5Control1, point5Control2, point5Control3, point5Control4, point5).linear(point5Start, point5).with(Constants.foresightConfig.maxPathSpeed.at(1.0));
    }

    public Path path6() {
        return Paths.curve(point5, point6Control1, point6Control2, point6).heading(Interpolator.piecewise().until(0.5, Interpolator.linear(point6Segment1Start, point6Segment1End)).until(1, Interpolator.constant(point6Segment2Heading)));
    }

    public Path path7() {
        return Paths.curve(point6, point7Control1, point7Control2, point7).heading(Interpolator.piecewise().until(0.2, Interpolator.constant(point7Segment1Heading)).until(1, Interpolator.linear(point7Segment2Start, point7Segment2End)));
    }

    public Path path8() {
        return Paths.curve(point8Start, point8Control1, point8).linear(point8Start, point8);
    }
}
