package dev.silvan.silvanplus.client.dance;

import dev.silvan.silvanplus.dance.Dance;

/** The moves. Everything is a pure function of the beat, so all dancers and the music stay in step. */
final class Choreography {
	private static final float TAU = (float)(Math.PI * 2.0);

	private Choreography() {
	}

	static DancePose at(final Dance dance, final float beat) {
		DancePose p = new DancePose();
		p.tailYaw = 35.0F * sin(beat);
		switch (dance) {
			case GRIDDY -> griddy(p, beat);
			case FLOSS -> floss(p, beat);
			case CITRUS_SHUFFLE -> citrusShuffle(p, beat);
			case LOSER_KICK -> loserKick(p, beat);
			case CLASSIC_GROOVE -> classicGroove(p, beat);
			case ROBOT -> robot(p, beat);
			case FRESH_SWING -> freshSwing(p, beat);
			case HYPE_HOP -> hypeHop(p, beat);
			case PONY_RIDE -> ponyRide(p, beat);
			case AIR_GUITAR -> airGuitar(p, beat);
			case BREAK_SPIN -> breakSpin(p, beat);
			case DISCO_POINT -> discoPoint(p, beat);
			case MOONWALK -> moonwalk(p, beat);
			case MACARENA -> macarena(p, beat);
			case CHICKEN_DANCE -> chickenDance(p, beat);
			case COSSACK_KICK -> cossackKick(p, beat);
			case SPRINKLER -> sprinkler(p, beat);
			case WORM -> worm(p, beat);
			case RUNNING_MAN -> runningMan(p, beat);
			case SHUFFLE -> shuffle(p, beat);
			case BUNNY_HIPS -> bunnyHips(p, beat);
			case ZOMBIE_SHUFFLE -> zombieShuffle(p, beat);
			case CAN_CAN -> canCan(p, beat);
			case DAB -> dab(p, beat);
			case SIX_SEVEN -> sixSeven(p, beat);
			case SIGMA -> sigma(p, beat);
			case MEWING -> mewing(p, beat);
			case AURA_FARM -> auraFarm(p, beat);
			case JACKPOT -> jackpot(p, beat);
			case BALLERINA -> ballerina(p, beat);
			case PAW_POP -> pawPop(p, beat);
			case WIGGLE_BUTT -> wiggleButt(p, beat);
			case ZOOMIES -> zoomies(p, beat);
		}

		return p;
	}

	/** Skipping heel taps with loose swinging arms, then hands up to the eyes. */
	private static void griddy(final DancePose p, final float beat) {
		float phrase = mod(beat, 16.0F);
		float goggles = window(phrase, 11.6F, 16.0F, 0.6F);
		float hop = Math.abs(sin(beat / 2.0F));
		boolean right = mod(beat, 2.0F) < 1.0F;
		float tap = bump(mod(beat, 1.0F));
		p.jump = 1.6F * hop;
		p.hipY = -1.4F + hop;
		DancePose.Foot tapping = right ? p.footR : p.footL;
		DancePose.Foot standing = right ? p.footL : p.footR;
		tapping.set(1.0F + tap, 1.6F * tap, 6.5F * tap);
		standing.set(0.0F, 0.0F, -2.0F * tap);
		p.hipX = (right ? 1.3F : -1.3F) * tap;
		p.torsoPitch = lerp(goggles, 10.0F, -14.0F);
		p.torsoYaw = (right ? 9.0F : -9.0F) * tap;
		p.headPitch = lerp(goggles, 6.0F, -8.0F);
		p.headYaw = 22.0F * sin(beat / 8.0F) * (1.0F - goggles);
		p.headRoll = 7.0F * sin(beat / 2.0F);
		float swing = sin(beat / 2.0F + 0.25F);
		p.armR.set(lerp(goggles, 14.0F + 48.0F * swing, 142.0F), lerp(goggles, 14.0F, 6.0F), lerp(goggles, 0.0F, 34.0F));
		p.armL.set(lerp(goggles, 14.0F + 48.0F * swing, 142.0F), lerp(goggles, 14.0F, 6.0F), lerp(goggles, 0.0F, 34.0F));
	}

	/** Hips one way, both arms the other, one arm in front of the body and one behind, swapping each pass. */
	private static void floss(final DancePose p, final float beat) {
		float swing = snap(beat, 1.0F);
		float front = snap(beat / 2.0F + 0.25F, 1.0F);
		p.hipX = 3.0F * swing;
		p.hipY = -0.8F - 0.5F * Math.abs(cos(beat / 2.0F));
		p.torsoRoll = -9.0F * swing;
		p.torsoYaw = 6.0F * front;
		p.headRoll = 5.0F * swing;
		// "side" swings both arms together to the opposite side of the hips
		float side = -swing * 48.0F;
		p.armR.set(26.0F * front, -side, 0.0F);
		p.armL.set(-26.0F * front, side, 0.0F);
		p.footR.x = 0.8F;
		p.footL.x = 0.8F;
	}

	/** Knees knock in and out while the forearms roll, then a clap and an overhead sweep. */
	private static void citrusShuffle(final DancePose p, final float beat) {
		float phrase = mod(beat, 8.0F);
		float sweep = window(phrase, 5.8F, 8.0F, 0.5F);
		float knees = sin(beat / 2.0F);
		p.hipY = -2.4F + 1.4F * Math.abs(knees);
		p.hipX = 1.8F * sin(beat / 4.0F);
		p.footR.set(1.0F + 1.8F * knees, Math.max(0.0F, 2.0F * sin(beat / 2.0F)), 0.0F);
		p.footL.set(1.0F + 1.8F * knees, Math.max(0.0F, -2.0F * sin(beat / 2.0F)), 0.0F);
		p.torsoPitch = 8.0F - 10.0F * sweep;
		p.torsoRoll = 9.0F * sin(beat / 4.0F);
		p.headRoll = 10.0F * sin(beat / 2.0F);
		p.headPitch = 4.0F * cos(beat);
		float roll = beat * TAU;
		float rollR = 72.0F + 24.0F * (float)Math.sin(roll);
		float rollL = 72.0F - 24.0F * (float)Math.sin(roll);
		float wave = 35.0F * sin(beat / 2.0F);
		p.armR.set(lerp(sweep, rollR, 168.0F), lerp(sweep, 0.0F, 18.0F - wave), lerp(sweep, 34.0F + 10.0F * (float)Math.cos(roll), 0.0F));
		p.armL.set(lerp(sweep, rollL, 168.0F), lerp(sweep, 0.0F, 18.0F + wave), lerp(sweep, 34.0F - 10.0F * (float)Math.cos(roll), 0.0F));
	}

