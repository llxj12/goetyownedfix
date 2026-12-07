package llxj.goetyfix.mixin;

import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Goety: Witch Source 的 IllagerWitchServant.isAlliedTo 入口空判断（SRG: m_7307_）。
 *
 * 用字符串 target 而不是类引用：该附属是可选的，字符串形式不产生编译期依赖，
 * 未安装时由软模式（required=false + defaultRequire=0）跳过，不崩溃。
 *
 * 缺陷形状（源码 IllagerWitchServant.java:894-920）：
 *   if (this.ownsVehicle(entity)) return true;   // 该方法本身空安全
 *   ...
 *   Team otherTeam = entity.getTeam();           // ← entity 为 null 直接 NPE
 *
 * 可达性：registerGoals 调用 super.registerGoals()，父类 AbstractIllagerServant.m_8099_
 * 先执行 RaiderServant.m_8099_，再通过 AbstractIllagerServant$1.m_26044_ 给
 * HurtByTargetGoal 开启 alertSameType，所以这个仆从同样会从 alertOthers 收到 null。
 *
 * 在入口返回 false 语义正确：null 实体不可能是盟友；其它参数原样透传。
 */
@Mixin(targets = "com.goetywitchsource.entity.IllagerWitchServant", remap = false)
public class IllagerWitchServantNullGuardMixin {

    @Inject(method = "m_7307_", at = @At("HEAD"), cancellable = true, remap = false)
    private void goetyfix$nullGuardIsAlliedTo(Entity entityIn, CallbackInfoReturnable<Boolean> cir) {
        if (entityIn == null) {
            cir.setReturnValue(false);
        }
    }
}
