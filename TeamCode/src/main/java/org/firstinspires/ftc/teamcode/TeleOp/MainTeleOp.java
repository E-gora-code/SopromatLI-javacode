package org.firstinspires.ftc.teamcode.TeleOp;

import android.annotation.SuppressLint;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.teamcode.generic_classes.OpRobotSystemsFramework;

@TeleOp(name = "MainTeleOp")
public class MainTeleOp extends OpRobotSystemsFramework {

    final double DEADZONE = 0.08;
    double k_speed = 0.5;
    double shooterPower = 0.8;
    boolean isShooterOn = false;

    boolean lastDpadUp = false;
    boolean lastDpadDown = false;
    boolean lastRightBumper = false;
    boolean lastLeftBumper = false;
    boolean lastButtonA = false;

    @Override
    public void runOpMode() {
        selfInit();
        initAllSystems();

        waitForStart();
        while (opModeIsActive()) {
            handleControls();
            updateDrive();
            updateShooter();

            telemetryInfo();
            tickAll();
            sleep(20);
        }

        if (visionPortal != null) {
            visionPortal.close();
        }
    }

    private void handleControls() {
        if (gamepad1.dpad_up && !lastDpadUp) {
            k_speed = Math.min(1.0, Math.round((k_speed + 0.05) * 100.0) / 100.0);
        }
        if (gamepad1.dpad_down && !lastDpadDown) {
            k_speed = Math.max(0.0, Math.round((k_speed - 0.05) * 100.0) / 100.0);
        }
        lastDpadUp = gamepad1.dpad_up;
        lastDpadDown = gamepad1.dpad_down;

        if (gamepad1.right_bumper && !lastRightBumper) {
            shooterPower = Math.min(1.0, Math.round((shooterPower + 0.05) * 100.0) / 100.0);
        }
        if (gamepad1.left_bumper && !lastLeftBumper) {
            shooterPower = Math.max(0.0, Math.round((shooterPower - 0.05) * 100.0) / 100.0);
        }
        lastRightBumper = gamepad1.right_bumper;
        lastLeftBumper = gamepad1.left_bumper;

        if (gamepad1.a && !lastButtonA) {
            isShooterOn = !isShooterOn;
        }
        lastButtonA = gamepad1.a;
    }

    private void updateDrive() {
        double y = applyDeadzone(-gamepad1.left_stick_y, DEADZONE);
        double x = applyDeadzone(gamepad1.left_stick_x, DEADZONE);
        double t = applyDeadzone(gamepad1.right_trigger - gamepad1.left_trigger, DEADZONE);

        double d = Math.max(Math.abs(y) + Math.abs(x) + Math.abs(t), 1.0);

        drive_LB.setPower(((y - x + t) / d) * k_speed);
        drive_LF.setPower(((y + x + t) / d) * k_speed);
        drive_RB.setPower(((y + x - t) / d) * k_speed);
        drive_RF.setPower(((y - x - t) / d) * k_speed);
    }

    private void updateShooter() {
        double currentShootPower = 0.0;

        if (gamepad1.y) {
            currentShootPower = -0.5;
            isShooterOn = false;
        } else if (isShooterOn) {
            currentShootPower = shooterPower;
        }

        shoot_L.setPower(currentShootPower);
        shoot_R.setPower(currentShootPower);
    }

    private double applyDeadzone(double value, double deadzone) {
        if (Math.abs(value) < deadzone) {
            return 0.0;
        }
        return (value - Math.signum(value) * deadzone) / (1.0 - deadzone);
    }

    @SuppressLint("DefaultLocale")
    private void telemetryInfo() {
        telemetry.addData("Drive Speed (D-pad)", String.format("%.2f", k_speed));
        telemetry.addData("Shooter (Btn A)", isShooterOn ? "ON" : "OFF");
        telemetry.addData("Shooter Power (LB/RB)", String.format("%.2f", shooterPower));
        telemetry.addLine("---");

        Pose2D pose2D = pinpoint.getPosition();
        telemetry.addData("Odo X (cm)", String.format("%.1f", pose2D.getX(DistanceUnit.CM)));
        telemetry.addData("Odo Y (cm)", String.format("%.1f", pose2D.getY(DistanceUnit.CM)));
        telemetry.addData("Odo H (deg)", String.format("%.1f", pose2D.getHeading(AngleUnit.DEGREES)));
    }
}