	/** One hand on the forehead, the legs kicking out left and right on every beat. */
	private static void loserKick(final DancePose p, final float beat) {
		boolean right = mod(beat, 2.0F) < 1.0F;
		float kick = bump(mod(beat, 1.0F));
		float side = right ? 1.0F : -1.0F;
		p.jump = 2.2F * kick;
		p.hipY = -0.8F;
		p.hipX = 1.6F * side * kick;
		(right ? p.footR : p.footL).set(7.5F * kick, 3.8F * kick, 1.5F * kick);
		p.torsoRoll = 7.0F * side * kick;
		p.headRoll = -8.0F * side * kick;
		p.headPitch = -5.0F;
		p.armR.set(152.0F + 4.0F * sin(beat), 4.0F, 30.0F);
		p.armL.set(16.0F + 22.0F * kick * side, 26.0F + 10.0F * kick, 0.0F);
	}

	/** Big side-to-side arm swings, a chest pump, a spin of the arms and a pose. */
	private static void classicGroove(final DancePose p, final float beat) {
		float phrase = mod(beat, 8.0F);
		float sway = sin(beat / 2.0F);
		p.hipX = 2.4F * sway;
		p.hipY = -1.2F - 0.9F * Math.abs(cos(beat / 2.0F));
		p.torsoYaw = 14.0F * sway;
		p.torsoRoll = 6.0F * sway;
		p.headYaw = 16.0F * sway;
		p.headPitch = 5.0F * cos(beat);
		p.footR.set(1.0F, 1.6F * Math.max(0.0F, sway), 0.0F);
		p.footL.set(1.0F, 1.6F * Math.max(0.0F, -sway), 0.0F);
		if (phrase < 4.0F) {
			float lift = ease(tri(phrase / 2.0F));
			p.armR.set(30.0F + 112.0F * Math.max(0.0F, -sway) * lift, 12.0F + 38.0F * Math.max(0.0F, sway), 12.0F);
			p.armL.set(30.0F + 112.0F * Math.max(0.0F, sway) * lift, 12.0F + 38.0F * Math.max(0.0F, -sway), 12.0F);
		} else if (phrase < 6.0F) {
			float pump = bump(mod(phrase, 1.0F));
			p.torsoPitch = 10.0F - 18.0F * pump;
			p.arms(78.0F - 20.0F * pump, 4.0F + 44.0F * pump, 26.0F * (1.0F - pump));
		} else {
			float up = ease(clamp01((phrase - 6.0F) / 0.6F)) * (1.0F - ease(clamp01((phrase - 7.6F) / 0.4F)));
			p.torsoPitch = -8.0F * up;
			p.headPitch = -12.0F * up;
			p.armR.set(30.0F + 140.0F * up, 12.0F + 20.0F * up, 12.0F * (1.0F - up));
			p.armL.set(30.0F - 10.0F * up, 12.0F + 34.0F * up, 12.0F * (1.0F - up));
		}
	}

	/** Holds a pose, then snaps to the next one. */
	private static void robot(final DancePose p, final float beat) {
		float[][] keys = {
			// armR raise, out, armL raise, out, torsoYaw, headYaw, torsoPitch, hipX
			{90.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F},
			{90.0F, 0.0F, 90.0F, 0.0F, 24.0F, 24.0F, 0.0F, 1.0F},
			{170.0F, 0.0F, 90.0F, 0.0F, -24.0F, -24.0F, 0.0F, -1.0F},
			{0.0F, 88.0F, 0.0F, 88.0F, 0.0F, 40.0F, 0.0F, 0.0F},
			{0.0F, 88.0F, 170.0F, 0.0F, 0.0F, -40.0F, 0.0F, 1.5F},
			{45.0F, 0.0F, 45.0F, 0.0F, 0.0F, 0.0F, 34.0F, 0.0F},
			{90.0F, 0.0F, 0.0F, 0.0F, -30.0F, 30.0F, 12.0F, -1.5F},
			{0.0F, 0.0F, 90.0F, 0.0F, 30.0F, -30.0F, 12.0F, 1.5F}
		};
		int index = (int)Math.floor(mod(beat, 8.0F));
		float[] from = keys[index];
		float[] to = keys[(index + 1) % keys.length];
		float local = clamp01((mod(beat, 1.0F) - 0.62F) / 0.28F);
		float t = ease(local);
		float jerk = (float)Math.sin(local * Math.PI * 3.0) * (1.0F - local) * 3.0F;
		p.armR.set(lerp(t, from[0], to[0]) + jerk, lerp(t, from[1], to[1]), 0.0F);
		p.armL.set(lerp(t, from[2], to[2]) - jerk, lerp(t, from[3], to[3]), 0.0F);
		p.torsoYaw = lerp(t, from[4], to[4]);
		p.headYaw = lerp(t, from[5], to[5]) + jerk;
		p.torsoPitch = lerp(t, from[6], to[6]);
		p.headPitch = p.torsoPitch * 0.7F;
		p.hipX = lerp(t, from[7], to[7]);
		p.hipY = -0.6F;
		p.tailYaw = p.headYaw;
	}

	/** Arms swinging wide across the body with a deep hip sway and a finger snap at the end of each swing. */
	private static void freshSwing(final DancePose p, final float beat) {
		float swing = snap(beat / 2.0F, 0.8F);
		p.hipX = 3.0F * swing;
		p.hipY = -1.2F - 1.0F * Math.abs(cos(beat / 2.0F));
		p.torsoYaw = -26.0F * swing;
		p.torsoRoll = 6.0F * swing;
		p.headYaw = -20.0F * swing;
		p.headRoll = 9.0F * swing;
		p.armR.set(58.0F, 12.0F + 42.0F * swing, 8.0F);
		p.armL.set(58.0F, 12.0F - 42.0F * swing, 8.0F);
		p.footR.set(0.8F, 1.4F * Math.max(0.0F, swing), 0.0F);
		p.footL.set(0.8F, 1.4F * Math.max(0.0F, -swing), 0.0F);
	}

