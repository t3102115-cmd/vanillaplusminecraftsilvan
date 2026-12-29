package dev.silvan.silvanplus.client.dance;

import dev.silvan.silvanplus.ModAttachments;
import dev.silvan.silvanplus.dance.Dance;
import dev.silvan.silvanplus.dance.DanceState;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Bends whatever model an entity has into the current {@link DancePose}. Render thread only. */
public final class DanceAnimator {
	private record Frame(Dance dance, float beat, float weight) {
	}

	private record LastDance(DanceState state, float stoppedAt) {
	}

	private static final RenderStateDataKey<Frame> FRAME = RenderStateDataKey.create(() -> "silvanplus:dance");
	private static final float FADE_TICKS = 5.0F;
	/** How far four-legged animals tip up, in degrees. Not quite 90 keeps a little belly. */
	private static final float REAR_ANGLE = 80.0F;
	private static final Map<Model<?>, DanceRig> RIGS = new WeakHashMap<>();
	private static final Map<LivingEntity, LastDance> LAST = new WeakHashMap<>();

	private DanceAnimator() {
	}

	public static void extract(final LivingEntity entity, final LivingEntityRenderState state, final float partialTicks) {
		DanceState dance = entity.getAttached(ModAttachments.DANCE);
		long now = entity.level().getGameTime();
		Frame frame = null;
		if (dance != null && state.deathTime <= 0.0F) {
			float age = Math.max(0.0F, now - dance.start() + partialTicks);
			frame = new Frame(dance.dance(), age / dance.dance().ticksPerBeat, smooth(Math.min(1.0F, age / FADE_TICKS)));
			LAST.put(entity, new LastDance(dance, -1.0F));
		} else if (!LAST.isEmpty() && LAST.containsKey(entity)) {
			// Ease back into the normal pose instead of snapping.
			LastDance last = LAST.get(entity);
			float stamp = now % 1_000_000L + partialTicks;
			if (last.stoppedAt < 0.0F) {
				last = new LastDance(last.state, stamp);
				LAST.put(entity, last);
			}

			float faded = (stamp - last.stoppedAt) / FADE_TICKS;
			if (faded >= 1.0F || faded < 0.0F || state.deathTime > 0.0F) {
				LAST.remove(entity);
			} else {
				frame = new Frame(last.state.dance(), last.state.beat(now, partialTicks), smooth(1.0F - faded));
			}
		}

		state.setData(FRAME, frame);
	}

	/** Lets the emote menu show a dance nobody is performing. */
	public static void preview(final LivingEntityRenderState state, final Dance dance, final float beat) {
		state.setData(FRAME, new Frame(dance, beat, 1.0F));
	}

	public static void apply(final Model<?> model, final Object state) {
		if (!(state instanceof EntityRenderState renderState)) {
			return;
		}

		Frame frame = renderState.getData(FRAME);
		if (frame == null) {
			return;
		}

		DanceRig rig = RIGS.computeIfAbsent(model, DanceRig::new);
		List<ModelPart> parts = model.allParts();
		float[] before = frame.weight < 1.0F ? capture(parts) : null;
		model.resetPose();
		DancePose pose = Choreography.at(frame.dance, frame.beat);
		if (rig.shape == DanceRig.Shape.BLOB) {
			poseBlob(rig, model.root(), pose, frame.beat);
		} else {
			poseBones(rig, pose);
			moveRoot(model.root(), pose, rig.legLength / 12.0F, rig.legLength, rig.shape == DanceRig.Shape.QUADRUPED ? 2.0F : 1.0F);
			if (rig.foldedArms != null && frame.weight > 0.5F) {
				rig.foldedArms.visible = false;
				for (DanceRig.Bone bone : rig.bones) {
					if (bone.role() == DanceRig.Role.ARM_R || bone.role() == DanceRig.Role.ARM_L) {
						bone.part().visible = true;
					}
				}
			}
		}

		if (before != null) {
			blend(parts, before, frame.weight);
		}
	}

