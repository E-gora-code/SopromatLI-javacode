package org.firstinspires.ftc.teamcode.debug;

import android.annotation.SuppressLint;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

import org.firstinspires.ftc.teamcode.generic_classes.OpRobotSystemsFramework;

@TeleOp(name = "Shooter PIDF & RPM Debug")
public class ShooterDebug extends OpRobotSystemsFramework {

	private static final double MOTOR_TICKS_PER_REV = 103.8;
	private static final double GEAR_RATIO = 3.0;

	private final String[] paramNames = {"Wheel RPM", "kP", "kI", "kD", "kF"};
	private final double[] paramSteps = {50.0, 0.5, 0.05, 0.5, 0.2};

	private DcMotorEx rawShootL;
	private DcMotorEx rawShootR;

	private double kP = 10.0;
	private double kI = 0.0;
	private double kD = 0.0;
	private double kF = 11.7;

	private double targetWheelRPM = 3000.0;
	private boolean isShooterOn = false;
	private int selectedParam = 0;

	private boolean lastA;
	private boolean lastDpadUp, lastDpadDown, lastDpadLeft, lastDpadRight;
	private boolean lastLB, lastRB;

	@Override
	public void runOpMode() {
		selfInit();
		initShooterMotors();

		telemetry.addLine("READY");
		telemetry.update();

		waitForStart();

		while (opModeIsActive()) {
			handleControls();
			updateSystems();
			updateTelemetry();
			telemetry.update();
			sleep(20);
		}

		rawShootL.setVelocity(0);
		rawShootR.setVelocity(0);
	}

	private void initShooterMotors() {
		rawShootL = hardwareMap.get(DcMotorEx.class, "shoot_L");
		rawShootR = hardwareMap.get(DcMotorEx.class, "shoot_R");

		rawShootL.setDirection(DcMotorSimple.Direction.FORWARD);
		rawShootR.setDirection(DcMotorSimple.Direction.REVERSE);

		rawShootL.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
		rawShootR.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

		rawShootL.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
		rawShootR.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

		updatePIDF();
	}

	private void updatePIDF() {
		PIDFCoefficients pidf = new PIDFCoefficients(kP, kI, kD, kF);
		rawShootL.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidf);
		rawShootR.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidf);
	}

	private void handleControls() {
		if (gamepad1.a && !lastA) {
			isShooterOn = !isShooterOn;
		}

		if (gamepad1.dpad_right && !lastDpadRight) {
			selectedParam = (selectedParam + 1) % paramNames.length;
		}
		if (gamepad1.dpad_left && !lastDpadLeft) {
			selectedParam = (selectedParam - 1 + paramNames.length) % paramNames.length;
		}

		double delta = 0.0;
		if (gamepad1.dpad_up && !lastDpadUp) {
			delta = paramSteps[selectedParam];
		} else if (gamepad1.dpad_down && !lastDpadDown) {
			delta = -paramSteps[selectedParam];
		}

		if (gamepad1.right_bumper && !lastRB) {
			targetWheelRPM += 10.0;
		}
		if (gamepad1.left_bumper && !lastLB) {
			targetWheelRPM = Math.max(0.0, targetWheelRPM - 10.0);
		}

		if (delta != 0.0) {
			switch (selectedParam) {
				case 0:
					targetWheelRPM = Math.max(0.0, targetWheelRPM + delta);
					break;
				case 1:
					kP = Math.max(0.0, Math.round((kP + delta) * 100.0) / 100.0);
					updatePIDF();
					break;
				case 2:
					kI = Math.max(0.0, Math.round((kI + delta) * 100.0) / 100.0);
					updatePIDF();
					break;
				case 3:
					kD = Math.max(0.0, Math.round((kD + delta) * 100.0) / 100.0);
					updatePIDF();
					break;
				case 4:
					kF = Math.max(0.0, Math.round((kF + delta) * 100.0) / 100.0);
					updatePIDF();
					break;
			}
		}

		lastA = gamepad1.a;
		lastDpadUp = gamepad1.dpad_up;
		lastDpadDown = gamepad1.dpad_down;
		lastDpadLeft = gamepad1.dpad_left;
		lastDpadRight = gamepad1.dpad_right;
		lastLB = gamepad1.left_bumper;
		lastRB = gamepad1.right_bumper;
	}

	private void updateSystems() {
		double activeRPM = isShooterOn ? targetWheelRPM : 0.0;
		double targetMotorRPM = activeRPM / GEAR_RATIO;
		double targetTPS = (targetMotorRPM * MOTOR_TICKS_PER_REV) / 60.0;
		rawShootL.setVelocity(targetTPS);
		rawShootR.setVelocity(targetTPS);
	}

	@SuppressLint("DefaultLocale")
	private void updateTelemetry() {
		double activeRPM = isShooterOn ? targetWheelRPM : 0.0;
		double currentWheelRpmL = ((rawShootL.getVelocity() * 60.0) / MOTOR_TICKS_PER_REV) * GEAR_RATIO;
		double currentWheelRpmR = ((rawShootR.getVelocity() * 60.0) / MOTOR_TICKS_PER_REV) * GEAR_RATIO;
		double avgRpm = (currentWheelRpmL + currentWheelRpmR) / 2.0;
		double errorRpm = activeRPM - avgRpm;

		telemetry.addData("Shooter (Btn A)", isShooterOn ? "ON" : "OFF");
		telemetry.addData("Target Wheel RPM", String.format("%.0f", targetWheelRPM));
		telemetry.addData("Current RPM (L / R)", String.format("%.0f / %.0f (Err: %+.0f)", currentWheelRpmL, currentWheelRpmR, errorRpm));
		telemetry.addData("Ready", (isShooterOn && Math.abs(errorRpm) < 50) ? "YES" : "SPINNING UP");
		telemetry.addLine("---");
		telemetry.addData("Adjust (D-Pad)", ">> " + paramNames[selectedParam] + " <<");
		telemetry.addData("PIDF", String.format("P=%.2f | I=%.2f | D=%.2f | F=%.2f", kP, kI, kD, kF));
	}
}