	/** High knees with a pumping fist, then a full turn in the air. */
	private static void hypeHop(final DancePose p, final float beat) {
		float phrase = mod(beat, 8.0F);
		boolean right = mod(beat, 2.0F) < 1.0F;
		float up = bump(mod(beat, 1.0F));
		p.jump = 2.4F * up;
		p.hipY = -0.8F;
		(right ? p.footR : p.footL).set(0.5F, 5.5F * up, 4.0F * up);
		p.torsoPitch = 6.0F + 6.0F * up;
		p.torsoYaw = (right ? 12.0F : -12.0F) * up;
		p.headPitch = 10.0F * up - 4.0F;
		p.armR.set(150.0F - 45.0F * up, 14.0F, 8.0F);
		p.armL.set(20.0F + 60.0F * (right ? up : 0.0F), 22.0F, 0.0F);
		if (phrase >= 6.0F) {
			float t = clamp01((phrase - 6.0F) / 2.0F);
			float spin = ease(t);
			float arc = bump(t);
			p.yaw = 360.0F * spin;
			p.jump = lerp(arc, p.jump, 7.0F);
			p.armR.set(lerp(arc, p.armR.raise, 172.0F), 16.0F, 0.0F);
			p.armL.set(lerp(arc, p.armL.raise, 172.0F), 16.0F, 0.0F);
		}
	}

	/** Holding the reins and galloping, then swinging a lasso. */
	private static void ponyRide(final DancePose p, final float beat) {
		float phrase = mod(beat, 16.0F);
		float lasso = window(phrase, 7.7F, 15.7F, 0.5F);
		float gallop = bump(mod(beat, 1.0F));
		boolean right = mod(beat, 2.0F) < 1.0F;
		p.hipY = -2.6F + 1.2F * gallop;
		p.jump = 1.5F * gallop;
		p.footR.set(2.2F, right ? 2.6F * gallop : 0.0F, right ? 2.0F * gallop : 0.0F);
		p.footL.set(2.2F, right ? 0.0F : 2.6F * gallop, right ? 0.0F : 2.0F * gallop);
		p.torsoPitch = 4.0F + 8.0F * gallop;
		p.torsoYaw = 10.0F * sin(beat / 4.0F);
		p.headPitch = 6.0F * gallop;
		p.headYaw = 14.0F * sin(beat / 8.0F);
		float rein = 62.0F + 16.0F * gallop;
		float circle = beat * TAU;
		p.armR.set(lerp(lasso, rein, 168.0F + 16.0F * (float)Math.cos(circle)), lerp(lasso, 0.0F, 14.0F + 16.0F * (float)Math.sin(circle)), lerp(lasso, 32.0F, 0.0F));
		p.armL.set(rein, 0.0F, 32.0F);
	}

	/** Strumming hard, head banging, and one windmill every two bars. */
	private static void airGuitar(final DancePose p, final float beat) {
		float phrase = mod(beat, 8.0F);
		float bang = bump(mod(beat, 1.0F));
		p.footR.set(2.4F, 0.0F, -1.5F);
		p.footL.set(2.4F, 0.0F, 1.5F);
		p.hipY = -1.8F - 0.8F * bang;
		p.torsoPitch = -10.0F + 24.0F * bang;
		p.torsoYaw = 14.0F;
		p.headPitch = -14.0F + 48.0F * bang;
		p.headRoll = 9.0F * sin(beat / 2.0F);
		float strum = sin(beat * 2.0F);
		p.armR.set(48.0F + 15.0F * strum, 0.0F, 46.0F);
		if (phrase >= 6.0F) {
			float mill = ease(clamp01((phrase - 6.0F) / 1.6F));
			p.armR.set(48.0F + 360.0F * mill, 8.0F * bump(mill), 46.0F * (1.0F - bump(mill)));
		}

		p.armL.set(66.0F + 5.0F * strum, 54.0F + 8.0F * sin(beat / 2.0F), 0.0F);
	}

	/** Toprock steps, a drop to the floor and a back spin, then popping up again. */
	private static void breakSpin(final DancePose p, final float beat) {
		float phrase = mod(beat, 16.0F);
		float floor = window(phrase, 6.5F, 15.0F, 1.0F);
		float step = sin(beat / 2.0F);
		float cross = bump(mod(beat, 1.0F));
		boolean right = mod(beat, 2.0F) < 1.0F;
		float stand = 1.0F - floor;
		p.jump = 1.4F * cross * stand;
		(right ? p.footR : p.footL).set(-2.0F * cross * stand, 1.6F * cross * stand, 5.0F * cross * stand);
		p.torsoYaw = 18.0F * step * stand;
		p.torsoPitch = 8.0F * stand;
		p.arms(lerp(floor, 40.0F, 24.0F), lerp(floor, 12.0F + 34.0F * cross, 74.0F), lerp(floor, 20.0F * (1.0F - cross), 0.0F));
		// Lying on the back: tip over backwards and turn on the spot, knees tucked and kicking.
		p.pitch = -90.0F * floor;
		p.pivotY = 2.0F * floor;
		p.yaw = 1080.0F * ease(clamp01((phrase - 7.0F) / 7.5F));
		float kick = 3.0F * sin(beat);
		p.footR.x += (3.0F + kick) * floor;
		p.footL.x += (3.0F - kick) * floor;
		p.footR.y += (5.0F + kick) * floor;
		p.footL.y += (5.0F - kick) * floor;
		p.footR.z += 6.0F * floor;
		p.footL.z += 6.0F * floor;
		p.hipZ = 0.0F;
		p.headPitch = 18.0F * floor;
	}