	private static void poseBones(final DanceRig rig, final DancePose pose) {
		boolean quadruped = rig.shape == DanceRig.Shape.QUADRUPED;
		float upright = quadruped ? pose.upright : 0.0F;
		float k = Math.clamp(rig.legLength / 12.0F, 0.25F, 1.6F);
		Vector3f waist = rig.waist;
		// Standing up puts all weight on the hind legs, so slide them to the middle.
		Vector3f shift = new Vector3f(0.0F, 0.0F, -waist.z * upright);
		Vector3f hips = new Vector3f(pose.hipX * k, -pose.hipY * k, -pose.hipZ * k).add(shift);
		Quaternionf torso = rotation(pose.torsoPitch, pose.torsoYaw, pose.torsoRoll);
		Quaternionf body = new Quaternionf(torso).rotateX(rad(-REAR_ANGLE * upright));
		Quaternionf head = rotation(pose.headPitch, pose.headYaw, pose.headRoll);
		// Heads only partly follow the torso, like a real neck would.
		Quaternionf headWorld = new Quaternionf().slerp(torso, 0.35F).mul(head);
		Quaternionf wag = new Quaternionf().rotationY(rad(pose.tailYaw)).rotateX(rad(pose.tailPitch + REAR_ANGLE * upright));
		DanceRig.Bone tail = null;
		for (DanceRig.Bone bone : rig.bones) {
			Quaternionf wanted = switch (bone.role()) {
				case TORSO -> body;
				case HEAD -> headWorld;
				case ARM_R -> new Quaternionf(torso).mul(limb(pose.armR, 1.0F));
				case ARM_L -> new Quaternionf(torso).mul(limb(pose.armL, -1.0F));
				case TAIL, TAIL_TIP -> new Quaternionf(body).mul(wag);
				default -> null;
			};
			ModelPart part = bone.part();
			if (bone.role() == DanceRig.Role.TAIL) {
				tail = bone;
			}

			if (bone.parentRest() != null) {
				if (wanted == null) {
					continue;
				}

				Quaternionf parent = new Quaternionf(body).mul(bone.parentRest());
				rotate(part, parent.invert().mul(wanted).mul(bone.restRotation()));
				continue;
			}

			Vector3f carried = new Vector3f(bone.rest()).sub(waist).rotate(body).add(waist).add(hips);
			switch (bone.role()) {
				case LEG_R -> plant(rig, part, bone, new Vector3f(bone.rest()).add(hips), pose.footR, -1.0F, shift, k, null, 0.0F);
				case LEG_L -> plant(rig, part, bone, new Vector3f(bone.rest()).add(hips), pose.footL, 1.0F, shift, k, null, 0.0F);
				case FRONT_R -> plant(rig, part, bone, carried, pose.pawR, -1.0F, shift, k, new Quaternionf(torso).mul(limb(pose.armR, 1.0F)), upright);
				case FRONT_L -> plant(rig, part, bone, carried, pose.pawL, 1.0F, shift, k, new Quaternionf(torso).mul(limb(pose.armL, -1.0F)), upright);
				case TAIL_TIP -> {
					// Cats have a second tail segment that is a sibling of the first one.
					if (tail != null) {
						Vector3f joint = new Vector3f(tail.rest()).sub(waist).rotate(body).add(waist).add(hips);
						part.setPos(0.0F, 0.0F, 0.0F);
						carried = new Vector3f(bone.rest()).sub(tail.rest()).rotate(wanted).add(joint);
					}

					move(part, carried);
					rotate(part, new Quaternionf(wanted).rotateY(rad(pose.tailYaw * 0.6F)).rotateX(1.7F).mul(bone.restRotation()));
				}
				default -> {
					move(part, carried);
					rotate(part, new Quaternionf(wanted).mul(bone.restRotation()));
				}
			}
		}
	}

	/** Points a leg from its joint to where the foot should be; "bending the knee" shortens it. */
	private static void plant(
		final DanceRig rig, final ModelPart part, final DanceRig.Bone bone, final Vector3f joint, final DancePose.Foot foot, final float outwards,
		final Vector3f shift, final float k, final Quaternionf raised, final float raisedAmount
	) {
		float length = Math.max(1.0F, rig.ground - bone.rest().y);
		Vector3f target = new Vector3f(bone.rest().x + outwards * foot.x * k, rig.ground - foot.y * k, bone.rest().z - foot.z * k).add(shift);
		Vector3f leg = target.sub(joint);
		float reach = Math.max(0.5F, leg.length());
		float x = (float)Math.asin(Math.clamp(leg.z / reach, -1.0F, 1.0F));
		float z = (float)Math.atan2(-leg.x, leg.y);
		Quaternionf rotation = new Quaternionf().rotationZYX(z, 0.0F, x);
		float stretch = Math.clamp(reach / length, 0.45F, 1.2F);
		if (raised != null && raisedAmount > 0.0F) {
			rotation.slerp(raised, raisedAmount);
			stretch += (1.0F - stretch) * raisedAmount;
		}

		move(part, joint);
		rotate(part, rotation.mul(bone.restRotation()));
		part.yScale *= stretch;
	}

