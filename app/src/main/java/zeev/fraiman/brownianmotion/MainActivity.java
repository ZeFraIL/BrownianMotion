package zeev.fraiman.brownianmotion;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private BrownianMotionView brownianMotionView;
    private TextView numParticlesTextView;
    private SeekBar numParticlesSeekBar;
    private TextView stepSizeTextView;
    private SeekBar stepSizeSeekBar;
    private TextView stepTimeTextView;
    private SeekBar stepTimeSeekBar;
    private Button startStopButton;
    private Button resetButton;
    private LinearLayout controlsLayout;

    private final int initialNumParticles = 10;
    private final int initialStepSize = 10;
    private final int initialStepTimeProgress = 0; // 0.1s

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        brownianMotionView = findViewById(R.id.brownianMotionView);
        numParticlesTextView = findViewById(R.id.numParticlesTextView);
        numParticlesSeekBar = findViewById(R.id.numParticlesSeekBar);
        stepSizeTextView = findViewById(R.id.stepSizeTextView);
        stepSizeSeekBar = findViewById(R.id.stepSizeSeekBar);
        stepTimeTextView = findViewById(R.id.stepTimeTextView);
        stepTimeSeekBar = findViewById(R.id.stepTimeSeekBar);
        startStopButton = findViewById(R.id.startStopButton);
        resetButton = findViewById(R.id.resetButton);
        controlsLayout = findViewById(R.id.controlsLayout);

        setupSeekBars();
        resetToDefaults();

        controlsLayout.post(() -> {
            int boundary = brownianMotionView.getHeight() - controlsLayout.getHeight();
            brownianMotionView.setBottomBoundary(boundary);
        });

        startStopButton.setOnClickListener(v -> {
            if (brownianMotionView.isRunning()) {
                brownianMotionView.stop();
                startStopButton.setText("Start");
            } else {
                int numParticles = numParticlesSeekBar.getProgress() + 1;
                int stepSize = stepSizeSeekBar.getProgress() + 5;
                long stepTime = (stepTimeSeekBar.getProgress() + 1) * 100;
                if(brownianMotionView.isStopped()){
                    brownianMotionView.setStepTime(stepTime);
                    brownianMotionView.resume();
                } else {
                    brownianMotionView.start(numParticles, stepSize, stepTime);
                }
                startStopButton.setText("Stop");
            }
        });

        resetButton.setOnClickListener(v -> resetToDefaults());
    }

    private void setupSeekBars() {
        numParticlesSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                numParticlesTextView.setText(String.format(Locale.US, "Number of Particles: %d", progress + 1));
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) { }
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) { }
        });

        stepSizeSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                stepSizeTextView.setText(String.format(Locale.US, "Step Size: %d", progress + 5));
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) { }
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) { }
        });

        stepTimeSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                float time = (progress + 1) * 0.1f;
                stepTimeTextView.setText(String.format(Locale.US, "Step Time: %.1fs", time));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) { }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) { }
        });
    }

    private void resetToDefaults() {
        brownianMotionView.reset();
        startStopButton.setText("Start");
        numParticlesSeekBar.setProgress(initialNumParticles - 1);
        stepSizeSeekBar.setProgress(initialStepSize - 5);
        stepTimeSeekBar.setProgress(initialStepTimeProgress);
    }
}