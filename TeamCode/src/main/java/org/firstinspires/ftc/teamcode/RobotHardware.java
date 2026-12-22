
package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.ServoImplEx;
import com.qualcomm.robotcore.hardware.PwmControl;

public class RobotHardware {

    public DcMotor intake;
    public DcMotor outtake;
    public DcMotor shooter;

    public ServoImplEx turret;
    public Servo flower;

    public RobotHardware(HardwareMap hardwareMap) {

        // =====================================
        // HARDWARE MAPPING
        // =====================================

        intake = hardwareMap.get(DcMotor.class, "intake");
        outtake = hardwareMap.get(DcMotor.class, "outtake");
        shooter = hardwareMap.get(DcMotor.class, "shooter");

        turret = hardwareMap.get(ServoImplEx.class, "turret");
        flower = hardwareMap.get(Servo.class, "flower");


        // =====================================
        // TURRET SERVO
        // =====================================

        // Extended PWM range for goBILDA servo.
        // Verify compatibility with the actual servo.

        turret.setPwmRange(
                new PwmControl.PwmRange(500, 2500)
        );


        // =====================================
        // MOTOR DIRECTIONS
        // =====================================

        intake.setDirection(
                DcMotorSimple.Direction.REVERSE
        );

        outtake.setDirection(
                DcMotorSimple.Direction.REVERSE
        );

        shooter.setDirection(
                DcMotorSimple.Direction.REVERSE
        );


        // =====================================
        // MOTOR MODES
        // =====================================

        shooter.setMode(
                DcMotor.RunMode.RUN_USING_ENCODER
        );


        // =====================================
        // BRAKING
        // =====================================

        intake.setZeroPowerBehavior(
                DcMotor.ZeroPowerBehavior.BRAKE
        );

        outtake.setZeroPowerBehavior(
                DcMotor.ZeroPowerBehavior.BRAKE
        );

        shooter.setZeroPowerBehavior(
                DcMotor.ZeroPowerBehavior.BRAKE
        );


        // =====================================
        // INITIAL FLOWER POSITION
        // =====================================

        flower.setPosition(0);

        // Turret is deliberately NOT moved here.
        // Center it after checking mechanical alignment.
    }


    // ==========================================
    // FLOWER CONTROL
    // ==========================================

    public void flowerPosition(boolean upordown) {

        if (upordown) {
            flower.setPosition(1);
        } else {
            flower.setPosition(0);
        }
    }
}
