package org.firstinspires.ftc.teamcode.generic_classes;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PwmControl;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.ServoImplEx;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

public class RobotHardware {
	public static List<Integer> checkErrorsIds = Collections.emptyList();
	HardwareMap hardware;
	BiConsumer<Exception, Integer> errorHandler;

	public RobotHardware( HardwareMap programmRobotHardwareMap, BiConsumer<Exception, Integer> errorHandler ) {
		this.hardware = programmRobotHardwareMap;
		this.errorHandler = errorHandler;
	}

	public static class errorResponses {
		public static void raise( Exception e, int id ) {
			throw new IllegalArgumentException(e.getMessage());
		}

		public static void ignore( Exception e, int id ) {
		}

		public static void raise_id( Exception e, int id ) {
			if ( checkErrorsIds.contains(id) ) {
				throw new IllegalArgumentException("!!ID: " + id + "\n" + e.getMessage());
			}
		}
	}

	public class Motors {
		private final Map<String, InternalMotorDC> motorsDC = new HashMap<>();
		private final Map<String, InternalServo> servos = new HashMap<>();
		public boolean is_motors_enabled = false;
		public boolean is_servos_enabled = false;
		private boolean is_components_inited = false;

		public Motors( ) {
			motorsDC.put(NameKeys.motorDCNameKeys.shoot_R, new InternalMotorDC("shoot_R", - 1));
			motorsDC.put(NameKeys.motorDCNameKeys.shoot_L, new InternalMotorDC("shoot_L"));
			motorsDC.put(NameKeys.motorDCNameKeys.drive_LB, new InternalMotorDC("drive_LB", - 1));
			motorsDC.put(NameKeys.motorDCNameKeys.drive_LF, new InternalMotorDC("drive_LF", - 1));
			motorsDC.put(NameKeys.motorDCNameKeys.drive_RB, new InternalMotorDC("drive_RB"));
			motorsDC.put(NameKeys.motorDCNameKeys.drive_RF, new InternalMotorDC("drive_RF"));

			servos.put(NameKeys.servoNameKeys.servo_1, new InternalServo("servo_1"));
		}

		public void init_all( ) {
			is_components_inited = true;
			is_motors_enabled = true;
			is_servos_enabled = true;
		}

		public void send_to_components( ) {
			if ( ! is_components_inited ) {
				return;
			}
			if ( is_motors_enabled ) {
				for ( InternalMotorDC motor_component : motorsDC.values() ) {
					if ( motor_component.AttachedComponent != null ) {
						motor_component.AttachedComponent.setPower(motor_component.power);
					}
				}
			}
			if ( is_servos_enabled ) {
				for ( InternalServo servo_component : servos.values() ) {
					if ( servo_component.AttachedComponent != null && servo_component.is_powered ) {
						servo_component.AttachedComponent.setPosition(servo_component.position);
					}
				}
			}
		}

		public void class_tick( ) {
			send_to_components();
		}

		private DcMotor getMotorDCFunction( String name ) {
			try {
				return hardware.dcMotor.get(name);
			} catch ( Exception ex ) {
				errorHandler.accept(ex, 14);
				return null;
			}
		}

		private Servo getServoFunction( String name ) {
			try {
				Servo s = hardware.servo.get(name);
				// Настройка диапазона 500-2500 мкс для полного хода 180° на DS3235-180
				if ( s instanceof ServoImplEx ) {
					((ServoImplEx) s).setPwmRange(new PwmControl.PwmRange(500, 2500));
				}
				return s;
			} catch ( Exception ex ) {
				errorHandler.accept(ex, 12);
				return null;
			}
		}

		public class NameKeys {
			public class motorDCNameKeys {
				public final static String shoot_R = "shoot_R";
				public final static String shoot_L = "shoot_L";
				public final static String drive_LB = "drive_LB";
				public final static String drive_LF = "drive_LF";
				public final static String drive_RB = "drive_RB";
				public final static String drive_RF = "drive_RF";
			}

			public class servoNameKeys {
				public final static String servo_1 = "servo_1";
			}
		}

		private class InternalMotorDC {
			public final DcMotor AttachedComponent;
			public double power = 0;
			public double power_multiplier = 1;

			public InternalMotorDC( String attachedComponentName ) {
				this.AttachedComponent = getMotorDCFunction(attachedComponentName);
			}

			public InternalMotorDC( String attachedComponentName, double power_mult ) {
				this.AttachedComponent = getMotorDCFunction(attachedComponentName);
				this.power_multiplier = power_mult;
			}
		}

		private class InternalServo {
			public final Servo AttachedComponent;
			public double position = 0;
			public boolean is_powered = false;
			public boolean is_reverse = false;

			public InternalServo( String attachedComponentName ) {
				this.AttachedComponent = getServoFunction(attachedComponentName);
			}

			public InternalServo( String attachedComponentName, boolean is_reverse ) {
				this.AttachedComponent = getServoFunction(attachedComponentName);
				this.is_reverse = is_reverse;
			}
		}

		public class DCMotor {
			private final InternalMotorDC attached_motorDC;

			public DCMotor( Motors parentClass, String Key ) {
				this.attached_motorDC = parentClass.motorsDC.get(Key);
				if ( attached_motorDC == null ) {
					throw new IllegalArgumentException(String.format("RobotHardware.DCMotor(%s): Key error, no object found!!!", Key));
				}
			}

			public double getPower( ) {
				return attached_motorDC.power;
			}

			public void setPower( double power ) {
				attached_motorDC.power = power * attached_motorDC.power_multiplier;
			}
		}

		public class BasicServo {
			private final InternalServo attached_servo;

			public BasicServo( Motors parentClass, String Key ) {
				this.attached_servo = parentClass.servos.get(Key);
				if ( attached_servo == null ) {
					throw new IllegalArgumentException(String.format("RobotHardware.Servo(%s): Key error, no object found!!!", Key));
				}
			}

			private double reversePosCheck( double pos ) {
				return attached_servo.is_reverse ? (1.0 - pos) : pos;
			}

			public void setPosition( double pos ) {
				double clamped = Math.max(0.0, Math.min(1.0, pos));
				attached_servo.position = reversePosCheck(clamped);
				attached_servo.is_powered = true;
			}

			public double getSentPosition( ) {
				return reversePosCheck(attached_servo.position);
			}
		}
	}
}
