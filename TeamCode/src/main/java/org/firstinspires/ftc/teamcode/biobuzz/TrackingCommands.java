package org.firstinspires.ftc.teamcode.biobuzz;

import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.*;
import org.firstinspires.ftc.robotcore.external.Telemetry;
import static org.firstinspires.ftc.teamcode.biobuzz.RobotConfig.*;
import static java.lang.Math.*;

public final class TrackingCommands {
    private final TargetTracker track=new TargetTracker();
    private final TurretVision vision;
    private final Turret turret=new Turret();
    private final Flywheel wheels=new Flywheel();
    private String alliance="RED";
    private boolean pollen=true, closed;
    private long last, stable;
    private boolean feedPermit;
    public boolean feedPermit(){return feedPermit;}
    private boolean autoAligned;
    public boolean autoAligned(){return autoAligned;}
    public static TrackingCommands practice(HardwareMap hw){
        return new TrackingCommands(hw,null,true);
    }
    public TrackingCommands(HardwareMap hw,Object shooter){this(hw,shooter,false);}
    private TrackingCommands(HardwareMap hw,Object shooter,boolean practice){
        if(practice){
            alliance=AUTO_ALLIANCE;
            if(AUTO_TURRET)turret.init(hw);
            vision=new TurretVision(hw);
            return;
        }
        turret.init(hw);
        wheels.init(shooter);
        vision=new TurretVision(hw);
    }
    public Command command(Follower follower,Gamepad g,Telemetry t){
        return Command.build().requiring(this)
            .setExecute(()->update(follower,g,t)).setDone(()->closed)
            .setEnd(reason->stop());
    }
    private void stop(){
        feedPermit=false;wheels.stop();stable=0;track.clear();track.history.clear();
    }
    public void close(){
        if(!closed){closed=true;try{stop();}finally{vision.portal.close();}}
    }
    // Call after follower.update() and before Scheduler.execute().
    public void practiceLoop(Follower f,Telemetry t){ update(f,null,t); }
    private void update(Follower f,Gamepad g,Telemetry t){
        boolean auto=g==null;
        autoAligned=false;
        feedPermit=false;
        if(closed)return;
        long now=System.nanoTime();
        double dt=last==0?0:(now-last)*1e-9;
        last=now;
        TargetTracker.Pose p=new TargetTracker.Pose(f.pose().x(),f.pose().y(),f.pose().heading(),now);
        if((!auto && g.b) || !Double.isFinite(p.x+p.y+p.h)){
            stop();t.addLine("Tracking stopped");return;
        }
        if(dt>.2)stop();
        if(!auto){
        String select=g.dpad_left?"RED":g.dpad_right?"BLUE":alliance;
        if(!select.equals(alliance)){stop();alliance=select;}
        if((g.dpad_up && !pollen)||(g.dpad_down && pollen))stable=0;
        if(g.dpad_up)pollen=true;
        if(g.dpad_down)pollen=false;
        if(g.y && !g.a && !g.left_bumper && !turret.centered && ENABLE_TURRET){
            stop();turret.center();
        }
        }else if(AUTO_TURRET && !turret.centered)turret.center();
        track.record(TargetTracker.rotating(p,turret.command));
        vision.sample(track,alliance);
        t.addData("Selection",alliance+(pollen?" POLLEN":" NECTAR"));
        t.addData("Vision",vision.status+" / "+vision.portal.getFps()+" fps");
        t.addData("Pedro inches, deg","%.1f %.1f %.1f",p.x,p.y,toDegrees(p.h));
        t.addData("Outputs","turret %b / wheels %b",turret.servo!=null,!auto && ENABLE_WHEELS);
        boolean live=vision.seen && track.valid(now,180000000L);
        boolean coast=track.valid(now,450000000L);
        double desired=Double.NaN,rpm=Double.NaN;
        if(coast){
            TargetTracker.Pose pivot=p.offset(PIVOT_F,PIVOT_L);
            double dx=track.goal.x-pivot.x,dy=track.goal.y-pivot.y;
            double distance=hypot(dx,dy);
            double angle=toDegrees(atan2(dy,dx)-p.h);
            angle=IEEEremainder(angle,360);
            if(distance>1)desired=TargetTracker.nearest(angle,turret.command,MIN_DEG,MAX_DEG);
            rpm=TargetTracker.rpm(pollen?POLLEN:NECTAR,distance,MAX_RPM);
            t.addData("Cell",track.cell+(live?" visible":" predicted"));
            t.addData("Range / bearing","%.1f in / %.1f deg",distance,angle);
            t.addData("Requested RPM",Double.isFinite(rpm)?Double.toString(round(rpm)):"outside calibration");
        }else t.addLine("Waiting for 3 consistent observations");
        boolean rewind=abs(desired-turret.command)>180;
        t.addData("Visual error deg",live?Double.toString(track.visualError):"unconfirmed");
        t.addData("Measured alignment",live && track.centeredFrames>=3);
        t.addData("Servo command deg",turret.command);
        t.addData("Desired deg",desired);
        boolean manual=!auto && g.left_bumper;
        if(manual){
            turret.move(max(MIN_DEG,min(MAX_DEG,turret.command-g.right_stick_x*DEG_PER_SEC*dt)),dt);
        }else if((auto || g.a) && !rewind && Double.isFinite(desired)){
            turret.move(desired,dt);
        }
        boolean aligned=turret.centered && track.centeredFrames>=3 &&
            abs(track.visualError)<=LOCK_DEG && abs(desired-turret.command)<=LOCK_DEG;
        autoAligned=auto && live && track.centeredFrames>=3 && (!turret.centered || aligned);
        boolean spin=!auto && live && !manual && g.a && g.right_trigger>.5 && aligned;
        boolean atSpeed=wheels.spin(spin?rpm:0);
        if(!atSpeed)stable=0;
        else if(stable==0)stable=now;
        t.addData("Turret",!turret.centered?"Unarmed":rewind?"Hold LB and jog or turn chassis":
            !Double.isFinite(desired)?"No reachable lock":"Command "+round(turret.command)+" deg");
        feedPermit=stable!=0 && now-stable>250000000L;
        t.addData("RPM stable",feedPermit);
        t.addData("Measured wheel RPM",wheels.measured);
        t.addLine("Servo angle is commanded only. Verify alignment visually.");
    }
}