	/** Pointing to the sky and across to the floor, with a hip pop. */
	private static void discoPoint(final DancePose p, final float beat) {
		float phrase = mod(beat, 8.0F);
		boolean mirrored = phrase >= 4.0F;
		float up = ease(tri(mod(phrase, 2.0F) / 2.0F + 0.0F));
		float side = mirrored ? -1.0F : 1.0F;
		p.hipX = side * 2.6F * (1.0F - 2.0F * up);
		p.hipY = -1.2F;
		p.torsoRoll = side * (5.0F - 12.0F * up);
		p.torsoYaw = side * (22.0F - 34.0F * up);
		p.headYaw = side * (14.0F - 40.0F * up);
		p.headPitch = 10.0F - 24.0F * up;
		DancePose.Limb pointing = mirrored ? p.armL : p.armR;
		DancePose.Limb resting = mirrored ? p.armR : p.armL;
		pointing.set(lerp(up, 34.0F, 158.0F), lerp(up, -26.0F, 34.0F), 0.0F);
		resting.set(8.0F, 30.0F, 0.0F);
		p.footR.set(1.4F, 1.2F * Math.max(0.0F, p.hipX / 2.6F), 0.0F);
		p.footL.set(1.4F, 1.2F * Math.max(0.0F, -p.hipX / 2.6F), 0.0F);
	}

	/** Flat foot gliding back while the other one is up on its toes, a hand on the hat, then a quick spin. */
	private static void moonwalk(final DancePose p, final float beat) {
		float phrase = mod(beat, 16.0F);
		float t = mod(beat, 1.0F);
		boolean right = mod(beat, 2.0F) < 1.0F;
		float glide = ease(t);
		DancePose.Foot sliding = right ? p.footR : p.footL;
		DancePose.Foot toe = right ? p.footL : p.footR;
		sliding.set(0.0F, 0.0F, 4.0F - 8.0F * glide);
		toe.set(0.0F, 1.8F * bump(t), -4.0F + 8.0F * glide);
		p.hipY = -0.9F;
		p.torsoPitch = 9.0F;
		p.torsoYaw = (right ? 7.0F : -7.0F) * bump(t);
		p.headPitch = 12.0F + 5.0F * bump(t);
		p.armR.set(148.0F, 2.0F, 26.0F);
		p.armL.set(-14.0F + 26.0F * sin(beat / 2.0F), 12.0F, 0.0F);
		if (phrase >= 14.0F) {
			float spin = clamp01((phrase - 14.0F) / 1.6F);
			p.yaw = 360.0F * ease(spin);
			float tuck = bump(spin);
			sliding.z *= 1.0F - tuck;
			toe.z *= 1.0F - tuck;
			p.torsoPitch *= 1.0F - tuck;
			p.armL.set(lerp(tuck, p.armL.raise, 70.0F), 6.0F, 50.0F * tuck);
		}
	}

	/** Arms out, palms up, shoulders, head, hips, a wiggle, and a hop to face the next side. */
	private static void macarena(final DancePose p, final float beat) {
		// raise, out, in for one arm; the left arm does the same move one beat after the right
		float[][] moves = {{90.0F, 0.0F, 0.0F}, {82.0F, 14.0F, 0.0F}, {78.0F, 0.0F, 62.0F}, {158.0F, 14.0F, 24.0F}, {34.0F, 0.0F, 58.0F}, {-16.0F, 18.0F, 0.0F}};
		float count = mod(beat, 16.0F);
		arm(p.armR, moves, count);
		arm(p.armL, moves, count - 1.0F);
		float wiggle = window(count, 11.8F, 15.0F, 0.4F);
		p.hipX = 1.2F * sin(beat / 2.0F) + 2.2F * wiggle * sin(beat);
		p.hipY = -0.8F - 0.8F * bump(mod(beat, 1.0F));
		p.torsoRoll = -4.0F * wiggle * sin(beat);
		p.headRoll = 5.0F * sin(beat / 2.0F);
		float turn = clamp01(count - 15.0F);
		p.jump = 4.5F * bump(turn);
		// Four rounds make a full turn, so the pose joins up again.
		p.yaw = 90.0F * ((float)Math.floor(mod(beat, 64.0F) / 16.0F) + ease(turn));
	}

	private static void arm(final DancePose.Limb limb, final float[][] moves, final float count) {
		float[] rest = {8.0F, 6.0F, 0.0F};
		int step = (int)Math.floor(count / 2.0F);
		float[] to = count < 0.0F ? rest : moves[Math.min(step, moves.length - 1)];
		float[] from = step <= 0 ? rest : moves[Math.min(step - 1, moves.length - 1)];
		float t = ease(clamp01(mod(count, 2.0F) / 0.4F));
		float release = ease(clamp01((count - 14.0F) / 0.6F));
		limb.set(lerp(release, lerp(t, from[0], to[0]), rest[0]), lerp(release, lerp(t, from[1], to[1]), rest[1]), lerp(release, lerp(t, from[2], to[2]), rest[2]));
	}

	/** Beaks, wings, a tail shake down low, claps, and then round in a circle. */
	private static void chickenDance(final DancePose p, final float beat) {
		float phrase = mod(beat, 16.0F);
		float quick = bump(mod(beat * 2.0F, 1.0F));
		float sway = sin(beat / 2.0F);
		p.hipY = -1.0F;
		p.headRoll = 8.0F * sway;
		if (phrase < 8.0F) {
			float count = mod(phrase, 8.0F);
			if (count < 2.0F) {
				p.arms(96.0F, 4.0F, 12.0F + 14.0F * quick);
			} else if (count < 4.0F) {
				p.arms(14.0F, 28.0F + 52.0F * quick, 0.0F);
			} else if (count < 6.0F) {
				p.hipY = -3.6F;
				p.hipX = 2.6F * sin(beat);
				p.torsoPitch = 22.0F;
				p.torsoYaw = 9.0F * sin(beat);
				p.arms(20.0F, 44.0F, 0.0F);
				p.tailYaw = 55.0F * sin(beat * 2.0F);
			} else {
				p.arms(88.0F, 26.0F * (1.0F - quick), 24.0F * quick);
			}
		} else {
			float round = (phrase - 8.0F) / 8.0F;
			boolean right = mod(beat, 1.0F) < 0.5F;
			p.yaw = 720.0F * ease(round);
			p.jump = 1.8F * quick;
			(right ? p.footR : p.footL).set(0.0F, 4.0F * quick, 3.0F * quick);
			p.armR.set(76.0F, 8.0F, 42.0F);
			p.armL.set(150.0F + 14.0F * sin(beat), 20.0F, 0.0F);
		}
	}

