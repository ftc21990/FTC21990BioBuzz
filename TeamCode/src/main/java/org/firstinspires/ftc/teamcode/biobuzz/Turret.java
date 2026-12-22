
package org.firstinspires.ftc.teamcode.biobuzz;

import com.qualcomm.robotcore.hardware.ServoImplEx;
import com.qualcomm.robotcore.hardware.PwmControl;
import com.qualcomm.robotcore.hardware.HardwareMap;

import static org.firstinspires.ftc.teamcode.biobuzz.RobotConfig.*;
import static java.lang.Math.*;

final class Turret {

    ServoImplEx servo;

    double command = 0;
    boolean centered = false;

    void init(HardwareMap hw) {

        if (!ENABLE_TURRET) return;

        if (!(MIN_DEG < 0 &&
                MAX_DEG > 0 &&
                DEG_PER_SEC > 0 &&
                Double.isFinite(DEG_PER_SEC) &&
                POSITION_PER_DEG > 0 &&
                allowed(MIN_DEG) &&
                allowed(MAX_DEG))) {

            throw new IllegalArgumentException(
                    "Invalid turret calibration"
            );
        }

        servo = hw.get(ServoImplEx.class, SERVO);

        servo.setPwmRange(
                new PwmControl.PwmRange(500, 2500)
        );
    }

    boolean allowed(double deg) {

        double position =
                CENTER + deg * POSITION_PER_DEG;

        return position >= 0 &&
                position <= 1 &&
                deg >= MIN_DEG &&
                deg <= MAX_DEG;
    }

    void center() {

        if (servo == null) return;

        servo.setPosition(CENTER);

        command = 0;
        centered = true;
    }

    void move(double target, double dt) {

        if (servo == null || !centered) return;

        if (!allowed(target)) return;

        double step =
                DEG_PER_SEC * min(0.05, max(0, dt));

        command += max(
                -step,
                min(step, target - command)
        );

        servo.setPosition(
                CENTER + command * POSITION_PER_DEG
        );
    }
}
