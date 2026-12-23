package org.firstinspires.ftc.teamcode.debug;

import android.annotation.SuppressLint;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.teamcode.generic_classes.OpRobotSystemsFramework;

@TeleOp( name = "Odometry Kit Debug" )
public class OdometryKitTest extends OpRobotSystemsFramework {

	@Override
	public void runOpMode( ) {
		selfInit();
		initAllSystems();

		telemetry.addLine("READY");
		telemetry.update();

		waitForStart();

		while ( opModeIsActive() ) {
			updateTelemetry();
			tickAll();
			sleep(20);
		}

		if ( visionPortal != null ) {
			visionPortal.close();
		}
	}

	@SuppressLint( "DefaultLocale" )
	private void updateTelemetry( ) {
		if ( pinpoint == null ) {
			telemetry.addLine("Pinpoint NOT FOUND");
			return;
		}

		Pose2D pose2D = pinpoint.getPosition();
		telemetry.addData("X (cm)", String.format("%.2f", pose2D.getX(DistanceUnit.CM)));
		telemetry.addData("Y (cm)", String.format("%.2f", pose2D.getY(DistanceUnit.CM)));
		telemetry.addData("Heading (deg)", String.format("%.2f", pose2D.getHeading(AngleUnit.DEGREES)));
	}
}
