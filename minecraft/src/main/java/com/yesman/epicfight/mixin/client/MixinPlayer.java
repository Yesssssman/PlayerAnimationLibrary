package com.yesman.epicfight.mixin.client;

import com.mojang.authlib.GameProfile;
import com.yesman.epicfight.api.asset.animation.Animator;
import com.yesman.epicfight.api.asset.animation.MontageOnlyAnimator;
import com.yesman.epicfight.api.entity.PlayerPatch;
import com.yesman.epicfight.client.api.asset.animation.BlendingAnimator;
import com.yesman.epicfight.client.api.asset.animation.impl.script.PlayerAnimatorScript;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Deprecated // TODO: remove when porting to EF project
@Mixin(value = Player.class)
public abstract class MixinPlayer implements PlayerPatch<Player> {
    @Unique
    private Animator epicfight$animator;

    @Unique
    private Level epicfight$level;

    @Inject(at = @At(value = "TAIL"), method = "<init>(Lnet/minecraft/world/level/Level;Lcom/mojang/authlib/GameProfile;)V")
    private void init(Level level, GameProfile gameProfile, CallbackInfo callbackInfo) {
        epicfight$level = level;
        epicfight$animator = level.isClientSide() ? new BlendingAnimator(this, new PlayerAnimatorScript()) : new MontageOnlyAnimator(this);
    }

    @Inject(at = @At(value = "TAIL"), method = "tick()V")
    private void tick(CallbackInfo callbackInfo) {
        epicfight$animator.tick();
    }

    @Unique
    public Player getOriginal() {
        return (Player)(Object)this;
    }

    @Unique
    public Level getLevel() {
        return epicfight$level;
    }

    @Unique
    public Animator getAnimator() {
        return epicfight$animator;
    }
}
