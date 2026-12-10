package org.firstinspires.ftc.teamcode;

import static com.qualcomm.robotcore.hardware.DcMotor.ZeroPowerBehavior.BRAKE;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.util.ElapsedTime;

@Autonomous(name = "BioBuzz Mecanum Autonomous", group = "StarterBot")
public class MecanumAutonomous extends OpMode {
    private enum AutonState {
        DELAY,
        FIRST,
        SECOND,
        THIRD,
        FOURTH,
        DONE
    }
    private AutonState currentState = AutonState.FIRST;

    // Declare OpMode members.
    private DcMotor LFD = null;
    private DcMotor LBD  = null;
    private DcMotor RFD = null;
    private DcMotor RBD = null;
    private DcMotorEx launcher = null;
    private DcMotor intake = null;
    private CRServo windmillServo = null;

    private ElapsedTime stateTimer = new ElapsedTime();
    private int steps = 0;
    public final int LAUNCHER_TARGET_VELOCITY = 1375;

    @Override
    public void init() {

        LFD = hardwareMap.get(DcMotor.class, "left_front_drive");
        LBD = hardwareMap.get(DcMotor.class, "left_back_drive");
        RFD = hardwareMap.get(DcMotor.class, "right_front_drive");
        RBD = hardwareMap.get(DcMotor.class, "right_back_drive");
        intake = hardwareMap.get(DcMotor.class, "intake");
        windmillServo = hardwareMap.get(CRServo.class, "windmill");
        launcher = hardwareMap.get(DcMotorEx.class, "launcher");

        windmillServo.setDirection(CRServo.Direction.REVERSE);

        LFD.setDirection(DcMotor.Direction.REVERSE);
        LBD.setDirection(DcMotor.Direction.FORWARD);
        RFD.setDirection(DcMotor.Direction.FORWARD);
        RBD.setDirection(DcMotor.Direction.REVERSE);

        LFD.setZeroPowerBehavior(BRAKE);
        LBD.setZeroPowerBehavior(BRAKE);
        RFD.setZeroPowerBehavior(BRAKE);
        RBD.setZeroPowerBehavior(BRAKE);
        intake.setZeroPowerBehavior(BRAKE);

        // Auto leaves the drive motors in RUN_TO_POSITION, so switch back to plain power control.
        LFD.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        LBD.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        RFD.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        RBD.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        launcher.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        launcher.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(40, 0, 0, 12.5));

        telemetry.addData("Status", "Initialized");
        telemetry.update();
    }

    @Override
    public void loop() {
        switch (currentState) {
            case DELAY:
                if (stateTimer.seconds() > 0.0) {
                    currentState = AutonState.FIRST;
                }
            case FIRST:
                launcher.setVelocity(LAUNCHER_TARGET_VELOCITY);
                if (stateTimer.seconds() > 5.0) {
                    stateTimer.reset();
                    currentState = AutonState.SECOND;
                }
                break;
            case SECOND:
                windmillServo.setPower(1.0);
                if (stateTimer.seconds() > 0.3) {
                    windmillServo.setPower(0);
                    stateTimer.reset();
                    currentState = AutonState.THIRD;
                }
                break;
            case THIRD:
                if (steps >= 3) {
                    launcher.setVelocity(0);
                    intake.setPower(0);
                    windmillServo.setPower(0);
                    currentState = AutonState.FOURTH;
                }
                if (stateTimer.seconds() > 3.0) {
                    stateTimer.reset();
                    steps++;
                    currentState = AutonState.SECOND;
                }
                break;
            case FOURTH:
                LBD.setPower(-0.5);
                LFD.setPower(-0.5);
                RBD.setPower(-0.5);
                RFD.setPower(-0.5);
                if (stateTimer.seconds() > 1.0) {
                    LBD.setPower(0);
                    LFD.setPower(0);
                    RBD.setPower(0);
                    RFD.setPower(0);
                    stateTimer.reset();
                    currentState = AutonState.DONE;
                }
                break;
            case DONE:
                break;
        }
    }
}