	/** Down in a squat with folded arms, legs shooting out in turn; jumps up with a star every four bars. */
	private static void cossackKick(final DancePose p, final float beat) {
		float phrase = mod(beat, 16.0F);
		float star = window(phrase, 14.0F, 16.0F, 0.5F);
		boolean right = mod(beat, 2.0F) < 1.0F;
		float kick = bump(mod(beat, 1.0F));
		float low = 1.0F - star;
		p.hipY = -5.2F * low - 0.4F;
		p.jump = 1.4F * kick * low + 7.0F * star * bump(clamp01((phrase - 14.0F) / 2.0F));
		(right ? p.footR : p.footL).set(1.0F * low, 2.4F * kick * low, 9.5F * kick * low);
		(right ? p.footL : p.footR).set(1.0F * low, 0.0F, -1.5F * low);
		p.footR.x += 5.5F * star;
		p.footL.x += 5.5F * star;
		p.torsoPitch = -5.0F * low;
		p.headRoll = 7.0F * sin(beat / 2.0F);
		p.armR.set(lerp(star, 80.0F, 0.0F), lerp(star, 0.0F, 128.0F), lerp(star, 56.0F, 0.0F));
		p.armL.set(lerp(star, 66.0F, 0.0F), lerp(star, 0.0F, 128.0F), lerp(star, 56.0F, 0.0F));
	}

	/** One hand behind the head, the other arm ticking round and sweeping back. */
	private static void sprinkler(final DancePose p, final float beat) {
		float phrase = mod(beat, 16.0F);
		boolean mirrored = phrase >= 8.0F;
		float count = mod(phrase, 8.0F);
		float side = mirrored ? -1.0F : 1.0F;
		float sweep;
		if (count < 6.0F) {
			float half = count * 2.0F;
			sweep = ((float)Math.floor(half) + ease(clamp01(mod(half, 1.0F) / 0.35F))) / 12.0F;
		} else {
			sweep = 1.0F - ease((count - 6.0F) / 2.0F);
		}

		float angle = -42.0F + 84.0F * sweep;
		p.torsoYaw = side * angle * 0.7F;
		p.headYaw = side * angle;
		p.hipX = 1.6F * sin(beat / 2.0F);
		p.hipY = -1.4F - 0.9F * bump(mod(beat * 2.0F, 1.0F));
		p.footR.x = 1.4F;
		p.footL.x = 1.4F;
		(mirrored ? p.armR : p.armL).set(88.0F, 6.0F, side * angle * 0.4F);
		(mirrored ? p.armL : p.armR).set(168.0F, 34.0F, 0.0F);
	}

	/** Flat on the belly with a wave running from the chest to the feet. */
	private static void worm(final DancePose p, final float beat) {
		float phrase = mod(beat, 16.0F);
		float down = window(phrase, 1.0F, 15.0F, 1.0F);
		float stand = 1.0F - down;
		float wave = beat / 2.0F;
		p.pitch = 90.0F * down;
		p.pivotY = (4.3F + 1.6F * sin(wave)) * down;
		p.torsoPitch = -30.0F * Math.max(-0.05F, sin(wave + 0.18F)) * down;
		p.hipZ = -1.8F * sin(wave - 0.1F) * down;
		float legs = 4.5F * Math.max(-0.2F, sin(wave - 0.3F)) * down;
		p.footR.z = -legs;
		p.footL.z = -legs;
		p.headPitch = (-48.0F - 14.0F * sin(wave + 0.25F)) * down;
		p.jump = 2.0F * stand * bump(mod(beat, 1.0F));
		p.arms(lerp(down, 60.0F + 50.0F * bump(mod(beat, 1.0F)), 112.0F + 26.0F * sin(wave)), lerp(down, 14.0F, 34.0F), 0.0F);
	}

	/** Knee up, slide back, the other knee up. */
	private static void runningMan(final DancePose p, final float beat) {
		float t = mod(beat, 1.0F);
		boolean right = mod(beat, 2.0F) < 1.0F;
		float up = bump(t);
		(right ? p.footR : p.footL).set(0.0F, 6.0F * up, 4.5F * up + 2.0F * ease(t));
		(right ? p.footL : p.footR).set(0.0F, 0.0F, 2.0F - 5.5F * ease(t));
		p.hipY = -1.2F + 0.8F * up;
		p.torsoPitch = 10.0F - 6.0F * up;
		p.torsoYaw = (right ? -8.0F : 8.0F) * up;
		p.headPitch = 7.0F * up;
		float pump = 72.0F - 40.0F * up;
		p.armR.set(right ? pump : 84.0F - 26.0F * up, 8.0F, 10.0F);
		p.armL.set(right ? 84.0F - 26.0F * up : pump, 8.0F, 10.0F);
	}

	/** Heel and toe pivots with a tapping leg, switching sides every bar. */
	private static void shuffle(final DancePose p, final float beat) {
		float side = mod(beat, 8.0F) < 4.0F ? 1.0F : -1.0F;
		float tap = bump(mod(beat, 1.0F));
		float pivot = sin(beat / 2.0F);
		DancePose.Foot tapping = side > 0.0F ? p.footL : p.footR;
		DancePose.Foot standing = side > 0.0F ? p.footR : p.footL;
		tapping.set(5.5F * tap, 3.0F * (1.0F - tap), 1.5F * tap);
		standing.set(1.6F * pivot, 0.0F, 0.8F * pivot);
		p.jump = 0.9F * bump(mod(beat * 2.0F, 1.0F));
		p.hipX = -side * 1.4F * tap;
		p.hipY = -1.0F;
		p.torsoRoll = -side * 7.0F * tap;
		p.torsoYaw = side * 16.0F * pivot;
		p.headRoll = side * 5.0F * tap;
		p.armR.set(48.0F + 40.0F * pivot, 26.0F + 18.0F * tap, 6.0F);
		p.armL.set(48.0F - 40.0F * pivot, 26.0F + 18.0F * tap, 6.0F);
	}

