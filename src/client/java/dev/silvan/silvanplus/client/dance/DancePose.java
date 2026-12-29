package dev.silvan.silvanplus.client.dance;

/**
 * One frame of choreography, described for a humanoid with 12 pixel legs and retargeted to every other body
 * by {@link DanceAnimator}.
 *
 * <p>Positions are pixels: x towards the dancer's left, y up, z forward. Angles are degrees.
 */
final class DancePose {
	/** Whole body around the ground (or {@link #pivotY}). Positive yaw turns left, positive roll tips to the left. */
	float yaw, pitch, roll, pivotY;
	/** Hip offset. Feet stay planted while the hips move, legs bend by getting shorter. */
	float hipX, hipY, hipZ;
	/** Extra height for hips and feet together, i.e. a jump. */
	float jump;
	/** Upper body around the waist. Positive pitch bends forward. */
	float torsoPitch, torsoYaw, torsoRoll;
	/** Head relative to the world, positive pitch looks down. */
	float headPitch, headYaw, headRoll;
	final Limb armR = new Limb();
	final Limb armL = new Limb();
	/** Foot offsets from the standing position: x is outwards for either foot. */
	final Foot footR = new Foot();
	final Foot footL = new Foot();

	/** 0 = four-legged animals stay on all fours, 1 = they stand up on their hind legs. */
	float upright = 1.0F;
	final Foot pawR = new Foot();
	final Foot pawL = new Foot();
	float tailYaw, tailPitch;

	/** raise: 0 hangs down, 90 points forward, 180 straight up. out: sideways away from the body. in: crossing in front. */
	static final class Limb {
		float raise, out, in;

		void set(final float raise, final float out, final float in) {
			this.raise = raise;
			this.out = out;
			this.in = in;
		}
	}

	static final class Foot {
		float x, y, z;

		void set(final float x, final float y, final float z) {
			this.x = x;
			this.y = y;
			this.z = z;
		}
	}

	void arms(final float raise, final float out, final float in) {
		this.armR.set(raise, out, in);
		this.armL.set(raise, out, in);
	}
}
