package com.yesman.epicfight.core.util.helper;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Math;

import java.util.*;

public class MathUtils {
    /// Normalized directional vector to positive X
	public static final Vec3 XP = new Vec3(1.0D, 0.0D, 0.0D);

    /// Normalized directional vector to negative X
	public static final Vec3 XN = new Vec3(-1.0D, 0.0D, 0.0D);

    /// Normalized directional vector to positive Y
	public static final Vec3 YP = new Vec3(0.0D, 1.0D, 0.0D);

    /// Normalized directional vector to negative Y
	public static final Vec3 YN = new Vec3(0.0D, -1.0D, 0.0D);

    /// Normalized directional vector to positive Z
	public static final Vec3 ZP = new Vec3(0.0D, 0.0D, 1.0D);

    /// Normalized directional vector to negative Z
	public static final Vec3 ZN = new Vec3(0.0D, 0.0D, -1.0D);

    /// Get a sign of number. Returns 0 if a given value is 0
	public static int getSign(double value) {
        if (value == 0.0D) return 0;
		return value > 0.0D ? 1 : -1;
	}

    /// Returns a forward vector rotated by pitch and yaw
	public static Vec3 getForwardVectorByRotation(float pitch, float yaw) {
		float f = pitch * (float) Math.PI / 180F;
		float f1 = -yaw * (float) Math.PI / 180F;
		float f2 = Mth.cos(f1);
		float f3 = Mth.sin(f1);
		float f4 = Mth.cos(f);
		float f5 = Mth.sin(f);
		
		return new Vec3(f3 * f4, -f5, f2 * f4);
	}
	
	public static float findNearestRotation(float src, float rotation) {
		float diff = Math.abs(src - rotation);
		float idealRotation = rotation;
		int sign = Mth.sign(src - rotation);
		
		if (sign == 0) {
			return rotation;
		}
		
		while (true) {
			float next = idealRotation + sign * 360.0F;
			
			if (Math.abs(src - next) > diff) {
				return idealRotation;
			}
			
			idealRotation = next;
			diff = Math.abs(src - next);
		}
	}
	
	public static Vec3 getNearestVector(Vec3 from, Vec3... vectors) {
		double minLength = 1000000.0D;
		int index = 0;
		
		for (int i = 0; i < vectors.length; i++) {
			if (vectors[i] == null) {
				continue;
			}
			
			double distSqr = from.distanceToSqr(vectors[i]);
			
			if (distSqr < minLength) {
				minLength = distSqr;
				index = i;
			}
		}
		
		return vectors[index];
	}
	
	public static Vec3 getNearestVector(Vec3 from, List<Vec3> vectors) {
		return getNearestVector(from, vectors.toArray(new Vec3[0]));
	}
	
	public static int greatest(int... iList) {
		int max = Integer.MIN_VALUE;
		
		for (int i : iList) {
			if (max < i) {
				max = i;
			}
		}
		
		return max;
	}
	
	public static int least(int... iList) {
		int min = Integer.MAX_VALUE;
		
		for (int i : iList) {
			if (min > i) {
				min = i;
			}
		}
		
		return min;
	}
	
	public static float greatest(float... fList) {
		float max = -1000000.0F;
		
		for (float f : fList) {
			if (max < f) {
				max = f;
			}
		}
		
		return max;
	}
	
	public static float least(float... fList) {
		float min = 1000000.0F;
		
		for (float f : fList) {
			if (min > f) {
				min = f;
			}
		}
		
		return min;
	}
	
	public static double greatest(double... dList) {
		double max = -1000000.0D;
		
		for (double d : dList) {
			if (max < d) {
				max = d;
			}
		}
		
		return max;
	}
	
	public static double least(double... dList) {
		double min = 1000000.0D;
		
		for (double d : dList) {
			if (min > d) {
				min = d;
			}
		}
		
		return min;
	}

	private MathUtils() {}
}