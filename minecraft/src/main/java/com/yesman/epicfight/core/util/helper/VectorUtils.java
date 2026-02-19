package com.yesman.epicfight.core.util.helper;

import net.minecraft.world.phys.Vec3;
import org.joml.Quaterniond;
import org.joml.Vector3d;
import org.joml.Vector3f;

public final class VectorUtils {
    /// Transform float vector to a double vector
    public static Vec3 floatToDoubleVector(Vector3f fVector) {
        return new Vec3(fVector.x(), fVector.y(), fVector.z());
    }

    /// Transform double vector to a float vector
    public static Vector3f doubleToFloatVector(Vec3 dVector) {
        return new Vector3f((float)dVector.x(), (float)dVector.y(), (float)dVector.z());
    }

    /// Transform a joml library vector into a minecraft vector
    public static Vec3 jomlVectorToPhysicsVector(Vector3d src) {
        return new Vec3(src.x(), src.y(), src.z());
    }

    /// Rotates a vector by a quaternion
    public static Vec3 rotateByQuaternion(Quaterniond rotator, Vec3 src) {
        return jomlVectorToPhysicsVector(rotator.transform(src.x(), src.y(), src.z(), new Vector3d()));
    }

    private VectorUtils() {}
}
