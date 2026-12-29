package dev.silvan.silvanplus.pet;

import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** The building blocks {@link PetProfiles} picks from. */
final class Abilities {
	private static final double SCARE_RANGE = 8.0;

	private Abilities() {
	}

	/** Matching mobs drop what they are doing and run, the way creepers run from cats. */
	static Ability scare(final String key, final Predicate<Mob> afraid) {
		return new Ability(key, 5) {
			@Override
			protected void tick(final ServerLevel level, final Mob pet, final @Nullable LivingEntity owner) {
				for (Mob mob : level.getEntitiesOfClass(Mob.class, pet.getBoundingBox().inflate(SCARE_RANGE), m -> m != pet && m.isAlive() && afraid.test(m) && !Pets.isPet(m))) {
					mob.setTarget(null);
					if (mob instanceof Creeper creeper) {
						creeper.setSwellDir(-1);
					}

					Vec3 away = mob.position().subtract(pet.position()).multiply(1.0, 0.0, 1.0);
					away = away.lengthSqr() < 0.01 ? new Vec3(1.0, 0.0, 0.0) : away.normalize();
					Vec3 goal = mob.position().add(away.scale(7.0));
					mob.getNavigation().moveTo(goal.x, goal.y, goal.z, 1.35);
				}
			}
		};
	}

	/** Keeps an effect on the owner while they are close. */
	static Ability aura(final String key, final Holder<MobEffect> effect, final int amplifier) {
		return new Ability(key, 40) {
			@Override
			protected void tick(final ServerLevel level, final Mob pet, final @Nullable LivingEntity owner) {
				if (owner != null) {
					// Night vision flickers below ten seconds.
					owner.addEffect(new MobEffectInstance(effect, 260, amplifier, true, false, true), pet);
				}
			}
		};
	}

