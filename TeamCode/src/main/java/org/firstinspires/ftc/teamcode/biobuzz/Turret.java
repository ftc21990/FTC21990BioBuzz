package org.firstinspires.ftc.teamcode.biobuzz;

import com.qualcomm.robotcore.hardware.*;
import static org.firstinspires.ftc.teamcode.biobuzz.RobotConfig.*;
import static java.lang.Math.*;

final class Turret {
    Servo servo;
    
    double command;
    boolean centered;
    void init(HardwareMap hw){
        if(ENABLE_TURRET){
            if(!(MIN_DEG<0 && MAX_DEG>0 && DEG_PER_SEC>0 && Double.isFinite(DEG_PER_SEC)
                    && abs(POSITION_PER_DEG)>0 && allowed(MIN_DEG) && allowed(MAX_DEG)))
                throw new IllegalArgumentException("Check servo center, slope and limits");
            servo=hw.get(Servo.class,SERVO);
        }
    }
    boolean allowed(double deg){
        double p=CENTER+deg*POSITION_PER_DEG;
        return p>=0 && p<=1 && deg>=MIN_DEG && deg<=MAX_DEG;
    }
    void center(){
        if(servo!=null){servo.setPosition(CENTER);command=0;centered=true;}
    }
    void move(double target,double dt){
        if(!centered || !allowed(target))return;
        double step=DEG_PER_SEC*min(.05,max(0,dt));
        command+=max(-step,min(step,target-command));
        servo.setPosition(CENTER+command*POSITION_PER_DEG);
    }
}
