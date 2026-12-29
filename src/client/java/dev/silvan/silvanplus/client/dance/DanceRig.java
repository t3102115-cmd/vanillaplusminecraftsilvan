package dev.silvan.silvanplus.client.dance;

import dev.silvan.silvanplus.client.mixin.ModelPartAccessor;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.monster.creeper.CreeperModel;
import net.minecraft.client.model.monster.spider.SpiderModel;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

/** Works out from the names and rest positions of the parts how a model can be made to dance. */
final class DanceRig {
	enum Shape {
		/** Two legs, possibly arms or wings. Creepers count too, their legs move in pairs. */
		BIPED,
		QUADRUPED,
		/** No usable legs: bounce and lean as a whole. */
		BLOB
	}

	enum Role {
		TORSO, HEAD, ARM_R, ARM_L, LEG_R, LEG_L, FRONT_R, FRONT_L, TAIL, TAIL_TIP
	}

	/**
	 * A part that is moved, with its rest transform inside the container holding the legs.
	 *
	 * @param parentRest rest rotation of the parent if the parent belongs to the torso, null for direct children of the container
	 */
	record Bone(ModelPart part, Role role, Vector3f rest, Quaternionf restRotation, @Nullable Quaternionf parentRest) {
	}

	private static final Set<String> HEADS = Set.of("head", "head_parts");
	private static final Map<String, Role> LIMBS = Map.ofEntries(
		Map.entry("right_leg", Role.LEG_R), Map.entry("left_leg", Role.LEG_L),
		Map.entry("right_hind_leg", Role.LEG_R), Map.entry("left_hind_leg", Role.LEG_L),
		Map.entry("backlegs", Role.LEG_R), Map.entry("frontlegs", Role.FRONT_R),
		Map.entry("right_front_leg", Role.FRONT_R), Map.entry("left_front_leg", Role.FRONT_L),
		Map.entry("right_arm", Role.ARM_R), Map.entry("left_arm", Role.ARM_L),
		Map.entry("right_wing", Role.ARM_R), Map.entry("left_wing", Role.ARM_L),
		Map.entry("tail", Role.TAIL), Map.entry("tail1", Role.TAIL), Map.entry("tail2", Role.TAIL_TIP)
	);

	final Shape shape;
	final List<Bone> bones = new ArrayList<>();
	/** Parts of a {@link Shape#BLOB} that wiggle along. */
	final List<ModelPart> danglers = new ArrayList<>();
	/** Point between the hips, and the floor, in container space. */
	final Vector3f waist = new Vector3f();
	float ground = 24.0F;
	float legLength = 12.0F;
	/** Folded arms of villager-like models, hidden while the real arms dance. */
	@Nullable ModelPart foldedArms;

	DanceRig(final Model<?> model) {
		ModelPart root = model.root();
		ModelPart container = null;
		float offset = root.getInitialPose().y();
		String[] legNames = {"right_leg", "right_hind_leg", "backlegs"};
		Found found = findParent(root, "root", legNames, offset);
		boolean usable = found != null && !found.name.equals("body") && !(model instanceof SpiderModel);
		if (usable) {
			container = found.part;
			this.ground = 24.0F - found.offsetY;
		}

		if (container == null) {
			this.shape = Shape.BLOB;
			this.collectDanglers(root);
			return;
		}

		boolean creeper = model instanceof CreeperModel;
		boolean fourLegs = !creeper && (container.hasChild("right_front_leg") || container.hasChild("frontlegs"));
		this.shape = fourLegs ? Shape.QUADRUPED : Shape.BIPED;
		for (Map.Entry<String, ModelPart> child : children(container).entrySet()) {
			this.addTopLevel(child.getKey(), child.getValue(), creeper);
		}

		int hips = 0;
		for (Bone bone : this.bones) {
			if (bone.role == Role.LEG_R || bone.role == Role.LEG_L) {
				this.waist.add(bone.rest);
				hips++;
			}
		}

		this.waist.div(Math.max(1, hips));
		this.waist.x = 0.0F;
		this.legLength = Math.max(1.0F, this.ground - this.waist.y);
		if (container.hasChild("arms") && container.hasChild("right_arm")) {
			this.foldedArms = container.getChild("arms");
		}
	}

	private void addTopLevel(final String name, final ModelPart part, final boolean creeper) {
		Role role = HEADS.contains(name) ? Role.HEAD : LIMBS.getOrDefault(name, Role.TORSO);
		if (creeper) {
			role = role == Role.FRONT_R ? Role.LEG_R : role == Role.FRONT_L ? Role.LEG_L : role;
		}

		PartPose pose = part.getInitialPose();
		Quaternionf rotation = rotation(pose);
		this.bones.add(new Bone(part, role, new Vector3f(pose.x(), pose.y(), pose.z()), rotation, null));
		if (role == Role.TORSO) {
			this.addNested(part, rotation);
		}
	}

	/** Heads, arms and tails attached to the body follow it by themselves and only need their own rotation. */
	private void addNested(final ModelPart parent, final Quaternionf parentRotation) {
		for (Map.Entry<String, ModelPart> child : children(parent).entrySet()) {
			ModelPart part = child.getValue();
			PartPose pose = part.getInitialPose();
			Quaternionf rotation = new Quaternionf(parentRotation).mul(rotation(pose));
			Role role = HEADS.contains(child.getKey()) ? Role.HEAD : LIMBS.get(child.getKey());
			if (role == null) {
				this.addNested(part, rotation);
			} else if (role != Role.LEG_L && role != Role.LEG_R) {
				this.bones.add(new Bone(part, role, new Vector3f(pose.x(), pose.y(), pose.z()), rotation, new Quaternionf(parentRotation)));
			}
		}
	}

	private void collectDanglers(final ModelPart parent) {
		for (Map.Entry<String, ModelPart> child : children(parent).entrySet()) {
			String name = child.getKey();
			boolean dangles = name.contains("leg") || name.contains("fin") || name.contains("tentacle") || name.contains("wing")
				|| name.contains("tail") || name.contains("arm") || name.contains("rod") || name.contains("part");
			if (dangles && !name.equals("head_parts")) {
				this.danglers.add(child.getValue());
			} else {
				this.collectDanglers(child.getValue());
			}
		}
	}

	private record Found(ModelPart part, String name, float offsetY) {
	}

	private static @Nullable Found findParent(final ModelPart part, final String name, final String[] wanted, final float offsetY) {
		for (String child : wanted) {
			if (part.hasChild(child)) {
				return new Found(part, name, offsetY);
			}
		}

		for (Map.Entry<String, ModelPart> child : children(part).entrySet()) {
			Found found = findParent(child.getValue(), child.getKey(), wanted, offsetY + child.getValue().getInitialPose().y());
			if (found != null) {
				return found;
			}
		}

		return null;
	}

	private static Map<String, ModelPart> children(final ModelPart part) {
		return ((ModelPartAccessor)(Object)part).silvanplus$children();
	}

	private static Quaternionf rotation(final PartPose pose) {
		return new Quaternionf().rotationZYX(pose.zRot(), pose.yRot(), pose.xRot());
	}
}
