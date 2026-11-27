package com.deepclient.mixin;

import net.minecraft.client.OptionInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** 直接读写 OptionInstance 的原始值（Fullbright Gamma 模式用于绕过 1.21.2+ 的 0~1 钳制） */
@Mixin(OptionInstance.class)
public interface OptionInstanceAccessor {

    @Accessor("value")
    Object getValue();

    @Accessor("value")
    void setValue(Object value);
}