	/** Heals the owner only when they are in trouble. */
	static Ability nurse(final String key) {
		return new Ability(key, 60) {
			@Override
			protected void tick(final ServerLevel level, final Mob pet, final @Nullable LivingEntity owner) {
				if (owner != null && owner.getHealth() <= owner.getMaxHealth() * 0.5F && !owner.hasEffect(MobEffects.REGENERATION)) {
					owner.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1), pet);
					puff(level, pet, ParticleTypes.HEART, 5);
				}
			}
		};
	}

	/** Takes away bad effects, like a sip of milk without losing the good ones. */
	static Ability cleanse(final String key) {
		return new Ability(key, 300) {
			@Override
			protected void tick(final ServerLevel level, final Mob pet, final @Nullable LivingEntity owner) {
				if (owner == null) {
					return;
				}

				List<MobEffectInstance> harmful = owner.getActiveEffects().stream().filter(e -> e.getEffect().value().getCategory() == MobEffectCategory.HARMFUL).toList();
				if (!harmful.isEmpty()) {
					harmful.forEach(e -> owner.removeEffect(e.getEffect()));
					puff(level, pet, ParticleTypes.HAPPY_VILLAGER, 8);
				}
			}
		};
	}

	/** Finds something every few minutes. */
	static Ability gift(final String key, final int averageSeconds, final Item... items) {
		return new Ability(key, 20) {
			@Override
			protected void tick(final ServerLevel level, final Mob pet, final @Nullable LivingEntity owner) {
				if (owner != null && !pet.isBaby() && pet.getRandom().nextInt(averageSeconds) == 0) {
					pet.spawnAtLocation(level, new ItemStack(items[pet.getRandom().nextInt(items.length)]));
					pet.playSound(SoundEvents.ITEM_PICKUP, 0.5F, 0.8F);
					puff(level, pet, ParticleTypes.HAPPY_VILLAGER, 6);
				}
			}
		};
	}

	/** Brings loose items to the owner. */
	static Ability fetch(final String key) {
		return new Ability(key, 10) {
			@Override
			protected void tick(final ServerLevel level, final Mob pet, final @Nullable LivingEntity owner) {
				if (owner == null || owner.isShiftKeyDown()) {
					return;
				}

				for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, pet.getBoundingBox().inflate(7.0), i -> !i.hasPickUpDelay())) {
					Vec3 pull = owner.getEyePosition().subtract(item.position());
					if (pull.lengthSqr() > 2.0) {
						item.setDeltaMovement(pull.normalize().scale(0.42).add(0.0, 0.12, 0.0));
					}
				}
			}
		};
	}

	/** Outlines nearby monsters. */
	static Ability reveal(final String key, final double range) {
		return new Ability(key, 40) {
			@Override
			protected void tick(final ServerLevel level, final Mob pet, final @Nullable LivingEntity owner) {
				if (owner != null) {
					for (Mob mob : level.getEntitiesOfClass(Mob.class, pet.getBoundingBox().inflate(range), m -> m instanceof Enemy && !Pets.isPet(m))) {
						mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60, 0, true, false), pet);
					}
				}
			}
		};
	}

	static Ability venom(final String key, final Holder<MobEffect> effect, final int seconds, final int amplifier) {
		return new Ability(key, 20) {
			@Override
			protected void hit(final ServerLevel level, final Mob pet, final LivingEntity target) {
				target.addEffect(new MobEffectInstance(effect, seconds * 20, amplifier), pet);
			}
		};
	}

	static Ability ignite(final String key) {
		return new Ability(key, 20) {
			@Override
			protected void hit(final ServerLevel level, final Mob pet, final LivingEntity target) {
				target.igniteForSeconds(5.0F);
			}
		};
	}

	/** Damages and throws back every foe around the pet. Never breaks blocks and never hurts the pet. */
	static Ability shockwave(final String key, final int cooldown, final float damage, final double range, final ParticleOptions particle, final SoundEvent sound) {
		return new Ability(key, cooldown) {
			@Override
			protected void fight(final ServerLevel level, final Mob pet, final LivingEntity target) {
				if (pet.distanceToSqr(target) > range * range) {
					return;
				}

				level.sendParticles(particle, pet.getX(), pet.getY(0.5), pet.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
				pet.playSound(sound, 1.0F, 1.2F);
				for (LivingEntity foe : level.getEntitiesOfClass(LivingEntity.class, pet.getBoundingBox().inflate(range), e -> e == target || e instanceof Enemy && !Pets.isPet(e))) {
					if (foe.hurtServer(level, level.damageSources().mobAttack(pet), damage)) {
						foe.knockback(1.2, pet.getX() - foe.getX(), pet.getZ() - foe.getZ(), level.damageSources().mobAttack(pet), damage);
					}
				}
			}
		};
	}

	/** The warden's sonic boom, straight through walls. */
	static Ability sonicBoom(final String key) {
		return new Ability(key, 80) {
			@Override
			protected void fight(final ServerLevel level, final Mob pet, final LivingEntity target) {
				if (!pet.closerThan(target, 15.0)) {
					return;
				}

				Vec3 from = pet.position().add(0.0, pet.getBbHeight() * 0.6, 0.0);
				Vec3 delta = target.getEyePosition().subtract(from);
				Vec3 direction = delta.normalize();
				for (int i = 1; i < (int)delta.length() + 2; i++) {
					Vec3 at = from.add(direction.scale(i));
					level.sendParticles(ParticleTypes.SONIC_BOOM, at.x, at.y, at.z, 1, 0.0, 0.0, 0.0, 0.0);
				}

				pet.playSound(SoundEvents.WARDEN_SONIC_BOOM, 3.0F, 1.0F);
				if (target.hurtServer(level, level.damageSources().sonicBoom(pet), 10.0F)) {
					target.push(direction.x * 1.8, 0.4, direction.z * 1.8);
				}
			}
		};
	}

	/** Purely descriptive, for things the mob already does by itself once it fights for the owner. */
	static Ability natural(final String key) {
		return new Ability(key, 1_000_000) {
		};
	}

	static void puff(final ServerLevel level, final Mob pet, final ParticleOptions particle, final int count) {
		level.sendParticles(particle, pet.getX(), pet.getY(0.8), pet.getZ(), count, pet.getBbWidth() * 0.5, pet.getBbHeight() * 0.3, pet.getBbWidth() * 0.5, 0.05);
	}
}
