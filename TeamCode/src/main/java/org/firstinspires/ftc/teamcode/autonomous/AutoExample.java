package org.firstinspires.ftc.teamcode.autonomous;

import com.pedropathing.follower.Follower;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import static com.pedropathing.api.Paths.*;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.seattlesolvers.solverslib.command.CommandOpMode;
import com.seattlesolvers.solverslib.command.ParallelCommandGroup;
import com.seattlesolvers.solverslib.command.SequentialCommandGroup;
import com.seattlesolvers.solverslib.command.WaitCommand;
import com.seattlesolvers.solverslib.command.WaitUntilCommand;
import com.seattlesolvers.solverslib.pedroCommand.FollowPathCommand;

//import org.firstinspires.ftc.teamcode.commands.GoToPoseCommand;
import org.firstinspires.ftc.teamcode.commands.ShootCommand;
import org.firstinspires.ftc.teamcode.commands.IntakeCommand;
import org.firstinspires.ftc.teamcode.commands.StopIntakeCommand;
import org.firstinspires.ftc.teamcode.commands.RestrictCommand;
import org.firstinspires.ftc.teamcode.commands.ProceedCommand;
import org.firstinspires.ftc.teamcode.commands.StopShootCommand;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.ShooterSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.StopperSubsystem;


@Autonomous(name = "12 blue close", group = "auto")
public class AutoExample extends CommandOpMode {
    SequentialCommandGroup autonomousSequence;
    private Follower follower;
    private final PoseFactory p = PoseFactory.degrees();
    private ShooterSubsystem shooterSubsystem;
    private IntakeSubsystem intakeSubsystem;
    private StopperSubsystem stopperSubsystem;
    //    private final Pose oppositeScorePose = p.of(56, 132, -90); // Start Pose
//    private final Pose collect1Pose = p.of(5, 48, 180); // First Collect
//    private final Pose pickup2Pose = p.of(56, 132, 90); // Third Set
//
//    private final Pose collect2Pose = p.of(56, 139, 90); // Second Collect
//    private final Pose return3Pose = p.of(10, 18, -90); // Third Set
    private final Pose startPose = p.of(56, 8, 90); // Start Pose
    private final Pose oppositeScorePose = p.of(50, 132, -85); // Start Pose
    private final Pose collect1Pose = p.of(0, 8, 180); // First Collect
    private final Pose collect2Pose = p.of(8, 47, 180); // Second Collect
    private final Pose pickup3Pose = p.of(56, 132, -90); // Third Set
    private final Pose collect3Pose = p.of(56, 139, -90); // Third Collect
    private final Pose collect4Pose = p.of(8, 47, 180); // Fourth Collect
    private final Pose outOfStartPose = p.of(56, 30, 90); // Escape

    @Override
    public void initialize() {
        follower = Constants.create(hardwareMap);
        follower.setPose(startPose);

        Path scorePreload, scoreCollect1, collectScore1, scoreCollect2, collectScore2,
                scorePickup3, pickupCollect3, collectScore3, scoreCollect4, collectScore4, escape;
        intakeSubsystem = new IntakeSubsystem(hardwareMap);
        shooterSubsystem = new ShooterSubsystem(hardwareMap);
        stopperSubsystem = new StopperSubsystem(hardwareMap);

        scorePreload = line(startPose, startPose).linear(startPose, startPose);

        scoreCollect1 = line(startPose, collect1Pose).linear(startPose, collect1Pose);

        collectScore1 = line(collect1Pose, startPose).linear(collect1Pose, startPose);

        scoreCollect2 = line(startPose, collect2Pose).linear(startPose, collect2Pose);

        collectScore2 = line(collect2Pose, startPose).linear(collect2Pose, startPose);

        scorePickup3 = line(startPose, pickup3Pose).linear(startPose, pickup3Pose);

        pickupCollect3 = line(pickup3Pose, collect3Pose).linear(pickup3Pose, collect3Pose);

        collectScore3 = line(collect3Pose, oppositeScorePose).linear(collect3Pose, oppositeScorePose);

        scoreCollect4 = line(oppositeScorePose, collect4Pose).linear(oppositeScorePose, collect4Pose);

        collectScore4 = line(collect4Pose, startPose).linear(collect4Pose, startPose);

        escape = line(startPose, outOfStartPose).linear(startPose, outOfStartPose);


        autonomousSequence = new SequentialCommandGroup(
                // score pre-load
                new ParallelCommandGroup(new ShootCommand(shooterSubsystem),
                        new FollowPathCommand(follower, scorePreload)),
                new WaitCommand(500),
                new ProceedCommand(stopperSubsystem),
                new IntakeCommand(intakeSubsystem),
                new WaitCommand(500),
                new StopShootCommand(shooterSubsystem),

                // collect first batch
                new ParallelCommandGroup(new FollowPathCommand(follower, scoreCollect1),
                        new IntakeCommand(intakeSubsystem), new RestrictCommand(stopperSubsystem)),
                new WaitCommand(750),

                new StopIntakeCommand(intakeSubsystem),
                new ShootCommand(shooterSubsystem),

                // score first batch
                new FollowPathCommand(follower, collectScore1),
                new ProceedCommand(stopperSubsystem),
                new IntakeCommand(intakeSubsystem),
                new WaitCommand(750),
                new StopShootCommand(shooterSubsystem),

                // collect second batch
                new ParallelCommandGroup(new FollowPathCommand(follower, scoreCollect2),
                        new IntakeCommand(intakeSubsystem)),
                new WaitCommand(100),
                new StopIntakeCommand(intakeSubsystem),
                new ShootCommand(shooterSubsystem),

                // score second batch
                new FollowPathCommand(follower, collectScore2),
                new ProceedCommand(stopperSubsystem),
                new IntakeCommand(intakeSubsystem),
                new WaitCommand(750),
                new StopShootCommand(shooterSubsystem),

                // collect third batch
                new SequentialCommandGroup(new FollowPathCommand(follower, scorePickup3),
                        new RestrictCommand(stopperSubsystem)),
                new WaitCommand(100),
                new ParallelCommandGroup(new FollowPathCommand(follower, pickupCollect3),
                        new IntakeCommand(intakeSubsystem)),
                new WaitCommand(1000),
                new StopIntakeCommand(intakeSubsystem),
                new ShootCommand(shooterSubsystem),

                // score third batch
                new FollowPathCommand(follower, collectScore3),
                new ProceedCommand(stopperSubsystem),
                new IntakeCommand(intakeSubsystem),
                new WaitCommand(750),
                new StopShootCommand(shooterSubsystem),

                new FollowPathCommand(follower, escape),
                new WaitCommand(10000)
        );

        schedule(autonomousSequence);
    }

    @Override
    public void run() {
        super.run();
        follower.update();
    }
}