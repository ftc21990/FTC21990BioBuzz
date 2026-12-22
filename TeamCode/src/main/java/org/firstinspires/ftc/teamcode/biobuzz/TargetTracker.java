package org.firstinspires.ftc.teamcode.biobuzz;

import static java.lang.Math.*;
import java.util.ArrayDeque;
import static org.firstinspires.ftc.teamcode.biobuzz.RobotConfig.*;

public final class TargetTracker {
    static final double INVALID=Double.NaN;
    public static class Pose {
        public final double x;
        public final double y;
        public final double h;
        final long t;
        public Pose(double x, double y, double h, long t){this.x=x;this.y=y;this.h=h;this.t=t;}
        Pose offset(double f,double l){
            return new Pose(x+f*cos(h)-l*sin(h),y+f*sin(h)+l*cos(h),h,t);
        }
    }
    final ArrayDeque<Pose> history=new ArrayDeque<>();
    // Store the rotating frame at the pivot, not the chassis origin.
    public static Pose rotating(Pose body, double angleDeg){
        Pose pivot=body.offset(PIVOT_F,PIVOT_L);
        return new Pose(pivot.x,pivot.y,body.h+toRadians(angleDeg),body.t);
    }
    public double visualError=INVALID;
    int centeredFrames;
    public Pose goal;
    String cell="";
    int count;
    public void clear(){goal=null;cell="";count=0;centeredFrames=0;visualError=INVALID;}
    public void record(Pose p){
        history.addLast(p);
        while(p.t-history.peekFirst().t>500000000L)history.removeFirst();
    }
    public Pose at(long t){
        Pose a=null;
        for(Pose b:history){
            if(b.t==t)return b;
            if(b.t>t){
                if(a==null || b.t-a.t>100000000L)return null;
                double u=(double)(t-a.t)/(b.t-a.t);
                double dh=atan2(sin(b.h-a.h),cos(b.h-a.h));
                return new Pose(a.x+u*(b.x-a.x),a.y+u*(b.y-a.y),a.h+u*dh,t);
            }
            a=b;
        }
        return null;
    }
    // Convert camera XYZ into horizontal field coordinates at frame capture.
    public void observe(Pose p, String name, double right, double forward, double up){
        double tilt=toRadians(PITCH);
        double f=forward*cos(tilt)-up*sin(tilt);
        Pose cam=p.offset(CAM_F,CAM_L);
        Pose q=new Pose(cam.x,cam.y,p.h+toRadians(YAW),p.t).offset(f,-right);
        if(!(f>0 && Double.isFinite(q.x) && Double.isFinite(q.y))){clear();return;}
        if(goal!=null && p.t<=goal.t)return;
        if(goal==null || !name.equals(cell) || p.t-goal.t>250000000L ||
                hypot(goal.x-q.x,goal.y-q.y)>5){
            centeredFrames=0;count=1;goal=q;cell=name;
        } else {
            count++;
            goal=new Pose(.6*goal.x+.4*q.x,.6*goal.y+.4*q.y,0,p.t);
        }
        // Measured horizontal error from turret axis. Independent of estimated field heading.
        visualError=toDegrees(IEEEremainder(atan2(q.y-p.y,q.x-p.x)-p.h,2*PI));
        centeredFrames=abs(visualError)<=LOCK_DEG ? centeredFrames+1 : 0;
    }
    public boolean valid(long now, long age){
        return count>=3 && goal!=null && now>=goal.t && now-goal.t<=age;
    }
    public static double nearest(double angle, double last, double low, double high){
        double kMin=ceil((low-angle)/360), kMax=floor((high-angle)/360);
        if(kMin>kMax)return INVALID;
        return angle+360*max(kMin,min(kMax,rint((last-angle)/360)));
    }
    public static double rpm(double[][] table, double d, double cap){
        if(table.length<2 || !Double.isFinite(d) || !Double.isFinite(cap))return INVALID;
        double prev=-1;
        for(double[] row:table){
            if(row==null || row.length!=2 || !Double.isFinite(row[0]) ||
                    !(row[0]>=0 && row[0]>prev && row[1]>0 && row[1]<=cap))return INVALID;
            prev=row[0];
        }
        if(d<table[0][0])return INVALID;
        for(int i=1;i<table.length;i++){
            double[] a=table[i-1],b=table[i];
            if(d<=b[0])return a[1]+(d-a[0])*(b[1]-a[1])/(b[0]-a[0]);
        }
        return INVALID;
    }
}


