// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot;

import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import frc.robot.subsystems.Drivetrain;

/**
 * This class is where the bulk of the robot should be declared. Since Command-based is a
 * "declarative" paradigm, very little robot logic should actually be handled in the {@link Robot}
 * periodic methods (other than the scheduler calls). Instead, the structure of the robot (including
 * subsystems, commands, and trigger mappings) should be declared here.
 */

public class RobotContainer {

  private final Drivetrain m_robotDrive = new Drivetrain();
  private final CommandXboxController m_controller = new CommandXboxController(0);

/**
 * @breif Gets the left and right joystick input values to apply it to their respective counterparts in the tankdrive.
 */

  public RobotContainer() {
    m_robotDrive.setDefaultCommand(
      m_robotDrive.tankDrive(
        () -> -m_controller.getLeftY(), 
        () -> -m_controller.getRightY()
        )
    );

    configureBindings();
  }

/**
 * @breif Configures the controls of the robot.
 */

  public void configureBindings() {
    m_controller.axisLessThan(1, -0.5);
    m_controller.y().onTrue(m_robotDrive.farisWheel());
  }

}
