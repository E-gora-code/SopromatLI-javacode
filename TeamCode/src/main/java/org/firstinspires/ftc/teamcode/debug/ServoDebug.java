package org.firstinspires.ftc.teamcode.debug;

import android.annotation.SuppressLint;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.generic_classes.OpRobotSystemsFramework;

@TeleOp( name = "Servo DS3235 Debug" )
public class ServoDebug extends OpRobotSystemsFramework {

	private final double posA = 0.15;
	private final double posB = 0.85;

	private double targetPos = 0.50;
	private boolean atPosB = false;

	private boolean lastA, lastB, lastX, lastY;
	private boolean lastDpadUp, lastDpadDown, lastLB, lastRB;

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
			targetPos = 0.05;
		}
		if ( gamepad1.y && ! lastY ) {
			targetPos = 0.50;
		}
		if ( gamepad1.b && ! lastB ) {
			targetPos = 0.95;
		}

		if ( gamepad1.a && ! lastA ) {
			atPosB = ! atPosB;
			targetPos = atPosB ? posB : posA;
		}

		if ( gamepad1.dpad_up && ! lastDpadUp ) {
			targetPos = Math.min(1.0, Math.round((targetPos + 0.05) * 100.0) / 100.0);
		}
		if ( gamepad1.dpad_down && ! lastDpadDown ) {
			targetPos = Math.max(0.0, Math.round((targetPos - 0.05) * 100.0) / 100.0);
		}

		if ( gamepad1.right_bumper && ! lastRB ) {
			targetPos = Math.min(1.0, Math.round((targetPos + 0.01) * 100.0) / 100.0);
		}
		if ( gamepad1.left_bumper && ! lastLB ) {
			targetPos = Math.max(0.0, Math.round((targetPos - 0.01) * 100.0) / 100.0);
		}

		lastA = gamepad1.a;
		lastB = gamepad1.b;
		lastX = gamepad1.x;
		lastY = gamepad1.y;
		lastDpadUp = gamepad1.dpad_up;
		lastDpadDown = gamepad1.dpad_down;
		lastLB = gamepad1.left_bumper;
		lastRB = gamepad1.right_bumper;
	}

	private void updateSystems( ) {
		servo_1.setPosition(targetPos);
	}

	@SuppressLint( "DefaultLocale" )
	private void updateTelemetry( ) {
		telemetry.addData("Target Pos (0..1)", String.format("%.2f (%.0f deg)", targetPos, targetPos * 180.0));
		telemetry.addLine("---");
		telemetry.addData("Quick Pos (X / Y / B)", "0.05 / 0.50 / 0.95");
		telemetry.addData("Step (D-Pad | LB/RB)", "+-0.05 | +-0.01");
		telemetry.addData("Toggle (Btn A)", String.format("%.2f <-> %.2f", posA, posB));
	}
}
