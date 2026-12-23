package org.firstinspires.ftc.teamcode.debug;

import android.annotation.SuppressLint;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.generic_classes.OpRobotSystemsFramework;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;

import java.util.List;

@Autonomous( name = "AprilTag Cluster Debug" )
public class AprilTagClusterSolver extends OpRobotSystemsFramework {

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

		int clusterCount = 0;
		for ( AprilTagDetection detection : currentDetections ) {
			if ( detection instanceof AprilTagClusterDetection ) {
				clusterCount++;
			}
		}
		telemetry.addData("Clusters Detected", clusterCount);

		for ( AprilTagDetection detection : currentDetections ) {
			if ( detection instanceof AprilTagClusterDetection ) {
				AprilTagClusterDetection clusterDet = (AprilTagClusterDetection) detection;
				telemetry.addLine(String.format("[CLUSTER %s] %.0f%%", clusterDet.metadata.name, clusterDet.percentClusterFound));

				if ( clusterDet.ftcPose != null ) {
					telemetry.addLine(String.format(
							"XYZ (cm): %6.1f %6.1f %6.1f",
							clusterDet.ftcPose.x,
							clusterDet.ftcPose.y,
							clusterDet.ftcPose.z
					                               ));
					telemetry.addLine(String.format(
							"PRY (deg): %6.1f %6.1f %6.1f",
							clusterDet.ftcPose.pitch,
							clusterDet.ftcPose.roll,
							clusterDet.ftcPose.yaw
					                               ));
				}
			}
		}
	}
}
