package org.firstinspires.ftc.teamcode.generic_classes;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

public abstract class OpModeFramework extends LinearOpMode {
	protected RobotHardware.Motors.DCMotor shoot_R, shoot_L;
	protected RobotHardware.Motors.DCMotor drive_LB, drive_LF, drive_RB, drive_RF;
	protected RobotHardware.Motors.BasicServo servo_1;

	protected RobotHardware robotHardware;
	protected GamepadDriver controllerDriver_1;
	protected RobotHardware.Motors motors;

	public void selfInit( ) {
		robotHardware = new RobotHardware(hardwareMap, RobotHardware.errorResponses :: ignore);
		controllerDriver_1 = new GamepadDriver(gamepad1);
		motors = robotHardware.new Motors();

		drive_LB = motors.new DCMotor(motors, RobotHardware.Motors.NameKeys.motorDCNameKeys.drive_LB);
		drive_LF = motors.new DCMotor(motors, RobotHardware.Motors.NameKeys.motorDCNameKeys.drive_LF);
		drive_RB = motors.new DCMotor(motors, RobotHardware.Motors.NameKeys.motorDCNameKeys.drive_RB);
		drive_RF = motors.new DCMotor(motors, RobotHardware.Motors.NameKeys.motorDCNameKeys.drive_RF);

		shoot_R = motors.new DCMotor(motors, RobotHardware.Motors.NameKeys.motorDCNameKeys.shoot_R);
		shoot_L = motors.new DCMotor(motors, RobotHardware.Motors.NameKeys.motorDCNameKeys.shoot_L);

		servo_1 = motors.new BasicServo(motors, RobotHardware.Motors.NameKeys.servoNameKeys.servo_1);
	}

	public void initAllSystems( ) {
		motors.init_all();
	}

	public void tickAll( ) {
		motors.class_tick();
		controllerDriver_1.class_tick();
		telemetry.update();
	}

	@Override
	public abstract void runOpMode( ) throws InterruptedException;
}
