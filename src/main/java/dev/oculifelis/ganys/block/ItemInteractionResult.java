package dev.oculifelis.ganys.block;

import net.minecraft.world.InteractionResult;

/** The two-step block use of later versions: an item use first, then a bare-hand use on the main hand. */
public enum ItemInteractionResult {
    SUCCESS,
    CONSUME,
    CONSUME_PARTIAL,
    PASS_TO_DEFAULT_BLOCK_INTERACTION,
    SKIP_DEFAULT_BLOCK_INTERACTION,
    FAIL;

    public static ItemInteractionResult sidedSuccess(boolean client) {
        return client ? SUCCESS : CONSUME;
    }

    public boolean consumesAction() {
        return result().consumesAction();
    }

    public InteractionResult result() {
        return switch (this) {
            case SUCCESS -> InteractionResult.SUCCESS;
            case CONSUME -> InteractionResult.CONSUME;
            case CONSUME_PARTIAL -> InteractionResult.CONSUME_PARTIAL;
            case FAIL -> InteractionResult.FAIL;
            default -> InteractionResult.PASS;
        };
    }
}
