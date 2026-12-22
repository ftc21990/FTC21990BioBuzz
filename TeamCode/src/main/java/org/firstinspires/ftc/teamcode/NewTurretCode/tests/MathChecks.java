package org.firstinspires.ftc.teamcode.NewTurretCode.tests;

import org.firstinspires.ftc.teamcode.biobuzz.TargetTracker;

public class MathChecks {
    static void check(boolean ok){if(!ok)throw new AssertionError();}
    public static void main(String[] args){
        double[][] values={{1,10},{3,20}};
        check(TargetTracker.rpm(values,2,20)==15);
        check(Double.isNaN(TargetTracker.rpm(values,4,20)));
        check(Double.isNaN(TargetTracker.rpm(values,2,19)));
        check(TargetTracker.nearest(-170,175,-220,220)==190);
        check(Double.isNaN(TargetTracker.nearest(100,0,-15,15)));
        TargetTracker t=new TargetTracker();
        t.record(new TargetTracker.Pose(0,0,Math.toRadians(179),0));
        t.record(new TargetTracker.Pose(2,0,Math.toRadians(-179),20));
        check(Math.abs(t.at(10).h-Math.PI)<1e-6 && t.at(10).x==1);
        for(int i=1;i<=3;i++)t.observe(new TargetTracker.Pose(0,0,0,i),"RED",2,30,0);
        check(t.valid(4,10) && !t.valid(20,10));
        check(Math.abs(t.goal.y+2)<1e-6);
        t.observe(new TargetTracker.Pose(0,0,0,5),"OTHER",2,30,0);
        check(!t.valid(6,10));
        t.clear();
        TargetTracker.Pose base=new TargetTracker.Pose(10,20,Math.PI/2,100);
        TargetTracker.Pose pivot=TargetTracker.rotating(base,-90);
        t.observe(pivot,"RED",0,30,0);
        check(Math.abs(t.goal.x-40)<1e-6 && Math.abs(t.goal.y-20)<1e-6);
        check(Math.abs(t.visualError)<1e-6);
        t.clear();
        t.observe(TargetTracker.rotating(base,90),"RED",-3,30,0);
        check(Math.abs(t.goal.x+20)<1e-6 && Math.abs(t.goal.y-17)<1e-6);
        check(t.visualError>0);
        for(int i=-180;i<=180;i+=5)for(int j=-270;j<=270;j+=5){
            double selected=TargetTracker.nearest(i,j,-270,270);
            check(Math.abs(selected)<=270);
            for(int k=-1;k<=1;k++)if(Math.abs(i+360*k)<=270)
                check(Math.abs(selected-j)<=Math.abs(i+360*k-j));
        }
        System.out.println("Math checks passed");
    }
}

