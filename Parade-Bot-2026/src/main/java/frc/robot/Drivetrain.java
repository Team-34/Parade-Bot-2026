//Imported libraries

package frc.robot.subsystems;

import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.controls.Follower;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.signals.InvertedValue;
import com.ctre.phoenix6.signals.MotorAlignmentValue;
import com.ctre.phoenix6.signals.NeutralModeValue;

import edu.wpi.first.wpilibj.drive.DifferentialDrive;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import java.util.function.DoubleSupplier;

public class Drivetrain extends SubsystemBase {

  //Speed values that farisWheel cycles through, starting at STOP, moving to FARIS, then to FULL, and back to STOP

  enum Speed {
    STOP(0.0), FARIS(0.3), FULL(0.55);

    public final double value;

    Speed(final double value) {
      this.value = value;
    }
  }

  private Speed speed = Speed.FARIS;

  // Initialize 4 TalonFX motors with their Phoenix Tuner X CAN IDs
  private final TalonFX leftLeader = new TalonFX(0);
  private final TalonFX leftFollower = new TalonFX(2);
  private final TalonFX rightLeader = new TalonFX(1);
  private final TalonFX rightFollower = new TalonFX(3);

  private final DifferentialDrive drive;

  public Drivetrain() {
    // Configure Left Side and setting which way it is facing so that it can go the same direction as the other
    // TO DO: come back and swap the counter clock and clockwise in the talonfx configurations, and make the 2 inputs in robot.java positive
    TalonFXConfiguration leftConfig = new TalonFXConfiguration();
    leftConfig.MotorOutput.NeutralMode = NeutralModeValue.Brake;
    leftConfig.MotorOutput.Inverted = InvertedValue.CounterClockwise_Positive;
    leftLeader.getConfigurator().apply(leftConfig);
    leftFollower.getConfigurator().apply(leftConfig);

    // Configure Right Side (inverted so positive voltage drives forward)
    TalonFXConfiguration rightConfig = new TalonFXConfiguration();
    rightConfig.MotorOutput.NeutralMode = NeutralModeValue.Brake;
    rightConfig.MotorOutput.Inverted = InvertedValue.Clockwise_Positive;
    rightLeader.getConfigurator().apply(rightConfig);
    rightFollower.getConfigurator().apply(rightConfig);

    // Set back motors to follow front leaders (use Aligned if they spin the same direction)
    leftFollower.setControl(new Follower(leftLeader.getDeviceID(), MotorAlignmentValue.Aligned));
    rightFollower.setControl(new Follower(rightLeader.getDeviceID(), MotorAlignmentValue.Aligned));

    // Pass leader motor setters to WPILib DifferentialDrive
    drive = new DifferentialDrive(leftLeader::set, rightLeader::set);
    drive.setMaxOutput(this.speed.value);
  }


/**
 * @breif Method to drive the drivetrain by taking a value from a joystick and applying it to its corresponding side.
 * @param leftspeed Used to get the value of how much the left joystick is moved forward or backward and applies it to the speed of the left motors.
 * @param rightSpeed Used to get the value of how much the right joystick is moved forward or backward and applies it to the speed of the right motors.
 * @return Returns a command that drives the tankdrive based on the value of inputs.
 */
  public Command tankDrive(DoubleSupplier leftspeed, DoubleSupplier rightSpeed) {
    return run(() -> drive.tankDrive(leftspeed.getAsDouble(), rightSpeed.getAsDouble()));
  }

  /**
   * @breif Method to cycle between the 3 speeds defined in the enum.
   * @return Returns a command that sets the max speed based on the enum that is selected in the cycle.
   */

  public Command farisWheel() {
    return runOnce(() -> {
      this.speed = switch (this.speed) {
        case STOP -> Speed.FARIS;
        case FARIS -> Speed.FULL;
        case FULL -> Speed.STOP;
        default -> Speed.STOP;
      };

      drive.setMaxOutput(this.speed.value);
    });
  }

}
