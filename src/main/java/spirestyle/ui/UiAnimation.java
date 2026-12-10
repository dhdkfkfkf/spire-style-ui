package spirestyle.ui;

/**
 * Minimal time-based tween. One instance animates one float in design units or
 * 0..1 progress; callers own the instances and drive update(dt) from the game
 * frame. No external dependency.
 */
public final class UiAnimation {
    public interface Easing {
        float apply(float t);
    }

    public static final Easing LINEAR = new Easing() {
        @Override
        public float apply(float t) {
            return t;
        }
    };

    public static final Easing OUT_CUBIC = new Easing() {
        @Override
        public float apply(float t) {
            float u = 1f - t;
            return 1f - u * u * u;
        }
    };

    public static final Easing IN_OUT_CUBIC = new Easing() {
        @Override
        public float apply(float t) {
            if (t < 0.5f) {
                return 4f * t * t * t;
            }
            float u = -2f * t + 2f;
            return 1f - u * u * u * 0.5f;
        }
    };

    private final float from;
    private final float to;
    private final float duration;
    private final Easing easing;
    private float elapsed;
    private boolean loop;

    public UiAnimation(float from, float to, float duration, Easing easing) {
        this.from = from;
        this.to = to;
        this.duration = Math.max(0.0001f, duration);
        this.easing = easing == null ? LINEAR : easing;
    }

    public UiAnimation loop() {
        loop = true;
        return this;
    }

    public void update(float dt) {
        elapsed += dt;
        if (loop) {
            while (elapsed > duration) {
                elapsed -= duration;
            }
        } else if (elapsed > duration) {
            elapsed = duration;
        }
    }

    public float progress() {
        return Math.min(1f, elapsed / duration);
    }

    public float value() {
        return from + (to - from) * easing.apply(progress());
    }

    /** Jumps to a fraction of the timeline (0..1), keeping the same easing. */
    public void setProgress(float progress) {
        elapsed = Math.max(0f, Math.min(1f, progress)) * duration;
    }

    public void restart() {
        elapsed = 0f;
    }

    public boolean done() {
        return !loop && elapsed >= duration;
    }
}
