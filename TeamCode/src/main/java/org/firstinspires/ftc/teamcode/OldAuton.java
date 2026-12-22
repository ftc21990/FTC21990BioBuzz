package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;

@Autonomous(name = "Auton OLD(USE IF NEW DOES NOT WORK)")
public class OldAuton extends LinearOpMode {

    private DcMotor shooter;
    private DcMotor frontright;
    private DcMotor backright;
    private DcMotor frontleft;
    private DcMotor backleft;
    private DcMotor intake;
    private DcMotor outtake;

    /**
     * Describe this function...
     */
    private void Shoot() {
        shooter.setPower(0.9);
    }

    /**
     * Describe this function...
     */
    private void TurnRight() {
        frontright.setPower(-1);
        backright.setPower(-1);
        frontleft.setPower(1);
        backleft.setPower(1);
    }

    /**
     * This sample contains the bare minimum Blocks for any regular OpMode. The 3 blue
     * Comment Blocks show where to place Initialization code (runs once, after touching the
     * DS INIT button, and before touching the DS Start arrow), Run code (runs once, after
     * touching Start), and Loop code (runs repeatedly while the OpMode is active, namely not
     * Stopped).
     */
    @Override
    public void runOpMode() {
        shooter = hardwareMap.get(DcMotor.class, "shooter");
        frontright = hardwareMap.get(DcMotor.class, "frontright");
        backright = hardwareMap.get(DcMotor.class, "backright");
        frontleft = hardwareMap.get(DcMotor.class, "frontleft");
        backleft = hardwareMap.get(DcMotor.class, "backleft");
        intake = hardwareMap.get(DcMotor.class, "intake");
        outtake = hardwareMap.get(DcMotor.class, "outtake");

        // shooter.setDirection(DcMotor.Direction.REVERSE);
        frontleft.setDirection(DcMotor.Direction.REVERSE);
        backleft.setDirection(DcMotor.Direction.REVERSE);
        // Put initialization blocks here.
        waitForStart();
        if (opModeIsActive()) {
            // Put run blocks here.
            while (opModeIsActive()) {
                // Put loop blocks here.
                telemetry.update();
                sleep(1000);
                Shoot();
                sleep(1250);
                Outtake();
                sleep(4000);
                intake.setPower(0);
                outtake.setPower(0);
                shooter.setPower(0);
                sleep(5000);
                Forward();
                sleep(250);
                //Stop();
                //sleep(500);
                //Backward();
                //sleep(300);
                requestOpModeStop();
            }
        }
    }

    /**
     * Describe this function...
     */
    private void StopShooter() {
        shooter.setPower(0);
    }

    /**
     * Describe this function...
     */
    private void TurnLeft() {
        frontright.setPower(1);
        backright.setPower(1);
        frontleft.setPower(-1);
        backleft.setPower(-1);
    }

    /**
     * Describe this function...
     */
    private void Forward() {
        frontright.setPower(1);
        backright.setPower(1);
        frontleft.setPower(1);
        backleft.setPower(1);
    }

    private void Backward() {
        frontright.setPower(-1);
        backright.setPower(-1);
        frontleft.setPower(-1);
        backleft.setPower(-1);
    }

    /**
     * Describe this function...
     */
    private void Stop() {
        frontright.setPower(0);
        backright.setPower(0);
        frontleft.setPower(0);
        backleft.setPower(0);
    }

    /**
     * Describe this function...
     */
    private void Strafe() {
        frontright.setPower(1);
        backright.setPower(1);
        frontleft.setPower(-1);
        backleft.setPower(1);
    }

    /**
     * Describe this function...
     */
    private void Outtake() {
        intake.setPower(-1);
        outtake.setPower(-1);
    }

    /**
     * hi fairbanks I love you so much
     *
     */
    private void Die() {
        frontright.setPower(0);
        backright.setPower(0);
        frontleft.setPower(0);
        backleft.setPower(0);
        shooter.setPower(0);
        intake.setPower(0);
        outtake.setPower(0);
    }
}