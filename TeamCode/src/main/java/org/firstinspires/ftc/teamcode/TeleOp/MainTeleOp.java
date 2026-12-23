package org.firstinspires.ftc.teamcode.TeleOp;

import android.annotation.SuppressLint;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.teamcode.generic_classes.OpRobotSystemsFramework;

@TeleOp( name = "MainTeleOp" )
public class MainTeleOp extends OpRobotSystemsFramework {

	private static final double DEADZONE = 0.08;

	private double speedMultiplier = 0.5;
	private double shooterPower = 0.8;
	private boolean isShooterOn = false;

	private boolean lastA;
	private boolean lastDpadUp, lastDpadDown;
	private boolean lastLB, lastRB;

	@Override
	public void runOpMode( ) {
		selfInit();
		initAllSystems();

		telemetry.addLine("READY");
		telemetry.update();

		waitForStart();

		while ( opModeIsActive() ) {
			handleControls();
			updateSystems();
			updateTelemetry();
			tickAll();
			sleep(20);
		}

		if ( visionPortal != null ) {
			visionPortal.close();
		}
	}

	private void handleControls( ) {
		if ( gamepad1.dpad_up && ! lastDpadUp ) {
			speedMultiplier = Math.min(1.0, Math.round((speedMultiplier + 0.05) * 100.0) / 100.0);
		}
		if ( gamepad1.dpad_down && ! lastDpadDown ) {
			speedMultiplier = Math.max(0.0, Math.round((speedMultiplier - 0.05) * 100.0) / 100.0);
		}

		if ( gamepad1.right_bumper && ! lastRB ) {
			shooterPower = Math.min(1.0, Math.round((shooterPower + 0.05) * 100.0) / 100.0);
		}
		if ( gamepad1.left_bumper && ! lastLB ) {
			shooterPower = Math.max(0.0, Math.round((shooterPower - 0.05) * 100.0) / 100.0);
		}

		if ( gamepad1.a && ! lastA ) {
			isShooterOn = ! isShooterOn;
		}

		lastA = gamepad1.a;
		lastDpadUp = gamepad1.dpad_up;
		lastDpadDown = gamepad1.dpad_down;
		lastLB = gamepad1.left_bumper;
		lastRB = gamepad1.right_bumper;
	}

	private void updateSystems( ) {
		updateDrive();
		updateShooter();
	}

	private void updateDrive( ) {
		double y = applyDeadzone(- gamepad1.left_stick_y, DEADZONE);
		double x = applyDeadzone(gamepad1.left_stick_x, DEADZONE);
		double t = applyDeadzone(gamepad1.right_trigger - gamepad1.left_trigger, DEADZONE);

		double d = Math.max(Math.abs(y) + Math.abs(x) + Math.abs(t), 1.0);

		drive_LB.setPower(((y - x + t) / d) * speedMultiplier);
		drive_LF.setPower(((y + x + t) / d) * speedMultiplier);
		drive_RB.setPower(((y + x - t) / d) * speedMultiplier);
		drive_RF.setPower(((y - x - t) / d) * speedMultiplier);
	}

	private void updateShooter( ) {
		double currentShootPower = 0.0;

		if ( gamepad1.y ) {
			currentShootPower = - 0.5;
			isShooterOn = false;
		} else if ( isShooterOn ) {
			currentShootPower = shooterPower;
		}

		shoot_L.setPower(currentShootPower);
		shoot_R.setPower(currentShootPower);
	}

	private double applyDeadzone( double value, double deadzone ) {
		if ( Math.abs(value) < deadzone ) {
			return 0.0;
		}
		return (value - Math.signum(value) * deadzone) / (1.0 - deadzone);
	}

	@SuppressLint( "DefaultLocale" )
	private void updateTelemetry( ) {
		telemetry.addData("Drive Speed (D-Pad)", String.format("%.2f", speedMultiplier));
		telemetry.addData("Shooter (Btn A)", isShooterOn ? "ON" : "OFF");
		telemetry.addData("Shooter Power (LB/RB)", String.format("%.2f", shooterPower));
		telemetry.addLine("---");

		if ( pinpoint != null ) {
			Pose2D pose2D = pinpoint.getPosition();
			telemetry.addData("Odo X (cm)", String.format("%.1f", pose2D.getX(DistanceUnit.CM)));
			telemetry.addData("Odo Y (cm)", String.format("%.1f", pose2D.getY(DistanceUnit.CM)));
			telemetry.addData("Odo H (deg)", String.format("%.1f", pose2D.getHeading(AngleUnit.DEGREES)));
		}
	}
}
