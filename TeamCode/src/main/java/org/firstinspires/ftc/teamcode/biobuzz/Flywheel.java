package org.firstinspires.ftc.teamcode.biobuzz;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotor;
import static org.firstinspires.ftc.teamcode.biobuzz.RobotConfig.*;

final class Flywheel {
    private DcMotorEx motor;
    double measured=Double.NaN;
    void init(Object shooter){
        if(!ENABLE_WHEELS)return;
        if(!(shooter instanceof DcMotorEx))
            throw new IllegalArgumentException("robot.shooter must support DcMotorEx");
        if(!(TICKS_PER_WHEEL_REV>0 && MAX_RPM>TOLERANCE_RPM && TOLERANCE_RPM>0
                && Double.isFinite(TICKS_PER_WHEEL_REV*MAX_RPM) && Math.abs(SHOOTER_SIGN)==1))
            throw new IllegalArgumentException("Check wheel calibration");
        motor=(DcMotorEx)shooter;
        motor.setPower(0);
        motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
    }
    boolean spin(double rpm){
        if(motor==null)return false;
        double factor=SHOOTER_SIGN*TICKS_PER_WHEEL_REV/60.0;
        measured=motor.getVelocity()/factor;
        if(!(rpm>TOLERANCE_RPM && rpm<=MAX_RPM)){stop();return false;}
        motor.setVelocity(factor*rpm);
        return Math.abs(measured-rpm)<=TOLERANCE_RPM;
    }
    void stop(){if(motor!=null)motor.setPower(0);}
}