	/** Hands up as rabbit ears that flap, hips going left, right, left, right. */
	private static void bunnyHips(final DancePose p, final float beat) {
		float sway = snap(beat / 2.0F, 0.4F);
		float flap = bump(mod(beat, 1.0F));
		p.hipX = 3.2F * sway;
		p.hipY = -1.6F + 0.7F * flap;
		p.torsoRoll = -9.0F * sway;
		p.torsoPitch = 5.0F;
		p.headRoll = 11.0F * sway;
		p.arms(164.0F - 34.0F * flap, 12.0F + 10.0F * flap, 0.0F);
		p.footR.set(1.0F, 1.2F * Math.max(0.0F, sway), 0.0F);
		p.footL.set(1.0F, 1.2F * Math.max(0.0F, -sway), 0.0F);
	}

	/** Claws up to one side, stomp, claws to the other, with a crooked neck. */
	private static void zombieShuffle(final DancePose p, final float beat) {
		float side = snap(beat / 4.0F, 0.9F);
		float stomp = bump(mod(beat, 1.0F));
		boolean right = mod(beat, 2.0F) < 1.0F;
		p.torsoYaw = 32.0F * side;
		p.torsoRoll = 6.0F * side;
		p.torsoPitch = 9.0F - 6.0F * stomp;
		p.headYaw = 22.0F * side;
		p.headRoll = -20.0F * side;
		p.hipX = 1.6F * side;
		p.hipY = -1.6F - 0.8F * stomp;
		(right ? p.footR : p.footL).set(1.0F, 3.0F * stomp, 1.5F * stomp);
		float claw = 12.0F * stomp;
		p.armR.set(104.0F + 22.0F * Math.max(0.0F, -side) - claw, 10.0F, 4.0F);
		p.armL.set(104.0F + 22.0F * Math.max(0.0F, side) - claw, 10.0F, 4.0F);
	}

	/** Hands on the hips, knee, kick, knee, kick, and a twirl. */
	private static void canCan(final DancePose p, final float beat) {
		float phrase = mod(beat, 16.0F);
		float t = mod(beat, 1.0F);
		int count = (int)Math.floor(mod(beat, 4.0F));
		boolean high = count % 2 == 1;
		boolean right = count < 2;
		float lift = bump(t);
		p.jump = 1.8F * bump(mod(beat * 2.0F, 1.0F));
		(right ? p.footR : p.footL).set(0.5F, (high ? 12.5F : 5.5F) * lift, (high ? 10.0F : 4.0F) * lift);
		p.hipY = -0.4F;
		p.torsoPitch = high ? -11.0F * lift : 3.0F * lift;
		p.headRoll = 6.0F * sin(beat / 4.0F);
		p.headPitch = -6.0F;
		p.arms(6.0F, 42.0F, 0.0F);
		if (phrase >= 12.0F) {
			float twirl = (phrase - 12.0F) / 4.0F;
			p.yaw = 720.0F * ease(twirl);
			float raise = window(twirl, 0.0F, 1.0F, 0.15F);
			p.armR.set(lerp(raise, 6.0F, 170.0F), lerp(raise, 42.0F, 10.0F), 0.0F);
		}
	}

	/** Bounce, bounce, dab. Then to the other side. */
	private static void dab(final DancePose p, final float beat) {
		float phrase = mod(beat, 8.0F);
		float side = phrase < 4.0F ? 1.0F : -1.0F;
		float count = mod(phrase, 4.0F);
		float hit = ease(clamp01((count - 1.75F) / 0.25F)) * (1.0F - ease(clamp01((count - 3.5F) / 0.5F)));
		float bounce = bump(mod(beat, 1.0F)) * (1.0F - hit);
		p.hipY = -1.0F - 1.4F * bounce - 0.8F * hit;
		p.hipX = side * 1.8F * hit;
		p.torsoYaw = side * -16.0F * hit;
		p.torsoRoll = side * 10.0F * hit;
		p.headPitch = 34.0F * hit + 6.0F * bounce;
		p.headYaw = side * -34.0F * hit;
		p.headRoll = side * -12.0F * hit;
		p.footR.x = 1.6F;
		p.footL.x = 1.6F;
		// The face goes into the bent arm, the other one points up and away.
		DancePose.Limb front = side > 0.0F ? p.armR : p.armL;
		DancePose.Limb away = side > 0.0F ? p.armL : p.armR;
		float swing = 30.0F + 24.0F * bounce;
		front.set(lerp(hit, swing, 112.0F), lerp(hit, 12.0F, 0.0F), 58.0F * hit);
		away.set(lerp(hit, swing, 20.0F), lerp(hit, 12.0F, 122.0F), 0.0F);
	}

	/** Both hands out in front, weighing up and down against each other. Six... seven! */
	private static void sixSeven(final DancePose p, final float beat) {
		float phrase = mod(beat, 16.0F);
		float wild = window(phrase, 11.8F, 16.0F, 0.4F);
		float weigh = snap(beat * (phrase >= 12.0F ? 1.0F : 0.5F), 0.5F);
		float reach = 30.0F + 14.0F * wild;
		p.armR.set(78.0F + reach * weigh, 14.0F, 4.0F);
		p.armL.set(78.0F - reach * weigh, 14.0F, 4.0F);
		p.torsoRoll = 5.0F * weigh;
		p.hipX = 1.0F * weigh;
		p.hipY = -1.0F - 0.9F * bump(mod(beat, 1.0F));
		p.jump = 1.6F * wild * bump(mod(beat, 1.0F));
		p.headRoll = -9.0F * weigh;
		p.headPitch = -4.0F + 5.0F * bump(mod(beat, 1.0F));
		p.footR.x = 1.0F;
		p.footL.x = 1.0F;
	}

