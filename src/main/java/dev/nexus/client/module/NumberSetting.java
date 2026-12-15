package dev.nexus.client.module;

import java.math.BigDecimal;
import java.util.Objects;

public final class NumberSetting implements Setting {
    private final String name;
    private final String description;
    private final double defaultValue;
    private final double min;
    private final double max;
    private final double step;
    private double value;

    public NumberSetting(String name, String description, double defaultValue,
                         double min, double max, double step) {
        this.name = Objects.requireNonNull(name);
        this.description = Objects.requireNonNull(description);
        if (!Double.isFinite(defaultValue) || !Double.isFinite(min)
                || !Double.isFinite(max) || !Double.isFinite(step)
                || min > max || step <= 0.0) {
            throw new IllegalArgumentException("Invalid number setting range");
        }
        this.defaultValue = defaultValue;
        this.min = min;
        this.max = max;
        this.step = step;
        setValue(defaultValue);
    }

    @Override public String name() { return name; }
    @Override public String description() { return description; }
    public double value() { return value; }
    public double min() { return min; }
    public double max() { return max; }

    public void increase() { setValue(value + step); }
    public void decrease() { setValue(value - step); }

    @Override public void reset() { setValue(defaultValue); }

    public void setValue(double value) {
        if (!Double.isFinite(value)) return;
        double clamped = Math.max(min, Math.min(max, value));
        double steps = Math.round((clamped - min) / step);
        this.value = Math.max(min, Math.min(max, min + steps * step));
    }

    public String displayValue() {
        if (Math.abs(value - Math.rint(value)) < 0.000001) {
            return Long.toString(Math.round(value));
        }
        int decimals = Math.max(0, Math.min(6,
                BigDecimal.valueOf(step).stripTrailingZeros().scale()));
        return String.format(java.util.Locale.ROOT, "%." + decimals + "f", value);
    }
}
