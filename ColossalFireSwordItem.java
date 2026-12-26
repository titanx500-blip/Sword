package com.example.colossalblade.item;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class ColossalFireSwordItem extends SwordItem {
    private static final double SLASH_RANGE = 9.0;
    private static final double SLASH_HEIGHT = 4.2;
    private static final double SLASH_THICKNESS = 1.1;
    private static final int COOLDOWN_TICKS = 40; // 2 секунды

    public ColossalFireSwordItem(ToolMaterial toolMaterial, int attackDamage, float attackSpeed, Settings settings) {
        super(toolMaterial, attackDamage, attackSpeed, settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);

        if (!world.isClient && world instanceof ServerWorld serverWorld) {
            Vec3d look = user.getRotationVector().normalize();
            Vec3d horizontalLook = new Vec3d(look.x, 0.0, look.z);
            if (horizontalLook.lengthSquared() < 1.0e-4) {
                horizontalLook = new Vec3d(0.0, 0.0, 1.0);
            } else {
                horizontalLook = horizontalLook.normalize();
            }

            Vec3d origin = user.getPos().add(0.0, user.getStandingEyeHeight() - 0.3, 0.0);
            Set<UUID> hitEntities = new HashSet<>();

            for (double dist = 1.2; dist <= SLASH_RANGE; dist += 0.45) {
                Vec3d center = origin.add(horizontalLook.multiply(dist));

                for (double yOffset = -1.6; yOffset <= SLASH_HEIGHT - 1.6; yOffset += 0.28) {
                    double arcBulge = Math.sin(((yOffset + 1.6) / SLASH_HEIGHT) * Math.PI) * 0.45;
                    Vec3d particlePos = center
                            .add(horizontalLook.multiply(arcBulge))
                            .add(0.0, yOffset, 0.0);

                    serverWorld.spawnParticles(
                            ParticleTypes.FLAME,
                            particlePos.x, particlePos.y, particlePos.z,
                            2, 0.05, 0.05, 0.05, 0.01
                    );

                    if (Math.abs(yOffset) < 0.35 || yOffset > 1.8) {
                        serverWorld.spawnParticles(
                                ParticleTypes.SOUL_FIRE_FLAME,
                                particlePos.x, particlePos.y, particlePos.z,
                                1, 0.02, 0.05, 0.02, 0.005
                        );
                    }
                }

                Box hitBox = new Box(
                        center.x - SLASH_THICKNESS, center.y - 1.8, center.z - SLASH_THICKNESS,
                        center.x + SLASH_THICKNESS, center.y + SLASH_HEIGHT - 1.4, center.z + SLASH_THICKNESS
                );

                List<LivingEntity> targets = serverWorld.getEntitiesByClass(
                        LivingEntity.class,
                        hitBox,
                        entity -> entity != user && entity.isAlive() && !hitEntities.contains(entity.getUuid())
                );

                DamageSource source = serverWorld.getDamageSources().playerAttack(user);
                for (LivingEntity target : targets) {
                    hitEntities.add(target.getUuid());
                    target.setOnFireFor(5);
                    target.damage(source, 14.0f);
                    target.takeKnockback(0.9, -horizontalLook.x, -horizontalLook.z);
                }
            }

            serverWorld.playSound(
                    null,
                    user.getBlockPos(),
                    SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP,
                    SoundCategory.PLAYERS,
                    1.4f,
                    0.65f
            );
            serverWorld.playSound(
                    null,
                    user.getBlockPos(),
                    SoundEvents.ITEM_FIRECHARGE_USE,
                    SoundCategory.PLAYERS,
                    1.1f,
                    0.85f
            );

            stack.damage(2, user, p -> p.sendToolBreakStatus(hand));
            user.getItemCooldownManager().set(this, COOLDOWN_TICKS);
        }

        user.swingHand(hand, true);
        return TypedActionResult.success(stack, world.isClient);
    }
}
