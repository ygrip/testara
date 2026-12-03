package io.github.ygrip.testara.varar;

import io.github.ygrip.testara.command.CommandExecutor;
import io.github.ygrip.testara.core.context.TestFramework;
import io.github.ygrip.testara.validation.ValidatorHelper;
import io.github.ygrip.testara.validation.model.DataValidation;

/**
 * Explicit bridge for thin Varar step definitions using an initialized Testara context.
 * Registration/discovery must not call these methods: invoke them inside a stimulus
 * or sensor during example execution. This bridge does not own framework lifecycle.
 */
public final class TestaraVarar {
    private TestaraVarar() {}

    /** Resolve a Testara component through the active test context. */
    public static <T> T component(Class<T> type) {
        return TestFramework.context().get(type);
    }

    /** Execute a registered command without the permissive literal-input fallback. */
    public static Object command(String expression) throws Exception {
        return CommandExecutor.executeCommand(CommandExecutor.parseRegisteredCommand(expression));
    }

    /** Observe a Testara validation verdict for comparison by a Varar sensor. */
    public static boolean matches(DataValidation validation) {
        return ValidatorHelper.isValid(validation);
    }
}
