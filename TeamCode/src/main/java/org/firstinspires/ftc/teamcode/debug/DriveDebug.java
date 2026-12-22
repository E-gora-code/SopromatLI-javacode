package org.firstinspires.ftc.teamcode.debug;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.generic_classes.OpRobotSystemsFramework;

@TeleOp(name = "Drive Debug")
public class DriveDebug extends OpRobotSystemsFramework {
    final double DEADZONE = 0.08;
    double drive_LB_enabled = 0;
    double drive_LF_enabled = 0;
    double drive_RB_enabled = 0;
    double drive_RF_enabled = 0;
    double k_speed = 0.5;
    boolean lastX;
    boolean lastY;
    boolean lastA;
    boolean lastB;
    boolean lastDpadUp;
    boolean lastDpadDown;

    @Override
    public void runOpMode() {
        selfInit();
        initAllSystems();

        waitForStart();
        while (opModeIsActive()) {
            handleControls();
            updateDrive();

            telemetryInfo();
            tickAll();
            sleep(20);
        }
    }

    private void handleControls() {
        if (gamepad1.x && !lastX) {
            drive_LB_enabled = Math.abs(drive_LB_enabled - 1);
        }
        if (gamepad1.y && !lastY) {
            drive_LF_enabled = Math.abs(drive_LF_enabled - 1);
        }
        if (gamepad1.a && !lastA) {
            drive_RB_enabled = Math.abs(drive_RB_enabled - 1);
        }
        if (gamepad1.b && !lastB) {
            drive_RF_enabled = Math.abs(drive_RF_enabled - 1);
        }
        lastX = gamepad1.x;
        lastY = gamepad1.y;
        lastA = gamepad1.a;
        lastB = gamepad1.b;

        if (gamepad1.dpad_up && !lastDpadUp) {
            k_speed = Math.min(1.0, Math.round((k_speed + 0.05) * 100.0) / 100.0);
        }
        if (gamepad1.dpad_down && !lastDpadDown) {
            k_speed = Math.max(0.0, Math.round((k_speed - 0.05) * 100.0) / 100.0);
        }
        lastDpadUp = gamepad1.dpad_up;
        lastDpadDown = gamepad1.dpad_down;
    }

    private void updateDrive() {
        double y = applyDeadzone(-gamepad1.left_stick_y, DEADZONE);
        double x = applyDeadzone(gamepad1.left_stick_x, DEADZONE);
        double t = applyDeadzone(gamepad1.right_trigger - gamepad1.left_trigger, DEADZONE);

        double d = Math.max(Math.abs(y) + Math.abs(x) + Math.abs(t), 1.0);

        drive_LB.setPower(((y - x + t) / d) * k_speed * drive_LB_enabled);
        drive_LF.setPower(((y + x + t) / d) * k_speed * drive_LF_enabled);
        drive_RB.setPower(((y + x - t) / d) * k_speed * drive_RB_enabled);
        drive_RF.setPower(((y - x - t) / d) * k_speed * drive_RF_enabled);
    }

    private double applyDeadzone(double value, double deadzone) {
        if (Math.abs(value) < deadzone) {
            return 0.0;
        }
        return (value - Math.signum(value) * deadzone) / (1.0 - deadzone);
    }

    private void telemetryInfo() {
        telemetry.addData("Drive Speed (D-pad)", String.format("%.2f", k_speed));
        telemetry.addLine("---");
        telemetry.addData("LB", drive_LB_enabled);
        telemetry.addData("LF", drive_LF_enabled);
        telemetry.addData("RB", drive_RB_enabled);
        telemetry.addData("RF", drive_RF_enabled);
    }
}
