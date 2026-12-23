package org.firstinspires.ftc.teamcode.debug;

import android.annotation.SuppressLint;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.generic_classes.OpRobotSystemsFramework;

@TeleOp( name = "Drive Debug" )
public class DriveDebug extends OpRobotSystemsFramework {

	private static final double DEADZONE = 0.08;

	private double driveLBEnabled = 0.0;
	private double driveLFEnabled = 0.0;
	private double driveRBEnabled = 0.0;
	private double driveRFEnabled = 0.0;
	private double speedMultiplier = 0.5;

	private boolean lastA, lastB, lastX, lastY;
	private boolean lastDpadUp, lastDpadDown;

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
		if ( gamepad1.x && ! lastX ) {
			driveLBEnabled = Math.abs(driveLBEnabled - 1.0);
		}
		if ( gamepad1.y && ! lastY ) {
			driveLFEnabled = Math.abs(driveLFEnabled - 1.0);
		}
		if ( gamepad1.a && ! lastA ) {
			driveRBEnabled = Math.abs(driveRBEnabled - 1.0);
		}
		if ( gamepad1.b && ! lastB ) {
			driveRFEnabled = Math.abs(driveRFEnabled - 1.0);
		}

		if ( gamepad1.dpad_up && ! lastDpadUp ) {
			speedMultiplier = Math.min(1.0, Math.round((speedMultiplier + 0.05) * 100.0) / 100.0);
		}
		if ( gamepad1.dpad_down && ! lastDpadDown ) {
			speedMultiplier = Math.max(0.0, Math.round((speedMultiplier - 0.05) * 100.0) / 100.0);
		}

		lastA = gamepad1.a;
		lastB = gamepad1.b;
		lastX = gamepad1.x;
		lastY = gamepad1.y;
		lastDpadUp = gamepad1.dpad_up;
		lastDpadDown = gamepad1.dpad_down;
	}

	private void updateSystems( ) {
		double y = applyDeadzone(- gamepad1.left_stick_y, DEADZONE);
		double x = applyDeadzone(gamepad1.left_stick_x, DEADZONE);
		double t = applyDeadzone(gamepad1.right_trigger - gamepad1.left_trigger, DEADZONE);

		double d = Math.max(Math.abs(y) + Math.abs(x) + Math.abs(t), 1.0);

		drive_LB.setPower(((y - x + t) / d) * speedMultiplier * driveLBEnabled);
		drive_LF.setPower(((y + x + t) / d) * speedMultiplier * driveLFEnabled);
		drive_RB.setPower(((y + x - t) / d) * speedMultiplier * driveRBEnabled);
		drive_RF.setPower(((y - x - t) / d) * speedMultiplier * driveRFEnabled);
	}

	private double applyDeadzone( double value, double deadzone ) {
		if ( Math.abs(value) < deadzone ) {
			return 0.0;
		}
		return (value - Math.signum(value) * deadzone) / (1.0 - deadzone);
	}

	@SuppressLint( "DefaultLocale" )
	private void updateTelemetry( ) {
		telemetry.addData("Speed Multiplier (D-Pad)", String.format("%.2f", speedMultiplier));
		telemetry.addLine("---");
		telemetry.addData("LB (Btn X)", driveLBEnabled > 0.5 ? "ON" : "OFF");
		telemetry.addData("LF (Btn Y)", driveLFEnabled > 0.5 ? "ON" : "OFF");
		telemetry.addData("RB (Btn A)", driveRBEnabled > 0.5 ? "ON" : "OFF");
		telemetry.addData("RF (Btn B)", driveRFEnabled > 0.5 ? "ON" : "OFF");
	}
}
