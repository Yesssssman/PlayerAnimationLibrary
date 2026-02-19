package com.yesman.epicfight.core.math;

import org.jetbrains.annotations.NotNull;

/// A utility to define a time period
///
/// @param from     when the window starts
/// @param to       when the window ends
public record TimeWindow(float from, float to) implements Comparable<TimeWindow> {
    /// Compare by `from`, since `to` is ignorable in ordering
    @Override
    public int compareTo(@NotNull TimeWindow o) {
        return Float.compare(from, o.from);
    }

    /// Returns whether given time is in window
    public boolean isIn(float t) {
        return t >= from && t < to;
    }
}
