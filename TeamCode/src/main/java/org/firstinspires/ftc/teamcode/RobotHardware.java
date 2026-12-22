
package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;



public class RobotHardware {

    public DcMotor intake;
    public DcMotor outtake;
    public DcMotor shooter;

    public Servo turret;
    public Servo flower;

    public RobotHardware(HardwareMap hardwareMap) {

        // Make sure these names EXACTLY match your Robot Configuration
        intake = hardwareMap.get(DcMotor.class, "intake");
        outtake = hardwareMap.get(DcMotor.class, "outtake");
        shooter = hardwareMap.get(DcMotor.class, "shooter");

        turret = hardwareMap.get(Servo.class, "turret");
        flower = hardwareMap.get(Servo.class, "flower");

        // Motor directions
        intake.setDirection(DcMotorSimple.Direction.REVERSE);
        outtake.setDirection(DcMotorSimple.Direction.REVERSE);
        shooter.setDirection(DcMotorSimple.Direction.REVERSE);
        shooter.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        // Motor braking
        intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        outtake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        shooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        // Initial servo position
        flower.setPosition(0);
    }

    public void flowerPosition(boolean upordown) {

        if (upordown) {
            flower.setPosition(1);
        } else {
            flower.setPosition(0);
        }
    }
}
