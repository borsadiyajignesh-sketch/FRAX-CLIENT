package com.jigneshgaming.frax.world;

/** Perspective projection from world space to GUI coordinates. */
public final class Projection {
    private Projection() {
    }

    /**
     * Projects a world position for a camera with Minecraft yaw/pitch and a
     * vertical field of view. Returns {x, y, distance}, or null when the point is
     * behind the camera.
     */
    public static double[] project(double camX, double camY, double camZ, float yaw, float pitch, double fov,
                                   double x, double y, double z, int width, int height) {
        double dx = x - camX;
        double dy = y - camY;
        double dz = z - camZ;
        double yawRad = Math.toRadians(yaw);
        double pitchRad = Math.toRadians(pitch);
        // Forward, right and up basis vectors of the camera.
        double fx = -Math.sin(yawRad) * Math.cos(pitchRad);
        double fy = -Math.sin(pitchRad);
        double fz = Math.cos(yawRad) * Math.cos(pitchRad);
        double rx = -Math.cos(yawRad);
        double rz = -Math.sin(yawRad);
        double ux = -rz * fy;
        double uy = rz * fx - rx * fz;
        double uz = rx * fy;
        double depth = dx * fx + dy * fy + dz * fz;
        if (depth < 0.1) {
            return null;
        }
        double side = dx * rx + dz * rz;
        double up = dx * ux + dy * uy + dz * uz;
        double focal = (height / 2.0) / Math.tan(Math.toRadians(fov) / 2.0);
        double sx = width / 2.0 + side / depth * focal;
        double sy = height / 2.0 - up / depth * focal;
        return new double[]{sx, sy, Math.sqrt(dx * dx + dy * dy + dz * dz)};
    }
}