	/** Stroking the chin, a slow look over folded arms, a flex, and walking off the applause. */
	private static void sigma(final DancePose p, final float beat) {
		float phrase = mod(beat, 16.0F);
		float nod = bump(mod(beat, 2.0F) / 2.0F);
		float chin = window(phrase, 0.0F, 5.0F, 0.6F);
		float folded = window(phrase, 4.6F, 10.0F, 0.6F);
		float flex = window(phrase, 9.6F, 16.0F, 0.6F);
		float pump = bump(mod(beat, 1.0F));
		float stroke = 6.0F * sin(beat);
		p.hipY = -0.4F - 0.5F * nod;
		p.footR.x = 1.6F;
		p.footL.x = 1.6F;
		p.torsoPitch = -6.0F;
		p.torsoYaw = 14.0F * folded * sin(phrase / 8.0F);
		p.headYaw = -24.0F * chin + 38.0F * folded * sin((phrase - 4.6F) / 5.4F);
		p.headPitch = 7.0F * nod - 6.0F * flex;
		p.headRoll = 6.0F * chin;
		p.armR.set(8.0F + (118.0F + stroke) * chin + 66.0F * folded + 8.0F * flex * pump, 6.0F + (92.0F + 24.0F * pump) * flex, 34.0F * chin + 56.0F * folded);
		p.armL.set(8.0F + 52.0F * chin + 54.0F * folded + 8.0F * flex * pump, 6.0F + (92.0F + 24.0F * pump) * flex, 58.0F * chin + 56.0F * folded);
	}

	/** Finger on the lips, then along the jaw while the head turns to show it off. */
	private static void mewing(final DancePose p, final float beat) {
		float phrase = mod(beat, 16.0F);
		boolean mirrored = phrase >= 8.0F;
		float count = mod(phrase, 8.0F);
		float side = mirrored ? -1.0F : 1.0F;
		float shush = window(count, 0.0F, 3.4F, 0.5F);
		float trace = ease(clamp01((count - 3.0F) / 1.6F)) * (1.0F - ease(clamp01((count - 7.4F) / 0.6F)));
		float up = Math.max(shush, trace);
		DancePose.Limb hand = mirrored ? p.armL : p.armR;
		DancePose.Limb other = mirrored ? p.armR : p.armL;
		// The fingertip runs from the chin back to the ear
		float ear = ease(clamp01((count - 4.4F) / 2.0F));
		hand.set(10.0F + 118.0F * up + 14.0F * trace, 4.0F * (1.0F - trace), 42.0F * Math.max(shush, trace) - 24.0F * ear * trace);
		other.set(6.0F, 10.0F, 0.0F);
		p.headYaw = side * 48.0F * trace;
		p.headPitch = -14.0F * trace + 4.0F * shush * bump(mod(beat, 1.0F));
		p.torsoYaw = side * 12.0F * trace;
		p.hipX = 1.0F * sin(beat / 4.0F);
		p.hipY = -0.5F - 0.5F * bump(mod(beat, 1.0F));
	}

	/** Effortless: knees bobbing, hands rolling, and one arm at a time gliding out to the side. */
	private static void auraFarm(final DancePose p, final float beat) {
		float phrase = mod(beat, 8.0F);
		float glideR = window(phrase, 1.8F, 4.2F, 0.7F);
		float glideL = window(phrase, 5.8F, 8.0F, 0.7F);
		float roll = beat * TAU;
		p.hipY = -1.8F - 1.0F * bump(mod(beat, 1.0F));
		p.hipX = 1.8F * sin(beat / 4.0F);
		p.torsoRoll = 6.0F * sin(beat / 4.0F);
		p.torsoYaw = 16.0F * (glideL - glideR);
		p.torsoPitch = -5.0F;
		p.headYaw = 30.0F * (glideL - glideR);
		p.headPitch = -5.0F;
		p.armR.set(lerp(glideR, 66.0F + 16.0F * (float)Math.sin(roll), 46.0F), 62.0F * glideR + 8.0F * glideR * sin(beat), 38.0F * (1.0F - glideR));
		p.armL.set(lerp(glideL, 66.0F - 16.0F * (float)Math.sin(roll), 46.0F), 62.0F * glideL + 8.0F * glideL * sin(beat), 38.0F * (1.0F - glideL));
		p.footR.x = 1.8F;
		p.footL.x = 1.8F;
	}

	/** The celebration of someone who just won everything: hopping, arms flying up in turn. */
	private static void jackpot(final DancePose p, final float beat) {
		float phrase = mod(beat, 16.0F);
		float swing = snap(beat / 2.0F, 0.5F);
		float hop = bump(mod(beat, 1.0F));
		boolean right = mod(beat, 2.0F) < 1.0F;
		float side = phrase < 8.0F ? 1.0F : -1.0F;
		p.jump = 1.7F * hop;
		p.hipY = -1.6F;
		p.hipZ = 1.4F * hop;
		p.torsoYaw = side * 26.0F;
		p.torsoPitch = -8.0F + 10.0F * hop;
		p.headYaw = side * -10.0F;
		p.headRoll = 10.0F * swing;
		p.armR.set(96.0F + 66.0F * swing, 14.0F, 10.0F);
		p.armL.set(96.0F - 66.0F * swing, 14.0F, 10.0F);
		(right ? p.footR : p.footL).set(1.4F, 3.0F * hop, 2.4F * hop);
		(right ? p.footL : p.footR).set(1.4F, 0.0F, 0.0F);
	}

	/** Tiptoes, arms in a ring overhead, pirouettes and one graceful long leg. */
	private static void ballerina(final DancePose p, final float beat) {
		float phrase = mod(beat, 16.0F);
		float spin = window(phrase, 7.0F, 12.0F, 0.6F);
		float leg = window(phrase, 12.0F, 16.0F, 0.8F);
		float tiptoe = Math.abs(sin(beat / 2.0F));
		float stand = 1.0F - Math.max(spin, leg);
		boolean right = mod(beat, 2.0F) < 1.0F;
		p.jump = 1.1F * tiptoe * stand + 1.0F * spin;
		(right ? p.footR : p.footL).set(1.6F * stand, 1.8F * tiptoe * stand, 0.0F);
		p.yaw = 1080.0F * ease(clamp01((phrase - 7.2F) / 4.6F));
		p.footL.x += 3.6F * spin;
		p.footL.y += 5.0F * spin;
		p.footL.z += -9.0F * leg;
		p.footL.y += 6.5F * leg;
		p.torsoPitch = 18.0F * leg;
		p.torsoRoll = 6.0F * sin(beat / 4.0F) * stand;
		p.headRoll = 7.0F * sin(beat / 4.0F) * stand;
		p.headPitch = -8.0F;
		float open = 0.5F + 0.5F * sin(beat / 8.0F);
		p.armR.set(lerp(leg, 160.0F, 104.0F), lerp(leg, 10.0F + 26.0F * open * stand, 6.0F), 16.0F * (1.0F - leg));
		p.armL.set(lerp(leg, 160.0F, 24.0F), lerp(leg, 10.0F + 26.0F * open * stand, 70.0F), 16.0F * (1.0F - leg));
	}

