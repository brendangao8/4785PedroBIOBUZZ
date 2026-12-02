package org.firstinspires.ftc.teamcode.teleOp;


import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;


import org.firstinspires.ftc.teamcode.robot.Robot;

@Configurable
@TeleOp(name= "fixed teleop", group = "Teleop")

public class Fixed4785BB extends LinearOpMode {

    public static double RPS = 35;

    public boolean lastL1State = false, lastYState = false;
    public int l1Count = 0, yCount = 0;

    public boolean isIntaking = false, isShooting = false;

    public Robot robot = new Robot();

    public void runOpMode() {
        robot.init(hardwareMap);

        waitForStart();

        while (opModeIsActive()) {

            /// EXAMPLE BOOLEAN
//            boolean currentButtonState = gamepad#.button;
//            if (currentButtonState && !lastButtonState) {
//                if (buttonCount % 2 == 0) {
//                    something
//                } else if (buttonCount % 2 == 1) {
//                    something else
//                }
//                buttonCount++;
//            }
//            lastButtonState = currentButtonState;

            /// FLOWER INTAKING
            boolean currentL1State = gamepad1.left_bumper;
            if (currentL1State && !lastL1State) {
                if (l1Count % 2 == 0) {
                    robot.balling.flowerGround();
                } else if (yCount % 2 == 1) {
                    robot.balling.flowerLift();
                }
                l1Count++;
            }
            lastYState = currentL1State;

            /// SHOOTING
            boolean currentYButtonState = gamepad1.y;
            if (currentYButtonState && !lastYState) {
                if (yCount % 2 == 0) {
                    robot.balling.outtake(RPS);
                } else if (yCount % 2 == 1) {
                    robot.balling.outtake(0);
                }
                yCount++;
            }
            lastYState = currentYButtonState;

            /// INTAKING & PROCEEDING
            boolean lastAButtonState = false, openServo = false;

            boolean currentAButtonState = gamepad1.a;

            if (currentAButtonState == !lastAButtonState) {
                openServo = !openServo;
            }

            if (openServo){
                robot.balling.proceed();
                sleep(350);
                robot.balling.intake();
            }
            if (gamepad1.right_trigger > 0.05) {
                robot.balling.stop();
                robot.balling.intake();
            }
            if (gamepad1.left_trigger > 0.05) {
                robot.balling.eject();
                robot.balling.stop();
            }
            if (gamepad1.right_trigger < 0.05 && gamepad1.left_trigger < 0.05 && !openServo) {
                robot.balling.stopIntake();
                robot.balling.stop();
            }

            telemetry.addData("Target RPS: ", RPS);
            telemetry.addData("Current RPS: ", robot.balling.getRPS());
            telemetry.update();
        }
    }
}
