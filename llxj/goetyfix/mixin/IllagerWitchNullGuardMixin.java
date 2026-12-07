package llxj.goetyfix.mixin;

import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Goety: Witch Source 的 IllagerWitch.isAlliedTo 入口空判断（SRG: m_7307_）。
 *
 * 用字符串 target 而不是类引用：该附属是可选的，字符串形式不产生编译期依赖，
 * 未安装时由软模式（required=false + defaultRequire=0）跳过，不崩溃。
 *
 * 缺陷形状（源码 IllagerWitch.java:711-723）：
 *   if (entity == this) return true;
 *   if (this.ownsVehicle(entity)) return true;   // 该方法本身空安全
 *   Team ownTeam = this.getTeam();
 *   Team otherTeam = entity.getTeam();           // ← entity 为 null 直接 NPE
 *
 * 可达性：registerGoals 里挂了 new HurtByTargetGoal(this).setAlertOthers()，
 * alertSameType 已开启，alertOthers 会把同精确类邻居的 isAlliedTo 用可能为 null 的
 * lastHurtByMob 调用，因此这条路径与 Goety 本体的 19 个重写类同源。
 *
 * 在入口返回 false 语义正确：null 实体不可能是盟友；其它参数原样透传。
 */
@Mixin(targets = "com.goetywitchsource.entity.IllagerWitch", remap = false)
public class IllagerWitchNullGuardMixin {

    @Inject(method = "m_7307_", at = @At("HEAD"), cancellable = true, remap = false)
    private void goetyfix$nullGuardIsAlliedTo(Entity entityIn, CallbackInfoReturnable<Boolean> cir) {
        if (entityIn == null) {
            cir.setReturnValue(false);
        }
    }
}