	private static void moveRoot(final ModelPart root, final DancePose pose, final float k, final float hipHeight, final float thickness) {
		float lying = square((float)Math.sin(rad(pose.pitch)));
		float pivot = hipHeight * lying;
		Quaternionf turn = new Quaternionf().rotationY(rad(-pose.yaw)).rotateZ(rad(pose.roll)).rotateX(rad(pose.pitch));
		Vector3f center = new Vector3f(0.0F, 24.0F - pivot, 0.0F);
		Vector3f position = new Vector3f(root.x, root.y, root.z).sub(center).rotate(turn).add(center);
		position.y += (pivot - pose.pivotY * thickness * Math.max(0.5F, k)) * lying - pose.jump * k;
		Quaternionf rest = new Quaternionf().rotationZYX(root.zRot, root.yRot, root.xRot);
		move(root, position);
		rotate(root, turn.mul(rest));
	}

	private static void poseBlob(final DanceRig rig, final ModelPart root, final DancePose pose, final float beat) {
		float squash = 1.0F + 0.035F * (pose.hipY + pose.jump * 0.8F);
		float spread = 1.0F / (float)Math.sqrt(squash);
		Quaternionf turn = new Quaternionf().rotationY(rad(-pose.yaw)).rotateZ(rad(pose.roll)).rotateX(rad(pose.pitch * 0.2F))
			.mul(rotation(pose.torsoPitch * 0.6F, pose.torsoYaw * 1.4F, pose.torsoRoll * 1.2F + pose.hipX * 2.0F));
		Vector3f center = new Vector3f(0.0F, 24.0F, 0.0F);
		Vector3f position = new Vector3f(root.x, root.y, root.z).sub(center).mul(spread, squash, spread).rotate(turn).add(center);
		position.add(pose.hipX * 0.8F, -pose.jump, 0.0F);
		Quaternionf rest = new Quaternionf().rotationZYX(root.zRot, root.yRot, root.xRot);
		move(root, position);
		rotate(root, turn.mul(rest));
		root.xScale *= spread;
		root.yScale *= squash;
		root.zScale *= spread;
		for (int i = 0; i < rig.danglers.size(); i++) {
			float wave = (float)Math.sin((beat * 0.5F + i * 0.17F) * Math.PI * 2.0);
			ModelPart part = rig.danglers.get(i);
			part.zRot += 0.28F * wave;
			part.xRot += 0.18F * (float)Math.cos((beat * 0.5F + i * 0.23F) * Math.PI * 2.0);
		}
	}

	/** @param side 1 for the right arm, -1 for the left */
	private static Quaternionf limb(final DancePose.Limb limb, final float side) {
		return new Quaternionf().rotationY(rad(-side * limb.in)).rotateX(rad(-limb.raise)).rotateZ(rad(side * limb.out));
	}

	private static Quaternionf rotation(final float pitch, final float yaw, final float roll) {
		return new Quaternionf().rotationZYX(rad(roll), rad(-yaw), rad(pitch));
	}

	private static void move(final ModelPart part, final Vector3f position) {
		part.setPos(position.x, position.y, position.z);
	}

	private static void rotate(final ModelPart part, final Quaternionf rotation) {
		Vector3f euler = rotation.getEulerAnglesZYX(new Vector3f());
		part.setRotation(euler.x, euler.y, euler.z);
	}

	private static float[] capture(final List<ModelPart> parts) {
		float[] out = new float[parts.size() * 9];
		int i = 0;
		for (ModelPart part : parts) {
			out[i++] = part.x;
			out[i++] = part.y;
			out[i++] = part.z;
			out[i++] = part.xRot;
			out[i++] = part.yRot;
			out[i++] = part.zRot;
			out[i++] = part.xScale;
			out[i++] = part.yScale;
			out[i++] = part.zScale;
		}

		return out;
	}

	private static void blend(final List<ModelPart> parts, final float[] from, final float weight) {
		int i = 0;
		for (ModelPart part : parts) {
			part.x = mix(weight, from[i], part.x);
			part.y = mix(weight, from[i + 1], part.y);
			part.z = mix(weight, from[i + 2], part.z);
			Quaternionf target = new Quaternionf().rotationZYX(part.zRot, part.yRot, part.xRot);
			rotate(part, new Quaternionf().rotationZYX(from[i + 5], from[i + 4], from[i + 3]).slerp(target, weight));
			part.xScale = mix(weight, from[i + 6], part.xScale);
			part.yScale = mix(weight, from[i + 7], part.yScale);
			part.zScale = mix(weight, from[i + 8], part.zScale);
			i += 9;
		}
	}

	private static float mix(final float t, final float a, final float b) {
		return a + (b - a) * t;
	}

	private static float smooth(final float t) {
		return t * t * (3.0F - 2.0F * t);
	}

	private static float square(final float v) {
		return v * v;
	}

	private static float rad(final float degrees) {
		return degrees * (float)(Math.PI / 180.0);
	}
}
