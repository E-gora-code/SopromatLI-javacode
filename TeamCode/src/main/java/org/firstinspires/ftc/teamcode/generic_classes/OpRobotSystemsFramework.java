package org.firstinspires.ftc.teamcode.generic_classes;

import android.util.Size;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagLibrary;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;

public class OpRobotSystemsFramework extends OpModeFramework {
	public GoBildaPinpointDriver pinpoint = null;
	public AprilTagProcessor aprilTag = null;
	public VisionPortal visionPortal = null;

	@Override
	public void initAllSystems( ) {
		initPinpoint();
		initAprilTag();
		super.initAllSystems();
	}

	@Override
	public void tickAll( ) {
		if ( pinpoint != null ) {
			try {
				pinpoint.update();
			} catch ( Exception ignored ) {
			}
		}
		super.tickAll();
	}

	@Override
	public void runOpMode( ) throws InterruptedException {
	}

	private void initPinpoint( ) {
		try {
			pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");
			pinpoint.setOffsets(35, 140, DistanceUnit.MM);
			pinpoint.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
			pinpoint.setEncoderDirections(
					GoBildaPinpointDriver.EncoderDirection.REVERSED,
					GoBildaPinpointDriver.EncoderDirection.FORWARD
			                             );
			pinpoint.resetPosAndIMU();
			pinpoint.setPosition(new Pose2D(DistanceUnit.MM, 0, 0, AngleUnit.DEGREES, 0));
		} catch ( Exception e ) {
			pinpoint = null;
		}
	}

	private void initAprilTag( ) {
		try {
			WebcamName webcam = hardwareMap.get(WebcamName.class, "Webcam 1");

			AprilTagLibrary.Builder libraryBuilder = new AprilTagLibrary.Builder();
			for ( int id = 30; id <= 45; id++ ) {
				libraryBuilder.addTag(id, "Cluster tag " + id, 3.25, DistanceUnit.INCH);
			}

			aprilTag = new AprilTagProcessor.Builder()
					.setTagLibrary(libraryBuilder.build())
					.setLensIntrinsics(1034.72, 1034.72, 304.492, 256.331)
					.setOutputUnits(DistanceUnit.CM, AngleUnit.DEGREES)
					.build();

			visionPortal = new VisionPortal.Builder()
					.setCamera(webcam)
					.setCameraResolution(new Size(640, 480))
					.addProcessor(aprilTag)
					.build();
		} catch ( Exception e ) {
			aprilTag = null;
			visionPortal = null;
		}
	}
}