	/** Cat and dog favourite: paws up, popping left and right. */
	private static void pawPop(final DancePose p, final float beat) {
		float sway = snap(beat / 2.0F, 0.7F);
		float pop = bump(mod(beat, 1.0F));
		p.jump = 1.2F * pop;
		p.hipX = 2.2F * sway;
		p.hipY = -1.4F + pop;
		p.torsoRoll = 9.0F * sway;
		p.headRoll = -13.0F * sway;
		p.headPitch = 5.0F * cos(beat);
		p.armR.set(74.0F + 62.0F * Math.max(0.0F, sway) - 14.0F * pop, 6.0F + 22.0F * Math.max(0.0F, sway), 12.0F);
		p.armL.set(74.0F + 62.0F * Math.max(0.0F, -sway) - 14.0F * pop, 6.0F + 22.0F * Math.max(0.0F, -sway), 12.0F);
		p.footR.y = 1.4F * Math.max(0.0F, sway) * pop;
		p.footL.y = 1.4F * Math.max(0.0F, -sway) * pop;
	}

	/** Play bow with the back end in the air, wiggling. */
	private static void wiggleButt(final DancePose p, final float beat) {
		float phrase = mod(beat, 8.0F);
		float hop = window(phrase, 6.0F, 8.0F, 0.4F) * bump(mod(beat, 1.0F));
		float wiggle = sin(beat);
		p.upright = 0.0F;
		p.jump = 3.0F * hop;
		p.hipX = 2.2F * wiggle;
		p.hipY = -0.4F;
		p.torsoPitch = 20.0F - 15.0F * hop;
		p.torsoYaw = -9.0F * wiggle;
		p.torsoRoll = 7.0F * wiggle;
		p.headPitch = -8.0F;
		p.headRoll = 13.0F * sin(beat / 2.0F);
		p.headYaw = 9.0F * wiggle;
		p.pawR.set(0.6F, 0.0F, 2.0F);
		p.pawL.set(0.6F, 0.0F, 2.0F);
		p.tailYaw = 55.0F * sin(beat * 2.0F);
		p.tailPitch = 35.0F;
		p.arms(58.0F, 6.0F, 10.0F);
		p.armR.raise += 14.0F * wiggle;
		p.armL.raise -= 14.0F * wiggle;
	}

	/** Chasing the tail in circles, a stop, and the same the other way round. */
	private static void zoomies(final DancePose p, final float beat) {
		float phrase = mod(beat, 16.0F);
		boolean back = phrase >= 8.0F;
		float t = mod(phrase, 8.0F);
		float turn = ease(clamp01(t / 6.5F));
		float moving = window(t, 0.0F, 6.5F, 0.8F);
		float direction = back ? -1.0F : 1.0F;
		p.upright = 0.0F;
		p.yaw = direction * 1080.0F * turn;
		p.roll = direction * 9.0F * moving;
		p.torsoYaw = direction * 20.0F * moving;
		p.headYaw = direction * 42.0F * moving;
		float run = beat * 1.5F;
		stride(p.footR, run, moving);
		stride(p.footL, run + 0.5F, moving);
		stride(p.pawR, run + 0.5F, moving);
		stride(p.pawL, run, moving);
		float pant = 1.0F - moving;
		p.jump = 1.2F * Math.abs(sin(run)) * moving;
		p.hipY = -0.7F * pant * bump(mod(beat * 2.0F, 1.0F));
		p.headRoll = 15.0F * pant * sin(beat / 2.0F);
		p.tailYaw = lerp(moving, 45.0F * sin(beat * 2.0F), direction * 45.0F);
		p.tailPitch = 25.0F;
		p.arms(12.0F + 10.0F * moving, 10.0F + 68.0F * moving, 0.0F);
	}

	private static void stride(final DancePose.Foot foot, final float phase, final float amount) {
		foot.z = 4.0F * sin(phase) * amount;
		foot.y = 2.4F * Math.max(0.0F, cos(phase)) * amount;
	}

	// --- timing helpers, all in beats -------------------------------------------------------------------------

	private static float sin(final float cycles) {
		return (float)Math.sin(cycles * TAU);
	}

	private static float cos(final float cycles) {
		return (float)Math.cos(cycles * TAU);
	}

	/** A sine that rests at both ends; hold 0 is a plain sine, 1 snaps hard. */
	private static float snap(final float cycles, final float hold) {
		float s = sin(cycles);
		float drive = 1.0F + 2.2F * hold;
		return (float)(Math.tanh(s * drive) / Math.tanh(drive));
	}

	/** 0 to 1 to 0 over one unit, smooth at both ends. */
	private static float bump(final float t) {
		float s = (float)Math.sin(clamp01(t) * Math.PI);
		return s * s * (3.0F - 2.0F * s);
	}

	private static float tri(final float cycles) {
		float t = mod(cycles, 1.0F);
		return t < 0.5F ? t * 2.0F : 2.0F - t * 2.0F;
	}

	/** 1 between from and to, fading over {@code fade} beats just inside both ends. */
	private static float window(final float t, final float from, final float to, final float fade) {
		return ease(clamp01((t - from) / fade)) * ease(clamp01((to - t) / fade));
	}

	private static float ease(final float t) {
		return t * t * (3.0F - 2.0F * t);
	}

	private static float lerp(final float t, final float a, final float b) {
		return a + (b - a) * t;
	}

	private static float clamp01(final float t) {
		return Math.max(0.0F, Math.min(1.0F, t));
	}

	private static float mod(final float value, final float length) {
		float r = value % length;
		return r < 0.0F ? r + length : r;
	}
}
