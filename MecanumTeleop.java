package org.firstinspires.ftc.teamcode;

import static com.qualcomm.robotcore.hardware.DcMotor.ZeroPowerBehavior.BRAKE;

import com.qualcomm.robotcore.eventloop.opmode.*;
import com.qualcomm.robotcore.hardware.*;
@TeleOp(name = "BioBuzz Mecanum Teleop", group = "StarterBot")
public class MecanumTeleop extends OpMode{
    private DcMotor LBD;
    private DcMotor LFD;
    private DcMotor RBD;
    private DcMotor RFD;
    private DcMotorEx launcher = null;
    private DcMotor intake = null;
    private CRServo leftIntakeServo = null;
    private CRServo rightIntakeServo = null;
    private CRServo windmillServo = null;
    public final int LAUNCHER_TARGET_VELOCITY = 1375;
    double LBP;
    double LFP;
    double RBP;
    double RFP;
    double intakePower;
    double windmillPower;

    @Override
    public void init() {

        LFD = hardwareMap.get(DcMotor.class, "left_front_drive");
        LBD = hardwareMap.get(DcMotor.class, "left_back_drive");
        RFD = hardwareMap.get(DcMotor.class, "right_front_drive");
        RBD = hardwareMap.get(DcMotor.class, "right_back_drive");
        intake = hardwareMap.get(DcMotor.class, "intake");
        leftIntakeServo = hardwareMap.get(CRServo.class, "left_intake_servo");
        rightIntakeServo = hardwareMap.get(CRServo.class, "right_intake_servo");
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
        mecanumDrive(-gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x);
        launch();
        telemetry.addData("right back power", RBP);
        telemetry.update();
    }

    void mecanumDrive(double y, double x, double rx) {
        double speedMultiplier = gamepad1.left_bumper ? 2.0 : 1.0;
        LBP = y - x + rx;
        LFP = y + x + rx;
        RBP = y + x - rx;
        RFP = y - x - rx;
        double max = Math.max(1.0, Math.max(Math.abs(LBP), Math.max(Math.abs(LFP), Math.max(Math.abs(RBP), Math.abs(RFP)))));
        LBP /= max * speedMultiplier;
        LFP /= max * speedMultiplier;
        RBP /= max * speedMultiplier;
        RFP /= max * speedMultiplier;
        LBD.setPower(LBP);
        LFD.setPower(LFP);
        RBD.setPower(RBP);
        RFD.setPower(RFP);
    }
    void launch() {

        if (gamepad2.left_trigger > 0.5) {
            launcher.setVelocity(LAUNCHER_TARGET_VELOCITY);
        }
        else if (gamepad2.left_bumper) {
            launcher.setVelocity(-LAUNCHER_TARGET_VELOCITY);
        }
        else {
            launcher.setVelocity(0);
        }
        intakePower = 0;
        windmillPower = 0;

        // Check manual intake controls (bumpers/triggers)
        if (gamepad2.right_trigger > 0.5) {
            intakePower = 1.0;
        }
        else if (gamepad2.right_bumper) {
            intakePower = -1.0;
        }

        // Check manual indexer controls (right bumper/trigger)
        if (gamepad2.a) {
            windmillPower = 1.0;
        }
        else if (gamepad2.b) {
            windmillPower = -1.0;
        }

        // Check simultaneous arrow controls (overrides if arrows are pressed)
        if (gamepad2.dpad_up) {
            intakePower = 1.0;
            windmillPower = 1.0;
        }
        else if (gamepad2.dpad_down) {
            intakePower = -1.0;
            windmillPower = -1.0;
        }

        // 3. Apply final powers ONCE to motors and servos
        intake.setPower(intakePower);
        leftIntakeServo.setPower(intakePower);
        rightIntakeServo.setPower(intakePower);
        windmillServo.setPower(windmillPower);
    }
}
