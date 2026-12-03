package io.github.ygrip.testara.varar.example;

import dev.varar.State;
import dev.varar.StepDefinitions;
import dev.varar.Steps;

public final class CounterSteps implements StepDefinitions<CounterSteps.Counter> {
    record Counter(int value) implements State {}

    @Override
    public void register(Steps<Counter> steps) {
        steps.state(() -> new Counter(0));
        steps.stimulus("Add {int} to the counter", (Counter state, Integer amount) ->
            new Counter(state.value() + amount));
        steps.sensor("the counter reads {int}", (Counter state, Integer expected) ->
            state.value());
    }
}
