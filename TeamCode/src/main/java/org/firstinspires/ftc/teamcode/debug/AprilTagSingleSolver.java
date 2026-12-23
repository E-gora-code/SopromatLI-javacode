package org.firstinspires.ftc.teamcode.debug;

import android.annotation.SuppressLint;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.generic_classes.OpRobotSystemsFramework;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagSingleDetection;

import java.util.List;

@Autonomous( name = "AprilTag Single Debug" )
public class AprilTagSingleSolver extends OpRobotSystemsFramework {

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
		if ( aprilTag == null ) {
			telemetry.addLine("Camera / AprilTag NOT FOUND");
			return;
		}

		List<AprilTagDetection> currentDetections = aprilTag.getDetections();
		telemetry.addData("Single Tags Detected", currentDetections.size());

		for ( AprilTagDetection detection : currentDetections ) {
			if ( detection instanceof AprilTagSingleDetection ) {
				AprilTagSingleDetection singleDet = (AprilTagSingleDetection) detection;
				String tagName = (singleDet.metadata != null) ? singleDet.metadata.name : "Custom Target";
				telemetry.addLine(String.format("[TAG %d] %s", singleDet.id, tagName));

				if ( detection.ftcPose != null ) {
					telemetry.addLine(String.format(
							"XYZ (cm): %6.1f %6.1f %6.1f",
							detection.ftcPose.x,
							detection.ftcPose.y,
							detection.ftcPose.z
					                               ));
					telemetry.addLine(String.format(
							"PRY (deg): %6.1f %6.1f %6.1f",
							detection.ftcPose.pitch,
							detection.ftcPose.roll,
							detection.ftcPose.yaw
					                               ));
				}
			}
		}
	}
}
